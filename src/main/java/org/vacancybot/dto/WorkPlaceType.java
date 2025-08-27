package org.vacancybot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;


public record WorkPlaceType(
        @JsonProperty("workPlaceForeign") boolean workPlaceForeign,
        @JsonProperty("workPlaceOrdinary") boolean workPlaceOrdinary,
        @JsonProperty("workPlaceQuota") boolean workPlaceQuota,
        @JsonProperty("workPlaceSpecial") boolean workPlaceSpecial
) {
}
