package org.vacancybot.scheduler;

import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.vacancybot.api.VacancyApiService;
import org.vacancybot.model.BotUser;
import org.vacancybot.model.Vacancy;
import org.vacancybot.service.UserService;

import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

@Data

public class SchedulerService {
    private static final Logger log = LoggerFactory.getLogger(SchedulerService.class);

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private Map<Long, ScheduledFuture<?>> userTasks = new ConcurrentHashMap<>();
    private final VacancyApiService vacancyApiService;
    private final UserService userService;
    private final TelegramClient telegramClient;

    public SchedulerService(VacancyApiService vacancyApiService, UserService userService, TelegramClient telegramClient) {
        this.vacancyApiService = vacancyApiService;
        this.userService = userService;
        this.telegramClient = telegramClient;
    }

    public void scheduleTaskForUser(BotUser user) {
        if (user.getNotificationTime() == null) {
            log.debug("NotificationTime is null - пропускаем");
            return;
        }

        ZoneId zoneId = ZoneId.of(validateTimeZone(user.getTimeZone()));
        ZonedDateTime now = ZonedDateTime.now(zoneId);
        ZonedDateTime notificationTime = now.with(user.getNotificationTime());

        if (now.isAfter(notificationTime)) {
            notificationTime = notificationTime.plusDays(1);
        }

        long initialDelay = Duration.between(now, notificationTime).toMillis();

        Runnable task = () -> {
            try {
                log.info("Поиск вакансий для пользователя {}", user.getUserId());
                List<Vacancy> vacancies = vacancyApiService.fetchVacancies(user.getSearchParams());

                if (vacancies.isEmpty()) {
                    sendMessage(user.getChatId(), "На сегодня новых вакансий по вашим критериям не найдено.");
                } else {
                    sendVacancies(user.getChatId(), vacancies);
                }
            } catch (Exception e) {
                log.error("Ошибка в задаче планировщика: {}", e.getMessage(), e);
                sendMessage(user.getChatId(), "Произошла ошибка при поиске вакансий. Попробуйте позже.");
            }
        };

        ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(
                task, initialDelay, Duration.ofDays(1).toMillis(), TimeUnit.MILLISECONDS);

        userTasks.put(user.getUserId(), future);
        log.info("Задача запланирована для пользователя {}", user.getUserId());
    }

    private void sendVacancies(Long chatId, List<Vacancy> vacancies) {
        StringBuilder message = new StringBuilder();
        message.append("Найдено вакансий: ").append(vacancies.size()).append("\n\n");

        for (int i = 0; i < Math.min(vacancies.size(), 10); i++) {
            Vacancy vacancy = vacancies.get(i);
            message.append("Компания: \"").append(vacancy.getCompanyName()).append("\"\n")
                    .append("Зарплата: ").append(vacancy.getSalary()).append("\n")
                    .append("Опыт: ").append(vacancy.getExperience()).append(" лет\n")
                    .append("Подробное описание вакансии: ").append(vacancy.getUrl()).append("\n\n");
        }

        if (vacancies.size() > 10) {
            message.append("И еще ").append(vacancies.size() - 10).append(" вакансий...");
        }

        sendMessage(chatId, message.toString());
    }

    private void sendMessage(Long chatId, String text) {
        SendMessage message = SendMessage.builder()
                .chatId(chatId.toString())
                .text(text)
                .build();
        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            log.error("Ошибка отправки сообщения: {}", e.getMessage());
        }
    }

    public void cancelTaskForUser(Long userId) {
        ScheduledFuture<?> task = userTasks.get(userId);
        if (task != null) {
            task.cancel(false);
            userTasks.remove(userId);
            log.info("Задача отменена для пользователя {}", userId);
        }
    }

    private String validateTimeZone(String timeZone) {
        return (timeZone == null || timeZone.isEmpty()) ? "UTC" : timeZone;
    }
}
