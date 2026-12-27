package edu.capstone.inventoryservice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inventory_outbox")
public class OutboxMessage {
    @Id
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;
    @Column(nullable = false, length = 40)
    private String topic;
    @Column(nullable = false, columnDefinition = "JSON")
    private String payload;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "published_at")
    private Instant publishedAt;

    protected OutboxMessage() {}

    public OutboxMessage(UUID id, String topic, String payload, Instant createdAt) {
        this.id = id;
        this.topic = topic;
        this.payload = payload;
        this.createdAt = createdAt;
    }

    public void markPublished(Instant time) { publishedAt = time; }
    public UUID getId() { return id; }
    public String getTopic() { return topic; }
    public String getPayload() { return payload; }
}
