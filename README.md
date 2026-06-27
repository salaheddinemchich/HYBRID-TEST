# orders-jakarta-springkafka — third migration target reference

A hand-written reference for a **third Kafka migration target**: Jakarta EE 10
(JAX-RS + CDI, no Spring Boot) using **spring-kafka** for messaging instead of
raw `kafka-clients`. Same domain, REST surface, and choreography as the
sibling `kb-test` project — only the messaging stack differs — so the three
fixtures are directly comparable:

| Fixture | Stack | Messaging |
|---|---|---|
| `kb-test` | Spring Boot | Spring Cloud GCP Pub/Sub → migrates to `spring-kafka` |
| `test-altrix-kafka` | Jakarta EE | raw `kafka-clients` + CDI/EJB (today's Altrix golden path) |
| **this project** | Jakarta EE | **`spring-kafka`** bridged manually into CDI |

## Why this needs more than a dependency swap

`@KafkaListener` only works if something registers `@EnableKafka` inside an
actual Spring `ApplicationContext`. Jakarta EE has no Spring context by
default, so this app **manually bootstraps one**, side by side with the
Jakarta CDI container that runs everything else. That means two separate DI
containers in one process, bridged in both directions:

```
                    ┌─────────────────────────┐        ┌──────────────────────────────┐
                    │   CDI container (Jakarta)│        │ Spring ApplicationContext     │
                    │                           │        │ (manually bootstrapped)       │
  JAX-RS resources ─┼─▶ OrderPublisher          │        │                                │
  (OrderResource,    │   PaymentPublisher       │        │  SpringKafkaConfig             │
   PaymentResource)  │   OrderStore             │◀───┐   │   @EnableKafka                 │
                    │   PaymentStore            │    │   │   KafkaTemplate (bean)         │
                    │                           │    │   │   ConcurrentKafkaListener-      │
                    │   SpringBeanBridge ───────┼────┼──▶│     ContainerFactory (bean)     │
                    │   (@Produces KafkaTemplate)│    │   │                                │
                    │                           │    │   │  OrderSubscriber (@Component)   │
                    │                           │    └───┼─ PaymentRequestSubscriber        │
                    │                           │        │  PaymentCompletedSubscriber      │
                    │                           │        │  NotificationSubscriber          │
                    └─────────────────────────┘        └──────────────────────────────┘
                              ▲ CdiLookup.get(...) — Spring listeners reach back into CDI
```

- **CDI → Spring** (`com.example.config.SpringBeanBridge`): a CDI
  `@Produces` method exposes the Spring-managed `KafkaTemplate` as a real
  injectable CDI bean, so `OrderPublisher`/`PaymentPublisher` (CDI beans used
  by the JAX-RS resources) just write `@Inject KafkaTemplate<String,String>`
  like anything else. No static accessor calls from business code.
- **Spring → CDI** (`com.example.config.CdiLookup`): the `@KafkaListener`
  beans (`PaymentCompletedSubscriber`, `PaymentRequestSubscriber`) live in the
  Spring context, not CDI, so to update `OrderStore`/`PaymentStore` they use
  `CDI.current().select(...)` — the standard Jakarta CDI API for reaching into
  the active CDI container from non-CDI-managed code.
- **Lifecycle**: `AppStartupListener` (`@WebListener`, a plain Servlet hook —
  the Jakarta-native equivalent of Spring Boot's auto-bootstrap) starts the
  Spring context on deploy and closes it on undeploy via
  `SpringContextBootstrapper`. Closing it matters: without it, an app-server
  hot-redeploy leaks the context and its Kafka consumer poll threads.

## Known trade-offs (this is a reference for evaluating the pattern, not an endorsement)

- Two DI containers in one app is real added complexity — most teams would
  only accept this as a transitional/bridge architecture, not a long-term
  target.
- `CdiLookup`/`SpringBeanBridge` calls are the only two places that cross the
  boundary, by design — but every new feature touching both Kafka and CDI
  state has to go through one of them.
- This pattern is harder to auto-generate reliably than either pure path
  (Jakarta EE + `kafka-clients`, or Spring Boot + `spring-kafka`) — getting
  the bootstrapper's shutdown ordering right and avoiding the CDI/Spring
  service-locator anti-pattern in business code takes more precision than a
  migrator model can be reliably trusted with today.

## Build & run

Same Payara Micro pattern as `test-altrix` (no local Maven needed):

```bash
docker run --rm -v "C:/Users/SALAH/Projects/kb-test-jakarta-springkafka:/workspace" \
  -v "C:/Users/SALAH/.m2:/root/.m2" -w /workspace \
  maven:3.9-eclipse-temurin-21-alpine mvn -B clean package -DskipTests

KAFKA_BOOTSTRAP_SERVERS=localhost:29092 java -Djava.util.logging.config.file=src/main/resources/logging.properties -jar target/orders-jakarta-springkafka-microbundle.jar --port 8086
```

`-Djava.util.logging.config.file=...` silences a known harmless GlassFish/Payara
bug (`WebappClassLoader.clearBeanELResolverCache()` NPEs during classloader
teardown on deploy — never blocks the app, just spams the console). See
`src/main/resources/logging.properties`.

Needs a real Kafka broker (not the GCP Pub/Sub emulator) — point
`KAFKA_BOOTSTRAP_SERVERS` at the `altrix-kafka` container's external listener
(`localhost:29092` per `backend/docker-compose.yml`), and pre-create the 3
topics there first (Kafka topics, unlike this project's Jakarta/CDI wiring,
auto-create on first publish if the broker has `auto.create.topics.enable=true`
— check before assuming you need to create them by hand).

## REST surface (identical to kb-test, no `/api` prefix)

- `POST /orders` — place an order
- `GET /orders/{id}/status` — `CREATED` or `PAID`
- `GET /payments/{orderId}` — look up the payment for an order
- `POST /payments/{orderId}/refund` — refund it

Set-Location "C:\Users\SALAH\Projects\kb-test-jakarta-springkafka"
$env:KAFKA_BOOTSTRAP_SERVERS = "localhost:29092"
java -jar target\orders-jakarta-springkafka-microbundle.jar --port 8082
