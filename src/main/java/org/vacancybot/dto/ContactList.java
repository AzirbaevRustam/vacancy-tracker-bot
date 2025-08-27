package org.vacancybot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;


public record ContactList(
        @JsonProperty("contact_type") String contactType,
        @JsonProperty("contact_value") String contactValue
) {
}