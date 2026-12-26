# Spring Boot Starter Audit

A Spring Boot starter that records endpoint calls and entity changes as typed audit events, with pluggable sinks, actor resolution, and sensitive field masking.

## Installation

The library is not yet published to a public repository. To use it, clone this repository and install it locally:

```bash
git clone https://github.com/Trysac/u705-spring-boot-starter-audit.git
cd u705-spring-boot-starter-audit
mvn install
```

Then add the dependency to your project:

```xml
<dependency>
    <groupId>io.github.trysac</groupId>
    <artifactId>spring-boot-starter-audit</artifactId>
    <version>0.1.0</version>
</dependency>
```

## Usage

### Endpoint Auditing

Annotate controller methods with `@Audited`:

```java
@RestController
public class OrderController {

    @GetMapping("/orders/{id}")
    @Audited("order.create")
    public Order getOrder(@PathVariable String id) {
        // ...
    }
}
```

Each call publishes an `EndpointCalled` event with action, HTTP method, path template, status, duration, and outcome.

### Entity Auditing

Annotate JPA entities with `@AuditedEntity`:

```java
@Entity
@AuditedEntity
public class Order {
    @Id @GeneratedValue private Long id;
    private String item;
    private int amount;
    // getters, setters
}
```

Saving, updating, or deleting such an entity publishes an `EntityChanged` event. Updates include only the changed fields with old and new values.

### Masking Sensitive Fields

Configure fields to be masked in configuration:

```properties
audit.mask=password,card
```

Values of these fields appear as `***` in entity events.

### Custom Actor Provider

Provide a bean of type `ActorProvider` to supply the actor (user). Default is `anonymous`.

### Custom Sink

Provide a bean of type `AuditSink` to replace the default sink (which logs JSON to logger `audit`).

### Configuration Properties

| Property | Default | Description |
|----------|---------|-------------|
| `audit.enabled` | `true` | Enable/disable auditing. |
| `audit.mask` | empty | List of field names to mask. |

## How to Verify

Run the tests:

```bash
mvn test
```

Ensure that JaCoCo coverage is at least 80%:

```bash
java scripts/Check.java
```

Conformance tests (tagged `conformance`) are excluded by default and only run in CI.

## Documentation

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for design details.
