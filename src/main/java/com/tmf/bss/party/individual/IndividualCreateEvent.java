package com.tmf.bss.party.individual;

import java.time.LocalDate;
import java.util.UUID;

public record IndividualCreateEvent(
        UUID id,
        String givenName,
        String familyName,
        LocalDate birthDate,
        IndividualStatus status,
        Long version) {

    public static IndividualCreateEvent from(Individual individual) {
        return new IndividualCreateEvent(
                individual.getId(),
                individual.getGivenName(),
                individual.getFamilyName(),
                individual.getBirthDate(),
                individual.getStatus(),
                individual.getVersion());
    }
}
