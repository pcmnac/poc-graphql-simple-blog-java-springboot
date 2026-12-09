package com.github.pcmnac.graphql.upstream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class BlogApiTest {

  private final RestClient.Builder builder = RestClient.builder();
  private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
  private final BlogApi api = new BlogApi(builder.baseUrl("http://upstream.test").build());

  @Test
  void batchesIdsIntoOneRepeatedQueryParameter() {
    server
        .expect(requestTo("http://upstream.test/users?id=1&id=2"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(
            withSuccess(
                """
                [{"id":1,"name":"A","username":"a","email":"a@x","phone":"ignored",
                  "address":{"street":"s","suite":"u","city":"c","zipcode":"z","geo":{"lat":"-37.3","lng":"81.1"}}},
                 {"id":2,"name":"B","username":"b","email":"b@x"}]
                """,
                MediaType.APPLICATION_JSON));

    var users = api.usersByIds(List.of(1, 2));

    assertThat(users).extracting("id").containsExactly(1, 2);
    assertThat(users.get(0).address().geo().lat()).isEqualTo(-37.3);
    server.verify();
  }

  @Test
  void emptyBatchesDoNotCallUpstream() {
    assertThat(api.postsByIds(List.of())).isEmpty();
    server.verify();
  }

  @Test
  void missingPostIsNull() {
    server.expect(requestTo("http://upstream.test/posts/9")).andRespond(withResourceNotFound());
    assertThat(api.post(9)).isNull();
  }
}
