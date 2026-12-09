package com.github.pcmnac.graphql.upstream;

import com.github.pcmnac.graphql.bean.Comment;
import com.github.pcmnac.graphql.bean.Post;
import com.github.pcmnac.graphql.bean.User;
import java.net.URI;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriBuilder;

/** The only place that talks to the REST data store (JSONPlaceholder). */
@Component
public class BlogApi {

  private final RestClient client;

  public BlogApi(RestClient client) {
    this.client = client;
  }

  public List<Post> posts() {
    return fetch(uri -> uri.path("/posts").build(), new ParameterizedTypeReference<>() {});
  }

  /** Returns {@code null} when the post does not exist. */
  public Post post(int id) {
    try {
      return client.get().uri("/posts/{id}", id).retrieve().body(Post.class);
    } catch (HttpClientErrorException.NotFound e) {
      return null;
    }
  }

  public List<User> users() {
    return fetch(uri -> uri.path("/users").build(), new ParameterizedTypeReference<>() {});
  }

  /** One request for many users: {@code /users?id=1&id=2}. */
  public List<User> usersByIds(Collection<Integer> ids) {
    return fetchBy("/users", "id", ids, new ParameterizedTypeReference<>() {});
  }

  public List<Post> postsByIds(Collection<Integer> ids) {
    return fetchBy("/posts", "id", ids, new ParameterizedTypeReference<>() {});
  }

  public List<Post> postsByUserIds(Collection<Integer> userIds) {
    return fetchBy("/posts", "userId", userIds, new ParameterizedTypeReference<>() {});
  }

  public List<Comment> commentsByPostIds(Collection<Integer> postIds) {
    return fetchBy("/comments", "postId", postIds, new ParameterizedTypeReference<>() {});
  }

  private <T> List<T> fetchBy(
      String path,
      String param,
      Collection<Integer> values,
      ParameterizedTypeReference<List<T>> type) {
    if (values.isEmpty()) {
      return List.of();
    }
    return fetch(uri -> uri.path(path).queryParam(param, values).build(), type);
  }

  private <T> List<T> fetch(
      Function<UriBuilder, URI> uri, ParameterizedTypeReference<List<T>> type) {
    List<T> body = client.get().uri(uri).retrieve().body(type);
    return body == null ? List.of() : body;
  }
}
