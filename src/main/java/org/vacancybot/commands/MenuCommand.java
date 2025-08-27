package org.vacancybot.commands;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.vacancybot.dto.UserRequest;

import java.util.ArrayList;
import java.util.List;

public class MenuCommand implements BotCommand {
    private final TelegramClient telegramClient;

    public MenuCommand(TelegramClient telegramClient) {
        this.telegramClient = telegramClient;
    }

    @Override
    public void execute(UserRequest request) {
        InlineKeyboardButton regionButton = InlineKeyboardButton.builder()
                .text("Регион")
                .callbackData("BUTTON_REGION")
                .build();

        InlineKeyboardButton experienceButton = InlineKeyboardButton.builder()
                .text("Минимальный опыт")
                .callbackData("BUTTON_EXPERIENCE")
                .build();

        InlineKeyboardButton salaryButton = InlineKeyboardButton.builder()
                .text("Минимальная зарплата")
                .callbackData("BUTTON_SALARY")
                .build();

        InlineKeyboardButton keywordButton = InlineKeyboardButton.builder()
                .text("Слово для поиска")
                .callbackData("BUTTON_KEYWORD")
                .build();

        InlineKeyboardButton notifyButton = InlineKeyboardButton.builder()
                .text("Настройки нотификации")
                .callbackData("BUTTON_NOTIFY")
                .build();

        InlineKeyboardButton readyButton = InlineKeyboardButton.builder()
                .text("Готово")
                .callbackData("BUTTON_READY")
                .build();

        InlineKeyboardRow row1 = new InlineKeyboardRow(regionButton, experienceButton);
        InlineKeyboardRow row2 = new InlineKeyboardRow(salaryButton, keywordButton);
        InlineKeyboardRow row3 = new InlineKeyboardRow(notifyButton, readyButton);

        List<InlineKeyboardRow> keyboardRows = new ArrayList<>();
        keyboardRows.add(row1);
        keyboardRows.add(row2);
        keyboardRows.add(row3);

        InlineKeyboardMarkup keyboard = InlineKeyboardMarkup.builder()
                .keyboard(keyboardRows)
                .build();

        SendMessage message = SendMessage.builder()
                .chatId(request.chatId().toString())
                .text("Задайте критерии поиска и время нотификации. \n" +
                      "Затем нажмите \"Готово\", либо введите команду /ready.")
                .replyMarkup(keyboard)
                .build();

        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}