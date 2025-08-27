package org.vacancybot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;


public record Results(
        @JsonProperty("vacancies") List<VacancyContainer> vacancies
) {
}
