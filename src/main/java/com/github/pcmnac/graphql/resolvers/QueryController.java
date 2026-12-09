package com.github.pcmnac.graphql.resolvers;

import com.github.pcmnac.graphql.bean.Post;
import com.github.pcmnac.graphql.bean.User;
import com.github.pcmnac.graphql.upstream.BlogApi;
import java.util.List;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class QueryController {

  private final BlogApi api;

  public QueryController(BlogApi api) {
    this.api = api;
  }

  @QueryMapping
  public String hello() {
    return "Hello GraphQL Java (Spring for GraphQL + Spring Boot)";
  }

  @QueryMapping
  public List<Post> posts() {
    return api.posts();
  }

  @QueryMapping
  public Post post(@Argument int id) {
    return api.post(id);
  }

  @QueryMapping
  public List<User> users() {
    return api.users();
  }
}
