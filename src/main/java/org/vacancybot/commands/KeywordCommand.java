package org.vacancybot.commands;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.vacancybot.dto.UserRequest;
import org.vacancybot.service.UserService;

import java.util.ArrayList;
import java.util.List;

public class KeywordCommand implements BotCommand, ParameterizedCommand {
    private final UserService userService;
    private final TelegramClient telegramClient;

    public KeywordCommand(UserService userService, TelegramClient telegramClient) {
        this.userService = userService;
        this.telegramClient = telegramClient;
    }

    @Override
    public void execute(UserRequest request) {
        showKeywordOptions(request);
    }

    @Override
    public void execute(UserRequest request, String parameters) {
        try {
            if (parameters.equalsIgnoreCase("null") || parameters.isEmpty()) {
                userService.updateUserKeyword(request.userId(), null);
                sendTextMessage(request.chatId(), "Поиск по ключевым словам отключен");
            } else {
                userService.updateUserKeyword(request.userId(), parameters);
                sendTextMessage(request.chatId(), "Ключевое слово установлено: " + parameters);
            }
        } catch (Exception e) {
            sendTextMessage(request.chatId(), "Ошибка при установке ключевого слова: " + e.getMessage());
        }
    }

    private void showKeywordOptions(UserRequest request) {
        List<InlineKeyboardRow> rows = new ArrayList<>();

        // Популярные ключевые слова
        String[] keywords = {"Java", "Инженер-программист", "Стажировка Java",
                "Программист-стажер", "Developer", "Software engineer"};

        for (String keyword : keywords) {
            InlineKeyboardButton button = InlineKeyboardButton.builder()
                    .text(keyword)
                    .callbackData("KEYWORD_" + keyword)
                    .build();
            rows.add(new InlineKeyboardRow(button));
        }

        InlineKeyboardMarkup keyboard = InlineKeyboardMarkup.builder()
                .keyboard(rows)
                .build();

        SendMessage message = SendMessage.builder()
                .chatId(request.chatId().toString())
                .text("Выбирайте ключевое слово из предложенных вариантов или введите команду, например /keyword программист kotlin")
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