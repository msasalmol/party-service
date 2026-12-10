package com.tmf.bss.party.individual;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;


@Converter(autoApply = true) // Automatically applies to all IndividualStatus fields in JPA
public class IndividualStatusConverter implements AttributeConverter<IndividualStatus, String> {
    @Override
    public String convertToDatabaseColumn(IndividualStatus status) {
        return status == null ? null : status.getValue();
    }

    @Override
    public IndividualStatus convertToEntityAttribute(String dbData) {
        return (dbData == null) ? null : IndividualStatus.fromValue(dbData);
    }
}
