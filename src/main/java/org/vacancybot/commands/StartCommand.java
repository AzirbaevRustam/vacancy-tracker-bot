package org.vacancybot.commands;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.vacancybot.dto.UserRequest;
import org.vacancybot.model.BotUser;
import org.vacancybot.scheduler.SchedulerService;
import org.vacancybot.service.UserService;

import java.util.Optional;

public class StartCommand implements BotCommand {
    private final UserService userService;
    private final SchedulerService schedulerService;
    private final TelegramClient telegramClient;

    public StartCommand(UserService userService, SchedulerService schedulerService, TelegramClient telegramClient) {
        this.userService = userService;
        this.schedulerService = schedulerService;
        this.telegramClient = telegramClient;
    }

    @Override
    public void execute(UserRequest request) {
        Optional<BotUser> existingUser = userService.getUserById(request.userId());

        if (existingUser.isPresent()) {
            BotUser user = existingUser.get();
            String message = "Vacancy Tracker Bot приветствует вас!\n" +
                             "Вы ранее регистрировались в нашем боте, можете приступать к его использованию.\n" +
                             "Сейчас используется часовой пояс " + user.getTimeZone() +
                             ", для изменения введите, например /timezone UTC+3\n\n" +
                             "Используйте команду /menu для получения списка команд.";
            sendTextMessage(request.chatId(), message);
        } else {
            BotUser user = userService.getOrCreateUser(request.userId(), request.chatId());
            schedulerService.scheduleTaskForUser(user);

            String message = "Вы успешно зарегистрированы в Vacancy Tracker Bot!\n" +
                             "Будет использован часовой пояс UTC, для изменения введите " +
                             "часовой пояс в формате /timezone UTC+3.\n\n" +
                             "Используйте команду /menu для получения списка команд.";
            sendTextMessage(request.chatId(), message);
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