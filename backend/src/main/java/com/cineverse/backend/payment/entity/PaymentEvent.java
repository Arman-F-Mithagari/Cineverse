
package com.cineverse.backend.payment.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "payment_events",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "payment_events_gateway_gateway_event_id_key",
                        columnNames = {"gateway", "gateway_event_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_payment_events_payment",
                        columnList = "payment_id"
                )
        }
)
public class PaymentEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "payment_event_id", updatable = false, nullable = false)
    private UUID paymentEventId;

    @Column(name = "payment_id")
    private UUID paymentId;

    @Column(name = "gateway", nullable = false, length = 50)
    private String gateway;

    @Column(name = "gateway_event_id", nullable = false, length = 150)
    private String gatewayEventId;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload", nullable = false, columnDefinition = "jsonb")
    private String payload;

    @Column(name = "processed", nullable = false)
    private Boolean processed = false;

    @Column(name = "received_at", nullable = false, updatable = false)
    private Instant receivedAt;

    @Column(name = "processed_at")
    private Instant processedAt;

    protected PaymentEvent() {
    }

    public PaymentEvent(
            String gateway,
            String gatewayEventId,
            String eventType,
            String payload
    ) {
        this.gateway = gateway;
        this.gatewayEventId = gatewayEventId;
        this.eventType = eventType;
        this.payload = payload;
        this.processed = false;
    }

    @PrePersist
    protected void onCreate() {
        this.receivedAt = Instant.now();
    }

    public void assignPayment(UUID paymentId) {
        this.paymentId = paymentId;
    }

    public void markProcessed() {
        this.processed = true;
        this.processedAt = Instant.now();
    }

    public UUID getPaymentEventId() {
        return paymentEventId;
    }

    public UUID getPaymentId() {
        return paymentId;
    }

    public String getGateway() {
        return gateway;
    }

    public String getGatewayEventId() {
        return gatewayEventId;
    }

    public String getEventType() {
        return eventType;
    }

    public String getPayload() {
        return payload;
    }

    public Boolean getProcessed() {
        return processed;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }
}

