package org.vacancybot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Company(
        String companycode,
        String email,
        @JsonProperty("hr-agency") boolean hrAgency,
        String inn,
        String kpp,
        String name,
        String ogrn,
        String url
) {

}