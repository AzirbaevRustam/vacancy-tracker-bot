package org.vacancybot.model;

import lombok.Data;

import java.time.LocalTime;

@Data

public class BotUser {
    private Long userId;
    private Long chatId;
    private String timeZone = "UTC";
    private SearchParams searchParams = new SearchParams();
    private LocalTime notificationTime;

    public BotUser(Long userId, Long chatId) {
        this.userId = userId;
        this.chatId = chatId;
    }

    public BotUser() {
    }
}
