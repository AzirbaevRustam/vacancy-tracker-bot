package org.vacancybot.bot;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.vacancybot.commands.BotCommand;
import org.vacancybot.dto.UserRequest;
import org.vacancybot.service.UserService;

import java.util.ArrayList;
import java.util.List;

public class ExperienceCommand implements BotCommand {
    private final UserService userService;
    private final TelegramClient telegramClient;

    public ExperienceCommand(UserService userService, TelegramClient telegramClient) {
        this.userService = userService;
        this.telegramClient = telegramClient;
    }

    @Override
    public void execute(UserRequest request) {
        showExperienceOptions(request);
    }

    private void showExperienceOptions(UserRequest request) {
        List<InlineKeyboardRow> rows = new ArrayList<>();

        String[] experiences = {"Не учитывать", "0 Без опыта", "1 От года", "3 От трех лет", "5 От пяти лет"};
        String[] callbackData = {"EXP_null", "EXP_0", "EXP_1", "EXP_3", "EXP_5"};

        for (int i = 0; i < experiences.length; i++) {
            InlineKeyboardButton button = InlineKeyboardButton.builder()
                    .text(experiences[i])
                    .callbackData(callbackData[i])
                    .build();
            rows.add(new InlineKeyboardRow(button));
        }

        InlineKeyboardMarkup keyboard = InlineKeyboardMarkup.builder()
                .keyboard(rows)
                .build();

        SendMessage message = SendMessage.builder()
                .chatId(request.chatId().toString())
                .text("Выбирайте минимальный опыт:")
                .replyMarkup(keyboard)
                .build();

        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}