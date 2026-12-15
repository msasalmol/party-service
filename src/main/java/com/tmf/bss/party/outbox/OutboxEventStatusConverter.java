package com.tmf.bss.party.outbox;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class OutboxEventStatusConverter implements AttributeConverter<OutboxEventStatus, String> {
    @Override
    public String convertToDatabaseColumn(OutboxEventStatus attribute) {
        return attribute == null ? null : attribute.getValue();
    }

    @Override
    public OutboxEventStatus convertToEntityAttribute(String dbData) {
        return dbData == null ? null : OutboxEventStatus.fromValue(dbData);
    }
}
