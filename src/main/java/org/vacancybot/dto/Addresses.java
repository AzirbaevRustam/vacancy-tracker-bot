package org.vacancybot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record Addresses(
        @JsonProperty("address") List<Address> address
) {
}

