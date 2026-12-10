# AGENTS.md

GraphQL API for a simple blog (posts, comments, users) in Java 21 with Spring Boot 4 and Spring for GraphQL. A PoC; same schema as the
Node API `pcmnac/poc-graphql-simple-blog`, same data store (JSONPlaceholder over REST). Query-only (no mutations). Default port 9001.

## Layout
- `src/main/java/com/github/pcmnac/graphql/` `resolvers/` (one `@Controller` per type, `@BatchMapping` for nested fields), `upstream/BlogApi`
  (the only code that calls the REST service), `config/` (env-based properties, GraphQL config), `web/RequestBodyLimitFilter`, `bean/` records.
- `src/main/resources/graphql/simple-blog.schema.graphqls` schema; `application.yml` config; `.env.example` lists the env vars.
- `src/test/java/` JUnit 5 tests. `gradle/libs.versions.toml` versions; `gradle/verification-metadata.xml` checksums.
- `.github/workflows/` CI (`ci.yml`) and CodeQL (`codeql.yml`). `docs/adr/` decisions.

## Commands
- `./gradlew check` Spotless (google-java-format) + tests (what CI runs, together with `bootJar`)
- `./gradlew spotlessApply` fix formatting; `./gradlew build` check + jar in `build/libs`
- `./gradlew bootRun` run on http://localhost:9001/graphql (JDK 21 toolchain; wrapper downloads Gradle)

## Conventions
- All versions are exact: plugins and the Spring Boot BOM in `gradle/libs.versions.toml`, libraries come from the BOM. No `+` or `latest`.
- Gradle dependency verification is on. After a version bump refresh with
  `./gradlew --write-verification-metadata sha256 check bootJar` and commit `gradle/verification-metadata.xml`.
- The Gradle wrapper is pinned with `distributionSha256Sum`; do not edit `gradle-wrapper.properties` by hand without updating it.
- GitHub Actions are pinned by full commit SHA with a `# vX.Y.Z` comment. Dependabot commits start with the `⬆️` prefix.
- Config only through environment variables.

## Do not
- Loosen pins, disable dependency verification, serve GraphiQL, enable wildcard CORS, or commit secrets or `.env` files.
- Add deploy jobs or secrets to the workflows.
