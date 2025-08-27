package org.vacancybot.commands;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.vacancybot.dto.UserRequest;

public class HelpCommand implements BotCommand {
    private final TelegramClient telegramClient;

    public HelpCommand(TelegramClient telegramClient) {
        this.telegramClient = telegramClient;
    }

    @Override
    public void execute(UserRequest request) {
        String helpText = """
                📋 *Доступные команды:*
                
                /start - Начать работу с ботом
                /menu - Главное меню настроек
                /help - Показать эту справку
                /stop - Остановить бота и удалить данные
                
                ⚙️ *Настройки поиска:*
                /region - Выбрать регион поиска
                /experience <годы> - Установить минимальный опыт
                /salary <сумма> - Установить минимальную зарплату
                /keyword <слово> - Установить ключевое слово
                
                🔔 *Уведомления:*
                /notify <часы минуты> - Установить время уведомлений
                /timezone <UTC+3> - Установить часовой пояс
                /ready - Завершить настройку и начать поиск
                
                💡 *Примеры:*
                /salary 50000
                /experience 2
                /keyword Java developer
                /notify 9 0
                /timezone UTC+3
                """;

        SendMessage message = SendMessage.builder()
                .chatId(request.chatId().toString())
                .text(helpText)
                .parseMode("Markdown")
                .build();

        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}