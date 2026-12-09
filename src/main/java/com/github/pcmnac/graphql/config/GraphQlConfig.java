package com.github.pcmnac.graphql.config;

import graphql.analysis.MaxQueryDepthInstrumentation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class GraphQlConfig {

  /**
   * The schema is cyclic ({@code Post.comments.post.comments...}), so without a depth limit a small
   * query can fan out into an unbounded number of upstream calls. Spring GraphQL picks up every
   * {@code Instrumentation} bean.
   */
  @Bean
  MaxQueryDepthInstrumentation maxQueryDepthInstrumentation(AppProperties properties) {
    return new MaxQueryDepthInstrumentation(properties.graphql().maxQueryDepth());
  }
}
