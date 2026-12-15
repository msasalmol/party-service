package com.tmf.bss.party.outbox;

import java.util.Arrays;

public enum OutboxEventStatus {
    PENDING("pending"), SENT("sent"), FAILED("failed");

    private final String value;

    OutboxEventStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static OutboxEventStatus fromValue(String value) {
        return Arrays.stream(OutboxEventStatus.values())
                .filter(val -> val.getValue().equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown outbox event status: " + value));
    }
}
