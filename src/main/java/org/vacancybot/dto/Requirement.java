package org.vacancybot.dto;

public record Requirement(
        String education,
        String qualification,
        int experience
) {
}