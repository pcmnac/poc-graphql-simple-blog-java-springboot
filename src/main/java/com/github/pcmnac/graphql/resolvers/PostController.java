package com.github.pcmnac.graphql.resolvers;

import com.github.pcmnac.graphql.bean.Comment;
import com.github.pcmnac.graphql.bean.Post;
import com.github.pcmnac.graphql.bean.User;
import com.github.pcmnac.graphql.upstream.BlogApi;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.stereotype.Controller;

/**
 * Fields of {@code Post}. {@code @BatchMapping} collects every post of one level of the query and
 * resolves them with a single upstream call (the job the hand-written DataLoaders did before).
 */
@Controller
public class PostController {

  private final BlogApi api;

  public PostController(BlogApi api) {
    this.api = api;
  }

  @BatchMapping
  public Map<Post, User> author(List<Post> posts) {
    Map<Integer, User> usersById =
        api.usersByIds(posts.stream().map(Post::userId).distinct().toList()).stream()
            .collect(Collectors.toMap(User::id, Function.identity(), (a, b) -> a));
    Map<Post, User> result = new HashMap<>();
    for (Post post : posts) {
      User author = usersById.get(post.userId());
      if (author != null) {
        result.put(post, author);
      }
    }
    return result;
  }

  @BatchMapping
  public Map<Post, List<Comment>> comments(List<Post> posts) {
    Map<Integer, List<Comment>> byPost =
        api.commentsByPostIds(posts.stream().map(Post::id).distinct().toList()).stream()
            .collect(Collectors.groupingBy(Comment::postId));
    Map<Post, List<Comment>> result = new HashMap<>();
    for (Post post : posts) {
      result.put(post, byPost.getOrDefault(post.id(), List.of()));
    }
    return result;
  }
}
