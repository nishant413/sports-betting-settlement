# Sports Betting Settlement Service

## Overview

This project simulates a sports betting settlement workflow using an event-driven architecture with Kafka and a mocked RocketMQ layer.

The system processes event outcomes and settles bets based on matching criteria.

---

## Architecture Flow

```
 Client
   │ POST /events
   ▼
 REST API ──► Kafka Producer ──► [event-outcomes]
                                        │
                                        ▼
                               Kafka Consumer
                                        │
                                        ▼
                               Settlement Service
                               (match & calculate)
                                        │
                                        ▼
                               RocketMQ Producer (mocked)
                                        │
                                        ▼
                               Simulated Consumer
                                        │
                                        ▼
                               Bet Settlement (in-memory DB)
```

---

## Tech Stack

- Java 17+
- Spring Boot
- Apache Kafka
- Maven
- Docker
- In-memory data store (HashMap)

---

## Features Implemented

- REST API to publish event outcomes
- Dummy bet data is preloaded at application startup for testing purposes
- Matching bets with event outcomes
- Settlement logic with win/loss calculation
- RocketMQ producer (mocked as per instructions)
- Simulated RocketMQ consumer for completing the flow
- Idempotent processing using a `settled` flag

---

## Data Models

### EventOutcome

| Field | Description |
|---|---|
| `eventId` | Unique event identifier |
| `eventName` | Name of the event |
| `eventWinnerId` | ID of the winning team/player |

### Bet

| Field | Description |
|---|---|
| `betId` | Unique bet identifier |
| `userId` | User who placed the bet |
| `eventId` | Event the bet is placed on |
| `eventMarketId` | Market identifier |
| `eventWinnerId` | User's predicted winner |
| `betAmount` | Amount wagered |
| `settled` | Idempotency flag |

### BetSettlement

| Field | Description |
|---|---|
| `betId` | Reference to the original bet |
| `won` | Whether the bet was won |
| `payoutAmount` | Calculated payout |

---

## Important Assumptions

- `eventWinnerId` in Bet is treated as the **predicted winner selected by the user**
- RocketMQ is **mocked**, as allowed in the assignment
- In-memory database is used instead of persistent storage
- At-least-once message delivery is assumed

---

## How to Run

There are two ways to run this project: **automated via `start.sh`** (recommended) or **manually** step by step.

---

## Option 1 — Quick Start with `start.sh` (Recommended)

This script handles everything in one command: starts Kafka, creates the topic, and runs the app.

- If a pre-built JAR exists in `target/`, it is used directly.
- If not, `mvn clean install` runs automatically before starting.

### Prerequisites

- Docker
- Maven (only required if `target/` does not contain a built JAR)

### Run

```bash
# Make executable (first time only)
chmod +x start.sh

./start.sh
```

Logs stream automatically in the terminal. Press `Ctrl+C` to stop following logs — the app continues running.

### Stop

```bash
docker compose down
```

---

## Option 2 — Manual Setup

Follow these steps if you prefer to run each component individually.

### Prerequisites

- Java 17 or higher
- Maven
- Docker

---

### Step 1 — Start Kafka

```bash
docker run -d \
  --name kafka \
  -p 9092:9092 \
  -e KAFKA_NODE_ID=1 \
  -e KAFKA_PROCESS_ROLES=broker,controller \
  -e KAFKA_LISTENERS=PLAINTEXT://:9092,CONTROLLER://:9093 \
  -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 \
  -e KAFKA_LISTENER_SECURITY_PROTOCOL_MAP=CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT \
  -e KAFKA_CONTROLLER_QUORUM_VOTERS=1@kafka:9093 \
  -e KAFKA_CONTROLLER_LISTENER_NAMES=CONTROLLER \
  -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 \
  apache/kafka:latest
```

Wait ~10 seconds for Kafka to be ready before proceeding.

---

### Step 2 — Create Kafka Topic

```bash
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh \
  --create --if-not-exists \
  --topic event-outcomes \
  --bootstrap-server localhost:9092 \
  --partitions 1 \
  --replication-factor 1
```

Verify the topic was created:

```bash
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh \
  --list \
  --bootstrap-server localhost:9092
```

---

### Step 3 — Build and Run the Application

```bash
mvn clean install -DskipTests
mvn spring-boot:run
```

The application starts on `http://localhost:8080`.

---

## Testing

Once the application is running (via either option), use the following to trigger and verify the flow.

### Trigger an Event

**Mac / Linux**

```bash
curl -X POST http://localhost:8080/events \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "E1",
    "eventName": "Match A",
    "eventWinnerId": "T1"
  }'
```

**Windows (PowerShell)**

```powershell
curl -X POST http://localhost:8080/events `
  -H "Content-Type: application/json" `
  -d "{ \"eventId\": \"E1\", \"eventName\": \"Match A\", \"eventWinnerId\": \"T1\" }"
```

### Expected Output (Logs)

```
Processing event: E1
Found 2 bets for event E1
Processing bet: B2
Bet result -> won: false, payout: 0.0
Sending to RocketMQ: BetSettlement(betId=B2, won=false, payoutAmount=0.0)
Processing bet: B1
Bet result -> won: true, payout: 200.0
Sending to RocketMQ: BetSettlement(betId=B1, won=true, payoutAmount=200.0)
```

---

## Idempotency Handling

A `settled` flag is introduced in the `Bet` model to prevent duplicate processing in the event of repeated Kafka messages.

---

## What Could Be Improved

- Persistent database (e.g., PostgreSQL)
- Retry mechanisms and dead-letter queues
- Proper RocketMQ integration
- Schema validation for Kafka messages
- Observability (metrics, tracing, structured logging)

---

## Notes

This implementation focuses on clarity, correctness, and completeness within the suggested time constraint (~90 minutes).
