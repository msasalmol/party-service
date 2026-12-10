package com.tmf.bss.party.individual;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record IndividualResponse(
        UUID id,
        String href,
        @JsonProperty("@type") String type,  //  "@type": "Individual",
        String givenName,
        String familyName,
        LocalDate birthDate,
        IndividualStatus status

) {
    public static final String TYPE = "Individual";

    public static IndividualResponse from(Individual individual, String href) {
        return new IndividualResponse(individual.getId(),
                href,
                TYPE,
                individual.getGivenName(),
                individual.getFamilyName(),
                individual.getBirthDate(),
                individual.getStatus());
    }
}
