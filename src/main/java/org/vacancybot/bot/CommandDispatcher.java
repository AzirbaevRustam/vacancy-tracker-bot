package org.vacancybot.bot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.vacancybot.commands.*;
import org.vacancybot.dto.UserRequest;
import org.vacancybot.exception.InvalidSearchParametersException;
import org.vacancybot.exception.InvalidTimeZoneException;
import org.vacancybot.exception.NotificationTimeNotSetException;
import org.vacancybot.exception.UserNotFoundException;
import org.vacancybot.scheduler.SchedulerService;
import org.vacancybot.service.UserService;

import java.util.HashMap;
import java.util.Map;

public class CommandDispatcher {
    private static final Logger log = LoggerFactory.getLogger(CommandDispatcher.class);
    private final TelegramClient telegramClient;
    private final Map<String, BotCommand> commands = new HashMap<>();
    private final UserService userService;
    private final SchedulerService schedulerService;

    public CommandDispatcher(UserService userService, SchedulerService schedulerService, TelegramClient telegramClient) {
        this.userService = userService;
        this.schedulerService = schedulerService;
        this.telegramClient = telegramClient;

        commands.put("/start", new StartCommand(userService, schedulerService, telegramClient));
        commands.put("/stop", new StopCommand(userService, schedulerService, telegramClient));
        commands.put("/menu", new MenuCommand(telegramClient));
        commands.put("/help", new HelpCommand(telegramClient));
        commands.put("/region", new RegionCommand(userService, telegramClient));
        commands.put("/experience", new ExperienceCommand(userService, telegramClient));
        commands.put("/salary", new SalaryCommand(userService, telegramClient));
        commands.put("/keyword", new KeywordCommand(userService, telegramClient));
        commands.put("/notify", new NotifyCommand(userService, telegramClient));
        commands.put("/timezone", new TimeZoneCommand(userService, telegramClient));
        commands.put("/ready", new ReadyCommand(userService, schedulerService, telegramClient));
    }

    public void dispatch(UserRequest request) {
        log.info("Received: {} from user: {}", request.messageText(), request.userId());

        try {
            if (request.messageText().startsWith("/")) {
                handleTextCommand(request);
            } else {
                handleCallbackData(request);
            }
        } catch (NotificationTimeNotSetException e) {
            sendTextMessage(request.chatId(), "Не задано время уведомления! Задайте его, нажав кнопку 'Настройки нотификации'");
        } catch (UserNotFoundException e) {
            sendTextMessage(request.chatId(), "Пользователь не найден. Пожалуйста, начните с команды /start");
        } catch (InvalidTimeZoneException | InvalidSearchParametersException e) {
            sendTextMessage(request.chatId(), e.getMessage());
        } catch (IllegalArgumentException e) {
            sendTextMessage(request.chatId(), "Ошибка в формате данных: " + e.getMessage());
        } catch (Exception e) {
            log.error("Необработанная ошибка при обработке запроса: {}", e.getMessage(), e);
            sendTextMessage(request.chatId(), "Произошла непредвиденная ошибка. Попробуйте позже.");
        }
    }

    private void handleTextCommand(UserRequest request) {
        String[] parts = request.messageText().split(" ", 2);
        String command = parts[0];
        String parameters = parts.length > 1 ? parts[1] : "";

        BotCommand botCommand = commands.get(command);
        if (botCommand != null) {
            if (botCommand instanceof ParameterizedCommand && !parameters.isEmpty()) {
                ((ParameterizedCommand) botCommand).execute(request, parameters);
            } else {
                botCommand.execute(request);
            }
        } else {
            sendTextMessage(request.chatId(), "Неизвестная команда. Используйте /help для списка команд.");
        }
    }

