package org.vacancybot.dto;

public record Address(
        String location,
        String lng,
        String lat
) {
}