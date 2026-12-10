# Architecture decision records

Short records of decisions that shape this repo. Format (MADR-lite): Title, Status, Context, Decision, Consequences.

| ADR | Title |
| --- | --- |
| [0001](./0001-exact-versions-and-dependency-verification.md) | Exact versions and Gradle dependency verification |
| [0002](./0002-spring-boot-4-and-spring-for-graphql.md) | Move to Spring Boot 4 and Spring for GraphQL |
| [0003](./0003-ci-and-security-scanning.md) | CI, CodeQL, dependency review and SHA-pinned actions |
| [0004](./0004-graphql-boundary-hardening.md) | Harden the GraphQL boundary |

## Adding one
Copy the last file, use the next number and a short kebab-case name, set `Status` (`Proposed`, `Accepted`, `Superseded by NNNN`),
date it, and add a row above. Do not rewrite an accepted ADR; write a new one that supersedes it.
