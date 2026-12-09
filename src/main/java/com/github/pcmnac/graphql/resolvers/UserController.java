package com.github.pcmnac.graphql.resolvers;

import com.github.pcmnac.graphql.bean.Post;
import com.github.pcmnac.graphql.bean.User;
import com.github.pcmnac.graphql.upstream.BlogApi;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.stereotype.Controller;

@Controller
public class UserController {

  private final BlogApi api;

  public UserController(BlogApi api) {
    this.api = api;
  }

  @BatchMapping
  public Map<User, List<Post>> posts(List<User> users) {
    Map<Integer, List<Post>> byUser =
        api.postsByUserIds(users.stream().map(User::id).distinct().toList()).stream()
            .collect(Collectors.groupingBy(Post::userId));
    Map<User, List<Post>> result = new HashMap<>();
    for (User user : users) {
      result.put(user, byUser.getOrDefault(user.id(), List.of()));
    }
    return result;
  }
}
