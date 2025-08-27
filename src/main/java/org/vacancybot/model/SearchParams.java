package org.vacancybot.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class SearchParams {
    private String regionCode;
    private Integer minExperience;
    private Integer minSalary;
    private String keyword;
}
