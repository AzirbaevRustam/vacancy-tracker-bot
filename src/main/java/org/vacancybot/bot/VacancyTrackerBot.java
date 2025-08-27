package org.vacancybot.bot;

import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.vacancybot.dto.UserRequest;

public class VacancyTrackerBot implements LongPollingSingleThreadUpdateConsumer {
    private final String botToken;
    private final TelegramClient telegramClient;
    private final CommandDispatcher commandDispatcher;

    public VacancyTrackerBot(String botToken, TelegramClient telegramClient, CommandDispatcher commandDispatcher) {
        this.botToken = botToken;
        this.telegramClient = telegramClient;
        this.commandDispatcher = commandDispatcher;
    }

    public String getBotToken() {
        return botToken;
    }

    public String getBotUsername() {
        return "@Job_Java_Search_bot";
    }

    @Override
    public void consume(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            Long chatId = update.getMessage().getChatId();
            Long userId = update.getMessage().getFrom().getId();
            String messageText = update.getMessage().getText();
            UserRequest userRequest = new UserRequest(userId, chatId, messageText);
            commandDispatcher.dispatch(userRequest);

        } else if (update.hasCallbackQuery()) {
            CallbackQuery callbackQuery = update.getCallbackQuery();
            Long userId = callbackQuery.getFrom().getId();
            Long chatId = callbackQuery.getMessage().getChatId();
            String callbackData = callbackQuery.getData();

            UserRequest userRequest = new UserRequest(userId, chatId, callbackData);
            commandDispatcher.dispatch(userRequest);
        }
    }
}