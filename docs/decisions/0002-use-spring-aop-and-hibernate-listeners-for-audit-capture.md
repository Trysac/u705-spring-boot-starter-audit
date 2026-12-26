# Use Spring AOP and Hibernate listeners for audit capture

Status: accepted (generated, pending human review)

## Context

The starter must capture endpoint calls and entity changes without requiring developers to write explicit audit code. Spring Boot auto-configuration provides a natural integration point.

## Decision

Use Spring AOP to intercept methods annotated with `@Audited` and Hibernate post-event listeners to capture JPA entity changes annotated with `@AuditedEntity`. Transaction synchronization defers event publishing until commit to avoid false positives on rollback.

## Consequences

The starter adds a dependency on Spring AOP and Hibernate event listeners. Entity auditing only works with Hibernate as the JPA provider. Events are delivered after transaction commit, which may introduce a small delay. Masking is applied at event creation time.
