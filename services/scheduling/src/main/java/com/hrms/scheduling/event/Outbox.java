package com.hrms.scheduling.event;

import com.hrms.scheduling.entity.OutboxEvent;
import com.hrms.scheduling.enums.EventType;
import com.hrms.scheduling.repository.OutboxEventRepository;
import com.hrms.scheduling.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

// The messages for the other services. Save the message in the same method as your change. Then both are saved, or nothing.
// Nobody sends them yet. That comes when RabbitMQ or Kafka is decided, and your code stays as it is.
@Component
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY) // only works inside a transaction
public class Outbox {
    private final OutboxEventRepository outboxEventRepository;

    public void save(EventType eventType, UUID entityId) {
        save(eventType, entityId, null);
    }

    // With an employee when the message is about one person.
    public void save(EventType eventType, UUID entityId, UUID employeeId) {
        OutboxEvent event = new OutboxEvent();
        event.setTenantId(CurrentUser.tenantId().orElseThrow());
        event.setEventType(eventType);
        event.setEmployeeId(employeeId);
        event.setEntityId(entityId);
        event.setOccurredAt(Instant.now());
        outboxEventRepository.save(event);
    }
}
