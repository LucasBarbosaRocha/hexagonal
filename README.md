# Hexagonal

A customer registration API built to study **Hexagonal Architecture (Ports and Adapters)** with Java 17 and Spring Boot 3. The business rules live in a core that does not depend on Spring, MongoDB or Kafka.

This is a study project, built while following a course. The focus is the project structure, not a production-ready API.

## Architecture

```mermaid
flowchart LR
    REST[REST controller] --> IN
    CONSUMER[Kafka consumer] --> IN
    subgraph core [application]
        IN[input ports] --> UC[use cases]
        UC --> OUT[output ports]
    end
    OUT --> MONGO[(MongoDB)]
    OUT --> FEIGN[Address API via OpenFeign]
    OUT --> PRODUCER[Kafka producer]
```

| Package | Role |
|---|---|
| `application/core/domain` | Domain classes, plain Java |
| `application/core/usecase` | Business rules, plain Java |
| `application/ports/in` | What the application offers |
| `application/ports/out` | What the application needs from the outside |
| `adapters/in` | REST controller and Kafka consumer, which call the input ports |
| `adapters/out` | MongoDB, address API and Kafka producer, which implement the output ports |
| `config` | Creates the use cases as Spring beans, so the core needs no Spring annotations |

Each adapter has its own model (`CustomerRequest`, `CustomerEntity`, `CustomerMessage`), and MapStruct converts it to the domain. A change in the database or in the API contract stays in its adapter.

## Main flow

1. `POST /api/v1/customers` receives name, CPF (Brazilian taxpayer ID) and zip code.
2. The use case looks up the address by zip code in an external API.
3. The customer is saved with `isValidCpf = false`.
4. The CPF is sent to the `tp-cpf-validation` topic.
5. An external service, not part of this repository, validates the CPF and publishes the customer to `tp-cpf-validated`.
6. The consumer receives the message and updates the customer.

## Running

Requirements: JDK 17 or 21, and Docker.

```shell
docker compose up -d
./mvnw spring-boot:run
```

Docker Compose starts MongoDB, Kafka and a fake address API (WireMock), which returns the same address for every zip code.

## Trying it out

Create a customer:

```shell
curl -i -X POST localhost:8080/api/v1/customers \
  -H 'Content-Type: application/json' \
  -d '{"name": "Ana", "cpf": "00000000000", "zipCode": "79000000"}'
```

The API does not return the new id, so get it from MongoDB:

```shell
docker compose exec mongo mongosh hexagonal --quiet --eval 'db.customers.find()'
```

Play the role of the validation service, replacing `<id>`:

```shell
echo '{"id": "<id>", "name": "Ana", "cpf": "00000000000", "zipCode": "79000000", "isValidCpf": true}' |
  docker compose exec -T kafka kafka-console-producer --bootstrap-server kafka:29092 --topic tp-cpf-validated
```

Check that `isValidCpf` is now `true`:

```shell
curl localhost:8080/api/v1/customers/<id>
```

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/v1/customers` | Create a customer |
| `GET` | `/api/v1/customers/{id}` | Find a customer |
| `PUT` | `/api/v1/customers/{id}` | Update a customer |
| `DELETE` | `/api/v1/customers/{id}` | Delete a customer |

## Tests

```shell
./mvnw test
```

`InsertCustomerUseCaseTest` shows the main benefit of the architecture: the use case is tested with plain Java, without Spring, a database or a broker.

## Known limitations

- An unknown id returns `500` instead of `404`.
- `PUT` sets `isValidCpf` back to `false` and does not request a new validation.
