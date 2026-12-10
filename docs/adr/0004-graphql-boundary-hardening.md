# 0004: Harden the GraphQL boundary

- Status: Accepted
- Date: 2026-12-09

## Context
The schema is cyclic (`Post.comments.post.comments...`). There is no authentication: the data is public fake data from JSONPlaceholder.

## Decision
Limit query depth (`MaxQueryDepthInstrumentation`, default 10), cap request bodies (`RequestBodyLimitFilter`, 413), list CORS origins
explicitly (no wildcard), mask unexpected errors as `INTERNAL_ERROR` (details only in the log), keep introspection and GraphiQL off by
default, expose only `health` on the actuator, and shut down gracefully. Limits are set by environment variables (`.env.example`).

## Consequences
- Browsers from other origins are blocked until added to `CORS_ORIGINS`; queries deeper than 10 are rejected.
- Authentication is still out of scope; put the API behind your own before using a real store.
