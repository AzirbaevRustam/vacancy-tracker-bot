package org.vacancybot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;


public record TrudvsemResponse(
        String status,
        @JsonProperty("request") Object request,
        Meta meta,
        Results results
) {
}
