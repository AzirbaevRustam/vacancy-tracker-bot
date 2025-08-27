package org.vacancybot.commands;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.vacancybot.dto.UserRequest;
import org.vacancybot.scheduler.SchedulerService;
import org.vacancybot.service.UserService;

public class StopCommand implements BotCommand {
    private final UserService userService;
    private final SchedulerService schedulerService;
    private final TelegramClient telegramClient;

    public StopCommand(UserService userService, SchedulerService schedulerService, TelegramClient telegramClient) {
        this.userService = userService;
        this.schedulerService = schedulerService;
        this.telegramClient = telegramClient;
    }

    @Override
    public void execute(UserRequest request) {
        schedulerService.cancelTaskForUser(request.userId());
        userService.deleteUser(request.userId());
        sendTextMessage(String.valueOf(request.chatId()), "Ваши данные удалены. До свидания!");
    }

    private void sendTextMessage(String chatId, String text) {
        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .build();
        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}
