package org.vacancybot.commands;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.vacancybot.dto.UserRequest;
import org.vacancybot.exception.NotificationTimeNotSetException;
import org.vacancybot.exception.UserNotFoundException;
import org.vacancybot.model.BotUser;
import org.vacancybot.scheduler.SchedulerService;
import org.vacancybot.service.UserService;

public class ReadyCommand implements BotCommand {
    private final UserService userService;
    private final SchedulerService schedulerService;
    private final TelegramClient telegramClient;

    public ReadyCommand(UserService userService, SchedulerService schedulerService, TelegramClient telegramClient) {
        this.userService = userService;
        this.schedulerService = schedulerService;
        this.telegramClient = telegramClient;
    }

    @Override
    public void execute(UserRequest request) {
        BotUser user = userService.getUserById(request.userId())
                .orElseThrow(() -> new UserNotFoundException(request.userId()));

        if (user.getNotificationTime() == null) {
            throw new NotificationTimeNotSetException();
        }

        schedulerService.cancelTaskForUser(request.userId());
        schedulerService.scheduleTaskForUser(user);

        StringBuilder messageText = new StringBuilder();
        messageText.append("Запланировано выполнение задачи нотификации на ")
                .append(user.getNotificationTime().toString())
                .append(".\nБудут искаться новые вакансии по следующим параметрам:\n\n");

        if (user.getSearchParams().getRegionCode() != null) {
            messageText.append("Регион: код ").append(user.getSearchParams().getRegionCode()).append("\n");
        }
        if (user.getSearchParams().getMinSalary() != null) {
            messageText.append("Минимальная зарплата: ").append(user.getSearchParams().getMinSalary()).append(" руб.\n");
        }
        if (user.getSearchParams().getMinExperience() != null) {
            messageText.append("Минимальный опыт: ").append(user.getSearchParams().getMinExperience()).append(" лет\n");
        }
        if (user.getSearchParams().getKeyword() != null && !user.getSearchParams().getKeyword().isEmpty()) {
            messageText.append("Ключевые слова: ").append(user.getSearchParams().getKeyword()).append("\n");
        }

        sendTextMessage(request.chatId(), messageText.toString());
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

//public class ReadyCommand implements BotCommand {
//    private final UserService userService;
//    private final SchedulerService schedulerService;
//    private final TelegramClient telegramClient;
//
//    public ReadyCommand(UserService userService, SchedulerService schedulerService, TelegramClient telegramClient) {
//        this.userService = userService;
//        this.schedulerService = schedulerService;
//        this.telegramClient = telegramClient;
//    }
//
//    @Override
//    public void execute(UserRequest request) {
//        Optional<BotUser> userOpt = userService.getUserById(request.userId());
//
//        if (userOpt.isPresent()) {
//            BotUser user = userOpt.get();
//
//            if (user.getNotificationTime() == null) {
//                sendTextMessage(request.chatId(), "Не задано время уведомления! Задайте его, нажав кнопку 'Настройки нотификации'");
//                return;
//            }
//
//            schedulerService.cancelTaskForUser(request.userId());
//            schedulerService.scheduleTaskForUser(user);
//
//            StringBuilder messageText = new StringBuilder();
//            messageText.append("Запланировано выполнение задачи нотификации на ")
//                    .append(user.getNotificationTime().toString())
//                    .append(".\nБудут искаться новые вакансии по следующим параметрам:\n\n");
//
//            if (user.getSearchParams().getRegionCode() != null) {
//                messageText.append("Регион: код ").append(user.getSearchParams().getRegionCode()).append("\n");
//            }
//            if (user.getSearchParams().getMinSalary() != null) {
//                messageText.append("Минимальная зарплата: ").append(user.getSearchParams().getMinSalary()).append(" руб.\n");
//            }
//            if (user.getSearchParams().getMinExperience() != null) {
//                messageText.append("Минимальный опыт: ").append(user.getSearchParams().getMinExperience()).append(" лет\n");
//            }
//            if (user.getSearchParams().getKeyword() != null && !user.getSearchParams().getKeyword().isEmpty()) {
//                messageText.append("Ключевые слова: ").append(user.getSearchParams().getKeyword()).append("\n");
//            }
//
//            sendTextMessage(request.chatId(), messageText.toString());
//        } else {
//            sendTextMessage(request.chatId(), "Сначала зарегистрируйтесь с помощью команды /start");
//        }
//    }
//
//    private void sendTextMessage(Long chatId, String text) {
//        SendMessage message = SendMessage.builder()
//                .chatId(chatId.toString())
//                .text(text)
//                .build();
//        try {
//            telegramClient.execute(message);
//        } catch (TelegramApiException e) {
//            e.printStackTrace();
//        }
//    }
//}