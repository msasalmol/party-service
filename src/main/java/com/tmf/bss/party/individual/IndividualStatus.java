package com.tmf.bss.party.individual;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;
import java.util.Objects;

public enum IndividualStatus {
    INITIALIZED("initialized"),
    VALIDATED("validated"),
    DECEASED("deceased");


    private final String value;

    IndividualStatus(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static IndividualStatus fromValue(String value) {
        if (Objects.isNull(value)) return null;
        return Arrays.stream(IndividualStatus.values())
                .filter(v -> v.value.equals(value))
                .findFirst()
                .orElseThrow(
                        () -> new IllegalArgumentException("Unknown individual status: '" + value + "'")
                );

    }
}
