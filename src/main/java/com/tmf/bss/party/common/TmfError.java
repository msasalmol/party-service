package com.tmf.bss.party.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.HttpStatusCode;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TmfError(
        String code,
        String reason,
        String message,
        String status,
        String referenceError,
        @JsonProperty("@type") String type
) {
    public static TmfError of(HttpStatusCode status, String reason, String message) {
        return new TmfError(
                "PARTY-" + status.value(),          // code, e.g. PARTY-404
                reason,
                message,
                String.valueOf(status.value()),     // TMF status is a string: "404"
                null,                               // no documentation URL yet
                "Error");
    }
}
