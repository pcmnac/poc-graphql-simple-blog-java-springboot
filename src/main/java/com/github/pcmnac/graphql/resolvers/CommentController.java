package com.github.pcmnac.graphql.resolvers;

import com.github.pcmnac.graphql.bean.Comment;
import com.github.pcmnac.graphql.bean.Post;
import com.github.pcmnac.graphql.upstream.BlogApi;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.stereotype.Controller;

@Controller
public class CommentController {

  private final BlogApi api;

  public CommentController(BlogApi api) {
    this.api = api;
  }

  @BatchMapping
  public Map<Comment, Post> post(List<Comment> comments) {
    Map<Integer, Post> postsById =
        api.postsByIds(comments.stream().map(Comment::postId).distinct().toList()).stream()
            .collect(Collectors.toMap(Post::id, Function.identity(), (a, b) -> a));
    Map<Comment, Post> result = new HashMap<>();
    for (Comment comment : comments) {
      Post post = postsById.get(comment.postId());
      if (post != null) {
        result.put(comment, post);
      }
    }
    return result;
  }
}
