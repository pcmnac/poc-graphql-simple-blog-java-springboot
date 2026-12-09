package com.github.pcmnac.graphql.resolvers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.github.pcmnac.graphql.bean.Address;
import com.github.pcmnac.graphql.bean.Comment;
import com.github.pcmnac.graphql.bean.Geo;
import com.github.pcmnac.graphql.bean.Post;
import com.github.pcmnac.graphql.bean.User;
import com.github.pcmnac.graphql.config.AppProperties;
import com.github.pcmnac.graphql.config.GraphQlConfig;
import com.github.pcmnac.graphql.upstream.BlogApi;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.graphql.test.autoconfigure.GraphQlTest;
import org.springframework.context.annotation.Import;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@GraphQlTest(
    controllers = {
      QueryController.class,
      PostController.class,
      UserController.class,
      CommentController.class
    })
@Import(GraphQlConfig.class)
@EnableConfigurationProperties(AppProperties.class)
class BlogGraphQlTest {

  private static final User LEANNE =
      new User(
          1,
          "Leanne Graham",
          "Bret",
          "leanne@example.org",
          new Address(
              "Kulas Light", "Apt. 556", "Gwenborough", "92998-3874", new Geo(-37.3159, 81.1496)));
  private static final Post POST = new Post(3, "A title", "A body", 1);
  private static final Comment COMMENT = new Comment(11, 3, "nice", "text", "a@b.c");

  @Autowired GraphQlTester graphQl;
  @MockitoBean BlogApi api;

  @Test
  void helloAnswers() {
    graphQl
        .document("{ hello }")
        .execute()
        .path("hello")
        .entity(String.class)
        .satisfies(s -> assertThat(s).startsWith("Hello GraphQL Java"));
  }

  @Test
  void postResolvesAuthorAndCommentsInOneBatchEach() {
    when(api.post(3)).thenReturn(POST);
    when(api.usersByIds(List.of(1))).thenReturn(List.of(LEANNE));
    when(api.commentsByPostIds(List.of(3))).thenReturn(List.of(COMMENT));
    when(api.postsByIds(List.of(3))).thenReturn(List.of(POST));

    graphQl
        .document(
            "{ post(id: 3) { title author { name address { city geo { lat } } } comments { name post { id } } } }")
        .execute()
        .path("post.title")
        .entity(String.class)
        .isEqualTo("A title")
        .path("post.author.name")
        .entity(String.class)
        .isEqualTo("Leanne Graham")
        .path("post.author.address.geo.lat")
        .entity(Double.class)
        .isEqualTo(-37.3159)
        .path("post.comments[0].name")
        .entity(String.class)
        .isEqualTo("nice")
        .path("post.comments[0].post.id")
        .entity(Integer.class)
        .isEqualTo(3);
    verify(api).usersByIds(List.of(1));
  }

  @Test
  void unknownPostIsNull() {
    when(api.post(999)).thenReturn(null);
    graphQl.document("{ post(id: 999) { id } }").execute().path("post").valueIsNull();
  }

  @Test
  void usersListTheirPostsWithOneUpstreamCall() {
    when(api.users()).thenReturn(List.of(LEANNE, new User(2, "Ervin", "Antonette", null, null)));
    when(api.postsByUserIds(any())).thenReturn(List.of(POST));

    graphQl
        .document("{ users { id posts { id title } } }")
        .execute()
        .path("users[0].posts[0].title")
        .entity(String.class)
        .isEqualTo("A title")
        .path("users[1].posts")
        .entityList(Post.class)
        .hasSize(0);
    verify(api).postsByUserIds(List.of(1, 2));
  }

  @Test
  void queriesDeeperThanTheLimitAreRejected() {
    // The default limit is 10; Post.comments.post repeats to build a deep query.
    String deep = "{ post(id: 3) { comments { post { ".repeat(4) + "id" + " } } }".repeat(4) + " }";
    graphQl.document(deep).execute().errors().satisfy(errors -> assertThat(errors).isNotEmpty());
    verifyNoUpstreamCall();
  }

  @Test
  void upstreamFailuresAreMasked() {
    when(api.posts())
        .thenThrow(new IllegalStateException("secret upstream detail http://internal"));
    graphQl
        .document("{ posts { id } }")
        .execute()
        .errors()
        .satisfy(errors -> {
          assertThat(errors).hasSize(1);
          assertThat(errors.get(0).getMessage()).doesNotContain("secret", "internal");
        });
  }

  private void verifyNoUpstreamCall() {
    org.mockito.Mockito.verifyNoInteractions(api);
  }
}
