package com.github.pcmnac.graphql.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.util.unit.DataSize;
import org.springframework.validation.annotation.Validated;

/** Application settings, bound from the {@code app.*} keys of application.yml (fed by env vars). */
@Validated
@ConfigurationProperties("app")
public record AppProperties(Upstream upstream, Graphql graphql) {

  /** The REST service that acts as the data store. */
  public record Upstream(
      @DefaultValue("https://jsonplaceholder.typicode.com") String url,
      @DefaultValue("5s") Duration timeout) {}

  /** Limits applied at the GraphQL/HTTP boundary. */
  public record Graphql(
      @DefaultValue("10") int maxQueryDepth, @DefaultValue("100KB") DataSize maxBodySize) {}
}
