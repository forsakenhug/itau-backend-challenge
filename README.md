# Itaú Backend Challenge

[![Java CI](https://github.com/forsakenhug/itau-backend-challenge/actions/workflows/java.yml/badge.svg)](https://github.com/forsakenhug/itau-backend-challenge/actions/workflows/java.yml)

An independent implementation of the Itaú backend challenge. This REST API records transactions and computes statistics over a rolling **60-second** window. It is not an official Itaú project.

## Stack

- Java 21 and Spring Boot
- Maven Wrapper and Bean Validation
- In-memory storage; no external database

## Run locally

Install **JDK 21**. The Maven Wrapper downloads the pinned Maven version, so a separate Maven installation is not required.

~~~bash
./mvnw spring-boot:run
~~~


In PowerShell, run `.\mvnw.cmd spring-boot:run`.

The API listens at `http://localhost:8081`.

## Endpoints

| Method | Path | Behavior |
| --- | --- | --- |
| POST | `/transacao` | Records a valid transaction and returns `201`. |
| GET | `/estatistica` | Returns the count, sum, average, minimum, and maximum for the current window. |
| DELETE | `/transacao` | Clears all in-memory transactions and returns `200`. |

### End-to-end example

The example uses the current UTC timestamp so the transaction falls inside the statistics window.

~~~bash
curl -i http://localhost:8081/transacao \
  -H 'Content-Type: application/json' \
  -d "{\"valor\":123.45,\"dataHora\":\"$(date -u +%Y-%m-%dT%H:%M:%SZ)\"}"

curl http://localhost:8081/estatistica
~~~

The amount must be nonnegative and the timestamp cannot be in the future. Malformed JSON or missing fields return `400`; negative amounts or future timestamps return `422`. Restarting the application clears its in-memory data. The window length is configurable in [`application.properties`](src/main/resources/application.properties).

## Implementation notes

- Timestamps are compared as instants, regardless of the UTC offset in the request.
- The default interval is `(now - 60 seconds, now]`. Older transactions are accepted, but they are neither retained nor counted in the active window.
- Amounts use `BigDecimal`. The sum, minimum, and maximum are computed in a single pass over a consistent snapshot of the window.

## Tests

~~~bash
./mvnw verify
~~~

In PowerShell, run `.\mvnw.cmd verify`. Tests cover the window boundary, aggregation, validation, and the HTTP endpoints.
