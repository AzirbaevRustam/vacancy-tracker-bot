package org.vacancybot.commands;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.vacancybot.dto.UserRequest;
import org.vacancybot.exception.InvalidTimeZoneException;
import org.vacancybot.service.UserService;

import java.time.ZoneId;

public class TimeZoneCommand implements BotCommand, ParameterizedCommand {
    private final UserService userService;
    private final TelegramClient telegramClient;

    public TimeZoneCommand(UserService userService, TelegramClient telegramClient) {
        this.userService = userService;
        this.telegramClient = telegramClient;
    }

    @Override
    public void execute(UserRequest request) {
        sendTextMessage(request.chatId(),
                "Для изменения часового пояса введите команду в формате: /timezone UTC+3\n" +
                "Примеры: /timezone UTC+3, /timezone UTC-5, /timezone UTC+3:30");
    }

    @Override
    public void execute(UserRequest request, String parameters) {
        if (!isValidTimeZone(parameters)) {
            throw new InvalidTimeZoneException(parameters);
        }

        userService.updateUserTimeZone(request.userId(), parameters);
        sendTextMessage(request.chatId(), "Часовой пояс установлен: " + parameters);
    }

    private boolean isValidTimeZone(String timeZone) {
        if (timeZone == null || !timeZone.startsWith("UTC")) {
            return false;
        }

        try {
            String zoneIdStr = timeZone.replace("UTC", "GMT");
            ZoneId.of(zoneIdStr);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void sendTextMessage(Long chatId, String text) {
        SendMessage message = SendMessage.builder()
                .chatId(chatId.toString())
                .text(text)
                .build();
        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}
