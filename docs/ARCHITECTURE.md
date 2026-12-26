# Architecture

## Overview

The `spring-boot-starter-audit` library provides a simple, annotation-driven audit trail for Spring Boot applications. It captures two categories of events:

- **Endpoint calls**: Methods annotated with `@Audited` produce `EndpointCalled` events.
- **Entity changes**: JPA entities annotated with `@AuditedEntity` produce `EntityChanged` events on insert, update, and delete.

Events are published to a pluggable `AuditSink`. The default sink writes one JSON line per event to the SLF4J logger named `audit`.

## Key Components

- **Annotations**: `@Audited` (method-level, with action name) and `@AuditedEntity` (type-level).
- **Event model**: `AuditEvent` abstract base with `EndpointCalled` and `EntityChanged` subclasses. `FieldChange` captures individual field modifications.
- **AuditPublisher**: Central class that receives events, applies actor resolution via `ActorProvider`, and forwards to the sink. Counts sink failures.
- **AuditSink**: Interface for event consumption; default implementation serializes to JSON using Jackson.
- **ActorProvider**: Supplies the current actor (e.g., user). Default returns `anonymous`.
- **AuditAspect**: Spring AOP aspect that intercepts `@Audited` methods, extracts HTTP request/response info, measures duration, and handles success/failure.
- **HibernateAuditListener**: Hibernate event listener that observes post-insert, post-update, and post-delete events for entities annotated with `@AuditedEntity`. It filters changed fields and applies masking.
- **AuditTransactionSynchronization**: Holds events during an active transaction and publishes them only after commit; discards on rollback.
- **Configuration**: `AuditProperties` binds `audit.enabled` and `audit.mask`. Auto-configuration is activated via `AuditAutoConfiguration` when `audit.enabled` is true.

## Transaction Handling

Entity change events are not published immediately. Instead, they are collected in a thread-local list within a transaction synchronization. This ensures that rolled-back transactions do not emit audit events. For non-transactional operations, events are published directly.

## Masking

Field names listed in `audit.mask` are replaced with `***` in both old and new values of `FieldChange` objects. Masking is applied before event publication.

## Testing

Tests use Spring Boot's test framework, H2 in-memory database, and MockMvc. Conformance tests requiring external tools are tagged with `@Tag("conformance")` and run only in CI.
