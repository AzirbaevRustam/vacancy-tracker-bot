package org.vacancybot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Region(
        @JsonProperty("region_code") String regionCode,
        String name
) {
}