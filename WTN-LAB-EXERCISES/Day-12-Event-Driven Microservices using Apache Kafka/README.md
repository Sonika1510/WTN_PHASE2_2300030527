# Day 12 - Event-Driven Microservices using Apache Kafka

This standalone project implements the workflow `Student Registration -> Kafka Producer -> student-events -> Kafka Consumer -> Marks Service`. It does not change the earlier day folders. The local broker uses Apache's official Kafka Docker image with its single-node KRaft defaults.

## Requirements

- Java 17+
- Maven 3.6+
- Docker Desktop with its engine running

## Exercise 1: start Kafka

From the Day 12 folder, start the broker:

```powershell
docker compose up -d
docker compose ps
```

The broker is available to the applications at `localhost:9092`. The Compose file uses the official `apache/kafka:4.4.0` image and publishes Kafka's default client port.

## Exercise 2: create the topic

The Student Service declares `student-events` as a `NewTopic` bean, so it is created automatically when the producer starts and Kafka is reachable. To create or verify it manually, run:

```powershell
docker exec day12-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --if-not-exists --topic student-events --partitions 1 --replication-factor 1
docker exec day12-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --describe --topic student-events
```

## Exercises 3, 5, 6, and 7: start the producer and consumer services

Start Marks Service first in one terminal:

```powershell
cd "Day-12-Event-Driven Microservices using Apache Kafka/marks-service"
mvn spring-boot:run
```

Then start Student Service in another terminal:

```powershell
cd "Day-12-Event-Driven Microservices using Apache Kafka/student-service"
mvn spring-boot:run
```

Marks Service listens on port 8092 and consumes `student-events` using consumer group `marks-service`. Student Service listens on port 8091 and publishes registration events.

## Exercise 4: send a student registration event

Submit a registration to Student Service:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8091/api/students `
  -ContentType 'application/json' `
  -Body '{"name":"Ada Lovelace","email":"ada@example.com","department":"Computer Science"}'
```

The response includes the assigned student ID. Student Service sends a JSON event to Kafka with that ID as the message key, then returns after Kafka acknowledges the send.

## Verify that Marks Service received the event

The Marks Service listener logs each registration and keeps a small in-memory view for this exercise:

```powershell
Invoke-RestMethod http://localhost:8092/api/marks/registered-students
```

You can also inspect the raw Kafka event:

```powershell
docker exec -it day12-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic student-events --from-beginning
```

Each new registration should appear in the consumer output and in the Marks Service response.

## Stop the broker

```powershell
docker compose down
```

The broker image and the port-only Compose setup follow Apache Kafka's [official Docker quick start](https://kafka.apache.org/44/getting-started/docker/). The topic command follows Kafka's [topic administration documentation](https://kafka.apache.org/44/operations/basic-kafka-operations/).
