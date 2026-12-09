package com.github.pcmnac.graphql.config;

import java.net.http.HttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
public class UpstreamConfig {

  /** The HTTP client for the upstream REST service, with connect and read timeouts. */
  @Bean
  RestClient upstreamRestClient(RestClient.Builder builder, AppProperties properties) {
    var timeout = properties.upstream().timeout();
    var factory =
        new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(timeout).build());
    factory.setReadTimeout(timeout);
    return builder.baseUrl(properties.upstream().url()).requestFactory(factory).build();
  }
}
