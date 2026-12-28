# pgfe: PostgreSQL events for Spring Boot

A small event bus for Spring Boot built on PostgreSQL `LISTEN` / `NOTIFY`. One bean publishes a text message to a
channel, and every method annotated with `@PgfeListener` for that channel receives it. No separate message broker is
needed.

**This is a learning example, not a production-ready starter.**

## How it works

1. `@EnablePgfe` registers the event bus and the listener processor.
2. At startup, the processor finds the methods annotated with `@PgfeListener`, opens one database connection and runs
   `LISTEN` for each of their channels.
3. `PgfeEventBus.publish(channel, message)` runs `NOTIFY`.
4. PostgreSQL delivers the message to every connected instance of the application, and each matching method is called in
   a thread pool.

```java
@Component
public class MyEventListener {

    @PgfeListener(channel = "my_channel")
    public void handle(String message) {
        // process the message
    }
}
```

```java
pgfeEventBus.publish("my_channel", "Hello");
```

A listener method must take a single `String` parameter.

## Run the example

You need JDK 17 or newer, Maven and Docker (for PostgreSQL).

```sh
docker compose -f developer-utils/docker-compose.yml up -d
mvn clean package
java -jar target/pgfe-1.0-SNAPSHOT.jar
```

The connection settings are in [application.yaml](src/main/resources/application.yaml) and match the Compose file.

Then publish two test messages:

```sh
curl http://localhost:8080/ping/v1
```

The log shows `Got message: Hello, world1` and `Got message: Hello, world2`. You can also send a message from `psql`:

```sql
NOTIFY topic1, 'from psql';
```

Swagger UI: http://localhost:8080/swagger-ui/index.html

## Limitations

- Messages are not stored. An instance that is not connected when a message is sent never receives it.
- PostgreSQL limits a message to less than 8000 bytes by default.
- The channel name goes into the SQL statement as is, so it must never come from user input.
- `publish` closes its connection, so do not call it inside a transaction.
  [`TransactionOutbox.afterCommit`](src/main/java/eu/ibagroup/radchuk/pgfe/service/TransactionOutbox.java) shows how to
  run code after a commit. Despite its name, it does not store events in an outbox table.

## Project structure

| Path | Purpose |
| --- | --- |
| `io.pgfe` | The event bus, the annotations and the listener processor |
| `eu.ibagroup.radchuk.pgfe` | The example application that uses them |

## License

[MIT](LICENSE)
