CREATE TABLE outbox_event(
    id                  UUID            NOT NULL,
    aggregate_type      VARCHAR(50)     NOT NULL,
    aggregate_id        UUID            NOT NULL,
    event_type          VARCHAR(100)    NOT NULL,
    payload             JSONB           NOT NULL,
    status              VARCHAR(20)     NOT NULL    DEFAULT 'pending',
    attempts            INT             NOT NULL    DEFAULT 0,
    created_at          TIMESTAMPTZ     NOT NULL    DEFAULT now(),
    published_at        TIMESTAMPTZ,

    CONSTRAINT pk_outbox_event PRIMARY KEY (id),

    CONSTRAINT ck_outbox_event_status CHECK ( status IN ('pending','sent','failed'))
);

CREATE INDEX idx_outbox_event_pending ON outbox_event (created_at) WHERE status='pending';