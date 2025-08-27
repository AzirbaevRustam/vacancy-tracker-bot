package org.vacancybot.model;

import lombok.Data;

@Data

public class Vacancy {
    private String title;
    private String companyName;
    private String salary;
    private String experience;
    private String url;
}
