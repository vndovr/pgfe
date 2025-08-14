# pgfe - PostgreSQL Front-End Events for Spring Boot (Example Project)

`pgfe` is an educational example project demonstrating how to build an event-driven, transactional outbox pattern with PostgreSQL and Spring Boot. It provides a simple, annotation-based way to listen for database events and process them in your application. This project is intended for learning purposes and is **not a production-ready starter**.

## Features Demonstrated

- **Transactional Outbox Pattern**: Ensures that events are published reliably only after the business transaction is successfully committed.
- **Annotation-Driven**: Shows how to use a custom `@PgfeListener` annotation to subscribe to PostgreSQL notification channels.
- **Spring Boot Integration**: Provides an example of auto-configuration for easy setup.
- **Event Bus**: An in-memory event bus (`PgfeEventBus`) is included to decouple event producers and consumers within the application.

## How It Works

The transactional outbox pattern is a way to publish events reliably. Instead of publishing an event directly from your business logic, you insert the event into a database table (the "outbox") as part of the same transaction. After the transaction is committed, a separate process picks up the new events from the outbox and publishes them to a message broker or event bus.

This `pgfe` example automates this process:

1.  The application saves an event to an `outbox` table within a transaction.
2.  A database trigger on the `outbox` table sends a `NOTIFY` command on a specific channel.
3.  The `pgfe` components listen for these notifications.
4.  When a notification is received, `pgfe` reads the corresponding event from the `outbox` table.
5.  The event is then passed to the appropriate `@PgfeListener` method for processing.

## Running the Example

### Prerequisites

- Java 17
- Maven 3.x
- PostgreSQL

### Building the Project

```bash
mvn clean install
```

### Exploring the Code

1.  **Enable `pgfe` in the main application class:**

    The `@EnablePgfe` annotation is a key part of the example, triggering the custom auto-configuration.

    ```java
    import io.pgfe.EnablePgfe;
    import org.springframework.boot.SpringApplication;
    import org.springframework.boot.autoconfigure.SpringBootApplication;

    @SpringBootApplication
    @EnablePgfe
    public class MyApplication {
        public static void main(String[] args) {
            SpringApplication.run(MyApplication.class, args);
        }
    }
    ```

2.  **Create a listener method:**

    A Spring bean with a method annotated with `@PgfeListener` is used to listen to a PostgreSQL notification channel.

    ```java
    import io.pgfe.PgfeListener;
    import org.springframework.stereotype.Component;

    @Component
    public class MyEventListener {

        @PgfeListener(channel = "my_event_channel")
        public void handleMyEvent(String payload) {
            // Process the event payload
            System.out.println("Received event: " + payload);
        }
    }
    ```

3.  **Configure your database:**

    Make sure your `application.yaml` has the correct PostgreSQL connection details.

    ```yaml
    spring:
      datasource:
        url: jdbc:postgresql://localhost:5432/mydatabase
        username: user
        password: password
    ```

## API

The project includes a simple ping controller for health checks:

- `GET /api/v1/ping`: Returns "pong"

This can be used to verify that the application is running.