    private void handleCallbackData(UserRequest request) {
        String callbackData = request.messageText();

        try {
            if (callbackData.startsWith("REGION_")) {
                handleRegionSelection(request, callbackData);
            } else if (callbackData.startsWith("EXP_")) {
                handleExperienceSelection(request, callbackData);
            } else if (callbackData.startsWith("SALARY_")) {
                handleSalarySelection(request, callbackData);
            } else if (callbackData.startsWith("KEYWORD_")) {
                handleKeywordSelection(request, callbackData);
            } else if (callbackData.startsWith("TIME_")) {
                handleTimeSelection(request, callbackData);
            } else if (callbackData.startsWith("REGION_PAGE_")) {
                handleRegionPageNavigation(request, callbackData);
            } else {
                switch (callbackData) {
                    case "BUTTON_REGION":
                        new RegionCommand(userService, telegramClient).execute(request);
                        break;
                    case "BUTTON_EXPERIENCE":
                        new ExperienceCommand(userService, telegramClient).execute(request);
                        break;
                    case "BUTTON_SALARY":
                        new SalaryCommand(userService, telegramClient).execute(request);
                        break;
                    case "BUTTON_KEYWORD":
                        new KeywordCommand(userService, telegramClient).execute(request);
                        break;
                    case "BUTTON_NOTIFY":
                        new NotifyCommand(userService, telegramClient).execute(request);
                        break;
                    case "BUTTON_READY":
                        new ReadyCommand(userService, schedulerService, telegramClient).execute(request);
                        break;
                    default:
                        log.warn("Unknown callback data: {}", callbackData);
                        sendTextMessage(request.chatId(), "Неизвестное действие: " + callbackData);
                }
            }
        } catch (Exception e) {
            log.error("Error handling callback data: {}", e.getMessage(), e);
            sendTextMessage(request.chatId(), "Произошла ошибка при обработке запроса");
        }
    }

    private void handleRegionSelection(UserRequest request, String callbackData) {
        if (callbackData.equals("REGION_PAGE_")) {
            return;
        }

        String regionCode = callbackData.replace("REGION_", "");
        userService.updateUserRegion(request.userId(), regionCode);
        sendTextMessage(request.chatId(), "Регион успешно выбран! Код региона: " + regionCode);
    }

    private void handleExperienceSelection(UserRequest request, String callbackData) {
        String expStr = callbackData.replace("EXP_", "");
        Integer experience = expStr.equals("null") ? null : Integer.parseInt(expStr);
        userService.updateUserExperience(request.userId(), experience);

        String message = experience == null ?
                "Фильтр по опыту отключен" :
                "Минимальный опыт установлен: " + experience + " лет";
        sendTextMessage(request.chatId(), message);
    }

    private void handleSalarySelection(UserRequest request, String callbackData) {
        String salaryStr = callbackData.replace("SALARY_", "");
        Integer salary = salaryStr.equals("null") ? null : Integer.parseInt(salaryStr);
        userService.updateUserSalary(request.userId(), salary);

        String message = salary == null ?
                "Фильтр по зарплате отключен" :
                "Минимальная зарплата установлена: " + salary + " руб.";
        sendTextMessage(request.chatId(), message);
    }

    private void handleKeywordSelection(UserRequest request, String callbackData) {
        String keyword = callbackData.replace("KEYWORD_", "");
        userService.updateUserKeyword(request.userId(), keyword);
        sendTextMessage(request.chatId(), "Ключевое слово установлено: " + keyword);
    }

    private void handleTimeSelection(UserRequest request, String callbackData) {
        String timeStr = callbackData.replace("TIME_", "");
        String[] parts = timeStr.split(":");
        int hours = Integer.parseInt(parts[0]);
        int minutes = Integer.parseInt(parts[1]);

        userService.updateUserNotificationTime(request.userId(),
                java.time.LocalTime.of(hours, minutes));

        sendTextMessage(request.chatId(), "Время уведомления установлено: " + timeStr);
    }

    private void handleRegionPageNavigation(UserRequest request, String callbackData) {
        String pageStr = callbackData.replace("REGION_PAGE_", "");
        int page = Integer.parseInt(pageStr);
        new RegionCommand(userService, telegramClient).showRegionsPage(request, page);
    }

    private void sendTextMessage(Long chatId, String text) {
        SendMessage message = SendMessage.builder()
                .chatId(chatId.toString())
                .text(text)
                .build();
        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            log.error("Failed to send message to chat {}: {}", chatId, e.getMessage());
        }
    }
}

