package org.vacancybot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;


public record TrudvsemVacancy(
        String id,
        String source,
        Region region,
        Company company,
        @JsonProperty("creation-date") String creationDate,
        String salary,
        @JsonProperty("salary_min") Integer salaryMin,
        @JsonProperty("salary_max") Integer salaryMax,
        @JsonProperty("job-name") String jobName,
        @JsonProperty("vac_url") String vacUrl,
        String employment,
        String schedule,
        String duty,
        Category category,
        Requirement requirement,
        Addresses addresses,
        @JsonProperty("social_protected") String socialProtected,
        Term term,
        @JsonProperty("contact_list") List<ContactList> contactList,
        @JsonProperty("contact_person") String contactPerson,
        @JsonProperty("work_places") Integer workPlaces,
        @JsonProperty("code_profession") String codeProfession,
        List<String> skills,
        @JsonProperty("workPlaceType") WorkPlaceType workPlaceType,
        List<String> shift,
        String conditions,
        @JsonProperty("trainingDays") Integer trainingDays,
        String currency
) {
}
