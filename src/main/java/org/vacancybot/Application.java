package org.vacancybot;

import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.vacancybot.api.VacancyApiService;
import org.vacancybot.bot.CommandDispatcher;
import org.vacancybot.bot.VacancyTrackerBot;
import org.vacancybot.config.ConfigReaderEnvironment;
import org.vacancybot.repository.JsonUserRepository;
import org.vacancybot.repository.UserRepository;
import org.vacancybot.scheduler.SchedulerService;
import org.vacancybot.service.UserService;
import org.vacancybot.service.UserServiceImpl;

public class Application {
    public static void main(String[] args) {
        var config = new ConfigReaderEnvironment().read();
        var botToken = config.botAPIToken();

        UserRepository userRepository = new JsonUserRepository();
        UserService userService = new UserServiceImpl(userRepository);
        VacancyApiService vacancyApiService = new VacancyApiService();

        TelegramClient telegramClient = new OkHttpTelegramClient(botToken);

        SchedulerService schedulerService = new SchedulerService(
                vacancyApiService, userService, telegramClient
        );

        CommandDispatcher dispatcher = new CommandDispatcher(userService, schedulerService, telegramClient);
        VacancyTrackerBot bot = new VacancyTrackerBot(botToken, telegramClient, dispatcher);

        try (var botsApplication = new TelegramBotsLongPollingApplication()) {
            botsApplication.registerBot(botToken, bot);
            System.out.println("Бот запущен!");


            userRepository.findAll().forEach(user -> {
                if (user.getNotificationTime() != null) {
                    schedulerService.scheduleTaskForUser(user);
                }
            });

            Thread.currentThread().join();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
