package org.vacancybot.commands;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.vacancybot.dto.UserRequest;
import org.vacancybot.service.UserService;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class NotifyCommand implements BotCommand, ParameterizedCommand {
    private final UserService userService;
    private final TelegramClient telegramClient;

    public NotifyCommand(UserService userService, TelegramClient telegramClient) {
        this.userService = userService;
        this.telegramClient = telegramClient;
    }

    @Override
    public void execute(UserRequest request) {
        showTimeOptions(request);
    }

    @Override
    public void execute(UserRequest request, String parameters) {
        try {
            String[] timeParts = parameters.split(" ");
            if (timeParts.length == 2) {
                int hours = Integer.parseInt(timeParts[0]);
                int minutes = Integer.parseInt(timeParts[1]);

                if (hours < 0 || hours > 23 || minutes < 0 || minutes > 59) {
                    sendTextMessage(request.chatId(), "Неверное время. Часы: 0-23, минуты: 0-59");
                    return;
                }

                LocalTime time = LocalTime.of(hours, minutes);
                userService.updateUserNotificationTime(request.userId(), time);
                sendTextMessage(request.chatId(), "Время уведомления установлено: " + time.toString());
            } else {
                sendTextMessage(request.chatId(), "Неверный формат. Используйте: /notify 15 30");
            }
        } catch (NumberFormatException e) {
            sendTextMessage(request.chatId(), "Неверный формат времени. Используйте числа: /notify 15 30");
        } catch (Exception e) {
            sendTextMessage(request.chatId(), "Ошибка при установке времени: " + e.getMessage());
        }
    }

    private void showTimeOptions(UserRequest request) {
        List<InlineKeyboardRow> rows = new ArrayList<>();

        String[] times = {"07:00", "08:00", "09:00", "10:00", "12:00", "15:00", "18:00"};

        for (int i = 0; i < times.length; i += 2) {
            InlineKeyboardRow row = new InlineKeyboardRow();

            row.add(InlineKeyboardButton.builder()
                    .text(times[i])
                    .callbackData("TIME_" + times[i])
                    .build());

            if (i + 1 < times.length) {
                row.add(InlineKeyboardButton.builder()
                        .text(times[i + 1])
                        .callbackData("TIME_" + times[i + 1])
                        .build());
            }

            rows.add(row);
        }

        InlineKeyboardMarkup keyboard = InlineKeyboardMarkup.builder()
                .keyboard(rows)
                .build();

        SendMessage message = SendMessage.builder()
                .chatId(request.chatId().toString())
                .text("Выбирайте время нотификации, либо введите команду, например /notify 15 30 (разделитель часов и минут - пробел)")
                .replyMarkup(keyboard)
                .build();

        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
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