package com.hrms.scheduling.entity;

import com.hrms.scheduling.enums.EventType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

// A message for the other services. It waits in this table until it's sent.
// It doesn't extend BaseEntity, because the job that sends the messages later works for all companies.
@Entity
@Table(name = "outbox_events")
@Getter
@Setter
public class OutboxEvent {
    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id; // the eventId. If a message comes twice, the others see it by this id

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 50)
    private EventType eventType;

    @Column(name = "employee_id")
    private UUID employeeId; // null when the message isn't about one person

    @Column(name = "entity_id", nullable = false)
    private UUID entityId; // what was created or changed

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(name = "sent_at")
    private Instant sentAt; // null until it's sent
}
