package org.vacancybot.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.vacancybot.dto.TrudvsemResponse;
import org.vacancybot.dto.TrudvsemVacancy;
import org.vacancybot.dto.VacancyContainer;
import org.vacancybot.model.SearchParams;
import org.vacancybot.model.Vacancy;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class VacancyApiService {
    public List<Vacancy> fetchVacancies(SearchParams params) {
        StringBuilder urlBuilder = new StringBuilder();

        if (params.getRegionCode() != null) {
            urlBuilder.append("https://opendata.trudvsem.ru/api/v1/vacancies/region/")
                    .append(params.getRegionCode());
        } else {
            urlBuilder.append("https://opendata.trudvsem.ru/api/v1/vacancies");
        }

        List<String> paramsList = new ArrayList<>();

        if (params.getKeyword() != null && !params.getKeyword().isEmpty()) {
            paramsList.add("text=" + URLEncoder.encode(params.getKeyword(), StandardCharsets.UTF_8));
        }

        if (params.getMinExperience() != null) {
            paramsList.add("experienceFrom=" + params.getMinExperience());
        }

        String today = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
        paramsList.add("modifiedFrom=" + URLEncoder.encode(today + "T00:00:00Z", StandardCharsets.UTF_8));

        paramsList.add("limit=50");
        paramsList.add("offset=0");

        if (!paramsList.isEmpty()) {
            urlBuilder.append("?").append(String.join("&", paramsList));
        }

        String finalUrl = urlBuilder.toString();
        HttpClient client = HttpClient.newHttpClient();
        List<Vacancy> results = new ArrayList<>();

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(finalUrl))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() == 200) {
                ObjectMapper objectMapper = new ObjectMapper();
                TrudvsemResponse trudvsemResponse = objectMapper.readValue(response.body(), TrudvsemResponse.class);

                if (trudvsemResponse.results() != null && trudvsemResponse.results().vacancies() != null) {
                    for (VacancyContainer container : trudvsemResponse.results().vacancies()) {
                        TrudvsemVacancy trudvsemVacancy = container.vacancy();

                        if (params.getMinSalary() != null) {
                            if (trudvsemVacancy.salaryMin() == null ||
                                trudvsemVacancy.salaryMin() < params.getMinSalary()) {
                                continue;
                            }
                        }

                        Vacancy vacancy = new Vacancy();
                        vacancy.setTitle(trudvsemVacancy.jobName());
                        vacancy.setCompanyName(trudvsemVacancy.company().name());

                        if (trudvsemVacancy.salaryMin() != null && trudvsemVacancy.salaryMax() != null) {
                            vacancy.setSalary(trudvsemVacancy.salaryMin() + "-" +
                                              trudvsemVacancy.salaryMax() + " руб.");
                        } else if (trudvsemVacancy.salaryMin() != null) {
                            vacancy.setSalary("от " + trudvsemVacancy.salaryMin() + " руб.");
                        } else if (trudvsemVacancy.salaryMax() != null) {
                            vacancy.setSalary("до " + trudvsemVacancy.salaryMax() + " руб.");
                        } else {
                            vacancy.setSalary("не указана");
                        }

                        vacancy.setUrl(trudvsemVacancy.vacUrl());
                        vacancy.setExperience(String.valueOf(trudvsemVacancy.requirement().experience()));

                        results.add(vacancy);
                    }
                }
            }
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Ошибка при получении вакансий: " + e.getMessage(), e);
        }

        return results;
    }
}
