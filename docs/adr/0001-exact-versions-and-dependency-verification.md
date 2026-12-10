# 0001: Exact versions and Gradle dependency verification

- Status: Accepted
- Date: 2026-12-09

## Context
The 2018 build used Gradle 4.4, jcenter and floating setups. A changed or malicious artifact would be picked up silently.

## Decision
- Plugins and the Spring Boot BOM are pinned in `gradle/libs.versions.toml`; every library version comes from that BOM (no `+`, no `latest`).
- Gradle dependency verification is on: `gradle/verification-metadata.xml` holds SHA-256 checksums for every dependency and plugin
  artifact. It was regenerated from a clean Gradle home because CI resolves plugin BOMs that a warm local cache never fetched.
- The wrapper (Gradle 9.9.3) is pinned with `distributionSha256Sum`; CI validates the wrapper jar through `gradle/actions/setup-gradle`.
- Dependabot moves Gradle and Actions weekly with a 3-day cooldown (7 days for Gradle majors). Gradle has no install-time
  release-age setting, so the cooldown is the only delay.

## Consequences
- Every version bump needs a refresh of the verification metadata (`./gradlew --write-verification-metadata sha256 check bootJar`).
- Gradle refuses any artifact whose checksum does not match.
