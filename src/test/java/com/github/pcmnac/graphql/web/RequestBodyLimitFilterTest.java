package com.github.pcmnac.graphql.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.github.pcmnac.graphql.config.AppProperties;
import java.io.IOException;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.util.unit.DataSize;

class RequestBodyLimitFilterTest {

  private final RequestBodyLimitFilter filter =
      new RequestBodyLimitFilter(
          new AppProperties(
              new AppProperties.Upstream("http://x", Duration.ofSeconds(1)),
              new AppProperties.Graphql(10, DataSize.ofBytes(16))));

  private MockHttpServletRequest post(String path, byte[] body) {
    var request = new MockHttpServletRequest("POST", path);
    request.setRequestURI(path);
    request.setContent(body);
    return request;
  }

  @Test
  void rejectsADeclaredLengthOverTheLimit() throws Exception {
    var response = new MockHttpServletResponse();
    var chain = new MockFilterChain();
    filter.doFilter(post("/graphql", new byte[17]), response, chain);
    assertThat(response.getStatus()).isEqualTo(413);
    assertThat(chain.getRequest()).isNull();
  }

  @Test
  void letsSmallBodiesThrough() throws Exception {
    var response = new MockHttpServletResponse();
    var chain = new MockFilterChain();
    filter.doFilter(post("/graphql", new byte[16]), response, chain);
    assertThat(response.getStatus()).isEqualTo(200);
    assertThat(chain.getRequest().getInputStream().readAllBytes()).hasSize(16);
  }

  @Test
  void cutsOffBodiesThatOutgrowTheLimitWhileReading() throws Exception {
    // Simulates a chunked body: no declared length.
    var unknownLength =
        new MockHttpServletRequest("POST", "/graphql") {
          @Override
          public long getContentLengthLong() {
            return -1;
          }
        };
    unknownLength.setRequestURI("/graphql");
    unknownLength.setContent(new byte[17]);
    var chain = new MockFilterChain();
    filter.doFilter(unknownLength, new MockHttpServletResponse(), chain);
    assertThatThrownBy(() -> chain.getRequest().getInputStream().readAllBytes())
        .isInstanceOf(IOException.class);
  }

  @Test
  void ignoresOtherPaths() throws Exception {
    var response = new MockHttpServletResponse();
    var chain = new MockFilterChain();
    filter.doFilter(post("/actuator/health", new byte[100]), response, chain);
    assertThat(response.getStatus()).isEqualTo(200);
  }
}
