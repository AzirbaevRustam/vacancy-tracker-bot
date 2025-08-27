package org.vacancybot.dto;

public record UserRequest(
        Long userId,
        Long chatId,
        String messageText
) {
}
