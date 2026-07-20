![Status: Learning](https://img.shields.io/badge/Status-Learning-success)
![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-4.0-000000?logo=apachekafka&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F?logo=springboot&logoColor=white)
![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)

# Driver Location Event Streaming — Kafka Demo

A two-service event-streaming demo built with Apache Kafka and Spring Boot. It simulates a real-world fleet-tracking pipeline where a **producer** publishes driver location events and a **consumer** processes them in real time.

## Architecture

```
┌──────────────────────────────┐        ┌──────────────────────────────┐
│   driver-telemetry-service   │        │  location-stream-processor   │
│        (Producer)            │        │        (Consumer)            │
│                              │        │                              │
│  POST /api/v1/locations      │        │  @KafkaListener              │
│       /publish               │        │  consumeLocationEvent()      │
│           │                  │        │          │                   │
│           ▼                  │        │          ▼                   │
│   DriverTelemetryService     │        │  LocationEventConsumer       │
│           │                  │        │                              │
└───────────┼──────────────────┘        └──────────┼───────────────────┘
            │                                      │
            ▼           Kafka Topic                ▼
     ┌──────────────────────────────────────────────────┐
     │              driver-location-events              │
     │           (1 partition · 1 replica)              │
     └──────────────────────────────────────────────────┘
```

### Services

| Service | Port | Role |
|---|---|---|
| `driver-telemetry-service` | `8080` | Kafka producer — exposes a REST endpoint to publish location events |
| `location-stream-processor` | `8081` | Kafka consumer — listens on the topic and logs received events |
| Kafka (KRaft) | `29092` | Message broker — no ZooKeeper required |
| Kafbat UI | `9002` | Web UI for inspecting topics and messages |

### Event Payload

Each published event is a JSON object representing a GPS coordinate:

```json
{
  "latitude": 40.7548,
  "longitude": -73.9640
}
```

---

## Tech Stack

- **Java 21**
- **Spring Boot 4.1** (`spring-kafka`, `spring-web`)
- **Apache Kafka 4.0** — KRaft mode (no ZooKeeper)
- **Docker Compose** — local Kafka cluster
- **Maven** — multi-module build

---

## Running the Project

### Prerequisites

- Docker & Docker Compose
- Java 21
- Maven 3.9+

### 1. Start the Kafka cluster

```bash
docker compose up -d
```

Kafka will be available at `localhost:29092`. The Kafbat UI is at [http://localhost:9002](http://localhost:9002).

### 2. Start the consumer

Run the consumer first so it is ready to receive events.

```bash
cd location-stream-processor
mvn spring-boot:run
```

### 3. Start the producer

```bash
cd driver-telemetry-service
mvn spring-boot:run
```

### 4. Publish a location event

Trigger the producer to send a location event to Kafka:

```bash
curl -X POST http://localhost:8080/api/v1/locations/publish
```

Each call generates the next GPS coordinate in a simulated northeastward route starting from New York City. You should see the event logged by the consumer immediately.

---

## Key Concepts Demonstrated

- **Producer / Consumer decoupling** — the two services share only the topic name; neither is aware of the other's internals
- **Topic auto-creation** — the producer registers the topic via `TopicBuilder` on startup
- **Consumer group offset management** — `auto-offset-reset=earliest` ensures the consumer processes all events from the beginning on first start
- **KRaft mode** — Kafka 4.0 runs without ZooKeeper, using the built-in Raft consensus protocol
- **Constructor injection** — all Spring-managed dependencies use constructor injection over field injection

---