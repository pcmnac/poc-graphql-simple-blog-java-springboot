# 0002: Move to Spring Boot 4 and Spring for GraphQL

- Status: Accepted
- Date: 2026-12-09

## Context
The API ran on Spring Boot 1.5.2 with `graphql-java-tools`, `graphql-spring-boot-starter`, a GraphiQL starter and Unirest, built from
jcenter. Those starters are unmaintained (README).

## Decision
Use Spring Boot 4.2.0 with `spring-boot-starter-graphql` (Spring for GraphQL), Java 21 and Gradle 9.9.3. Resolvers are one `@Controller`
per type; nested fields use `@BatchMapping`, which resolves one query level with one upstream call and replaces the hand-written
DataLoaders (which also shared their cache across requests). Upstream calls go through `RestClient` over https in `BlogApi`.
Beans are records. The schema and `POST /graphql` are unchanged.

## Consequences
- GraphiQL is no longer served and introspection is off unless `GRAPHQL_INTROSPECTION=true`.
- `hello` returns a new message; config moved from `graphql.servlet.*` to environment variables; JDK 21 is required.
- This version has no mutations.
