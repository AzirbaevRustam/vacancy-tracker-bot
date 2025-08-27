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

public class SalaryCommand implements BotCommand, ParameterizedCommand {
    private final UserService userService;
    private final TelegramClient telegramClient;

    public SalaryCommand(UserService userService, TelegramClient telegramClient) {
        this.userService = userService;
        this.telegramClient = telegramClient;
    }

    @Override
    public void execute(UserRequest request) {
        showSalaryOptions(request);
    }

    @Override
    public void execute(UserRequest request, String parameters) {
        try {
            if (parameters.equalsIgnoreCase("null")) {
                userService.updateUserSalary(request.userId(), null);
                sendTextMessage(request.chatId(), "Фильтр по зарплате отключен");
            } else {
                int salary = Integer.parseInt(parameters);
                userService.updateUserSalary(request.userId(), salary);
                sendTextMessage(request.chatId(), "Минимальная зарплата установлена: " + salary + " руб.");
            }
        } catch (NumberFormatException e) {
            sendTextMessage(request.chatId(), "Неверный формат зарплаты. Используйте: /salary <число>");
        } catch (Exception e) {
            sendTextMessage(request.chatId(), "Ошибка при установке зарплаты: " + e.getMessage());
        }
    }

    private void showSalaryOptions(UserRequest request) {
        List<InlineKeyboardRow> rows = new ArrayList<>();

        String[] salaries = {"Не учитывать", "25000 От 25 тыс. руб", "50000 От 50 тыс. руб",
                "100000 От 100 тыс. руб", "200000 От 200 тыс. руб"};
        String[] callbackData = {"SALARY_null", "SALARY_25000", "SALARY_50000", "SALARY_100000", "SALARY_200000"};

        for (int i = 0; i < salaries.length; i++) {
            InlineKeyboardButton button = InlineKeyboardButton.builder()
                    .text(salaries[i])
                    .callbackData(callbackData[i])
                    .build();
            rows.add(new InlineKeyboardRow(button));
        }

        InlineKeyboardMarkup keyboard = InlineKeyboardMarkup.builder()
                .keyboard(rows)
                .build();

        SendMessage message = SendMessage.builder()
                .chatId(request.chatId().toString())
                .text("Выбирайте желаемую минимальную зарплату из предложенных вариантов или введите команду, например /salary 100000")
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