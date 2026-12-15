# MedSync — Appointment Service

Coordinates doctor appointment scheduling, status updates, and cross-service enrichment.

## Responsibilities
- Appointment booking, lookup, and status updates in MySQL (`<db_name>`)
- Parallel OpenFeign lookups to Staff and Patient services using `CompletableFuture` on a bounded `feignExecutor` with `TaskDecorator` context propagation
- Resilience4j `@CircuitBreaker` fallbacks and custom Feign `ErrorDecoder`
- Micrometer + Zipkin distributed tracing and OpenAPI 3 documentation
