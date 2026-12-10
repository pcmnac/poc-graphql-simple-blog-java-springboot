# poc-graphql-simple-blog-java-springboot

A proof of concept of a simple blog **GraphQL API** (posts, comments, users) in Java with **Spring Boot** and
[Spring for GraphQL](https://docs.spring.io/spring-graphql/reference/). It is the Spring Boot sibling of the Node API
[poc-graphql-simple-blog](https://github.com/pcmnac/poc-graphql-simple-blog) and of
[poc-graphql-simple-blog-java-undertow](https://github.com/pcmnac/poc-graphql-simple-blog-java-undertow): same schema, same
data store ([JSONPlaceholder](https://jsonplaceholder.typicode.com), a fake REST API), different server stack. The two sample
clients ([React + Apollo](https://github.com/pcmnac/poc-graphql-simple-blog-client-react-apollo),
[Angular + Apollo](https://github.com/pcmnac/poc-graphql-simple-blog-client-angular-apollo)) can talk to it by pointing them at
`http://localhost:9001/graphql` (they default to the Node API on port 8080, or run this one with `PORT=8080`).

## Requirements

JDK 21 or newer (Gradle uses a Java 21 toolchain). The Gradle wrapper downloads Gradle itself; nothing else to install.

## Usage

```sh
./gradlew bootRun    # http://localhost:9001/graphql
```

```sh
curl -s localhost:9001/graphql -H 'content-type: application/json' \
  -d '{"query":"{ post(id: 3) { title author { name address { city } } comments { name } } }"}'
```

The schema is in [`src/main/resources/graphql/simple-blog.schema.graphqls`](./src/main/resources/graphql/simple-blog.schema.graphqls):
`hello`, `posts`, `post(id)` and `users`, with `Post.author`, `Post.comments`, `Comment.post` and `User.posts` as nested fields.
There are no mutations in this version. Health: `GET /actuator/health`.

**GraphiQL is not served and introspection is off by default** (the old build bundled GraphiQL; the `graphql-spring-boot`
starters it came from are unmaintained). Use any GraphQL client (Apollo Sandbox, Insomnia, curl). For local tooling that
needs the schema, run with `GRAPHQL_INTROSPECTION=true`.

## Configuration

Environment variables, all optional; see [`.env.example`](./.env.example) (Spring reads the process environment, not `.env` files).

| Variable                  | Default                                       | Purpose                                         |
| ------------------------- | --------------------------------------------- | ----------------------------------------------- |
| `PORT`                    | `9001`                                        | Listening port                                  |
| `UPSTREAM_API_URL`        | `https://jsonplaceholder.typicode.com`        | REST data store                                 |
| `UPSTREAM_TIMEOUT_MS`     | `5000`                                        | Connect and read timeout towards the data store |
| `CORS_ORIGINS`            | `http://localhost:3000,http://localhost:4200` | Allowed browser origins (no wildcard)           |
| `GRAPHQL_INTROSPECTION`   | `false`                                       | Schema introspection                            |
| `MAX_QUERY_DEPTH`         | `10`                                          | Maximum query depth                             |
| `MAX_BODY_KB`             | `100`                                         | Maximum request body size                       |

## Scripts

```sh
./gradlew check          # Spotless (google-java-format) + JUnit 5 tests: what CI runs
./gradlew spotlessApply  # fix formatting
./gradlew build          # check + executable jar in build/libs
```

## Architecture and decisions

- `resolvers/` has one `@Controller` per schema type. Nested fields use `@BatchMapping`, which collects all the objects of
  one level of the query and resolves them with **one** upstream call (`/users?id=1&id=2`...). It replaces the hand-written
  `DataLoader` classes of the first version, which also shared their cache between requests.
- `upstream/BlogApi` is the only code that talks to the REST data store (`RestClient`, connect/read timeouts).
- Hardening at the boundary: the schema is cyclic (`Post.comments.post.comments...`), so query depth is limited
  (`MaxQueryDepthInstrumentation`); request bodies are capped (`RequestBodyLimitFilter`, 413); CORS lists explicit origins;
  unexpected errors are masked as `INTERNAL_ERROR` (details only in the log); introspection and GraphiQL are off; the actuator
  exposes only `health`.
- Graceful shutdown (`server.shutdown=graceful`, 10 s per phase).
- There is no authentication: the data is public fake data. Put the API behind your own auth before pointing it at a real store.

## Supply-chain protections

- **Exact versions, no ranges.** Plugins and the Spring Boot BOM are pinned in `gradle/libs.versions.toml`; every library
  version comes from that BOM (no `+`, no `latest`).
- **Dependency verification.** `gradle/verification-metadata.xml` holds the SHA-256 of every dependency and plugin artifact;
  Gradle refuses anything that does not match. Refresh it with
  `./gradlew --write-verification-metadata sha256 check bootJar` after a version bump.
- **Wrapper pinned and verified.** `distributionSha256Sum` in `gradle-wrapper.properties`; CI validates the wrapper jar.
- **GitHub Actions pinned by SHA** (`uses: owner/repo@<sha> # vX.Y.Z`), `contents: read` permissions, CodeQL (Java) and
  dependency review on pull requests.
- **Dependabot** (`.github/dependabot.yml`) bumps Gradle and Actions weekly with a 3-day cooldown. Gradle has no
  install-time quarantine setting, so the cooldown is the only release-age delay.

## Documentation

[AGENTS.md](./AGENTS.md) (for coding agents), [docs/adr](./docs/adr/README.md) (decisions), [CONTRIBUTING.md](./CONTRIBUTING.md).

## Security

See [SECURITY.md](./SECURITY.md).

## License

MIT, see [LICENSE](./LICENSE).
