package org.vacancybot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;


public record VacancyContainer(
        @JsonProperty("vacancy") TrudvsemVacancy vacancy
) {
}
