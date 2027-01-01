-- The messages for the other services. A message is saved together with the change, and sent afterwards.
CREATE TABLE outbox_events (
    id UUID PRIMARY KEY, -- the eventId. If a message comes twice, the others see it by this id
    tenant_id UUID NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    employee_id UUID, -- empty when the message isn't about one person
    entity_id UUID NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    sent_at TIMESTAMPTZ -- empty until it's sent
);

CREATE INDEX idx_outbox_events_not_sent ON outbox_events (occurred_at) WHERE sent_at IS NULL;
