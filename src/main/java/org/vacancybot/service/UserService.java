package org.vacancybot.service;

import org.vacancybot.model.BotUser;
import org.vacancybot.model.SearchParams;

import java.time.LocalTime;
import java.util.Optional;

public interface UserService {
    BotUser getOrCreateUser(Long userId, Long chatId);

    Optional<BotUser> getUserById(Long userId);

    void updateUserSearchParams(Long userId, SearchParams params);

    void updateUserRegion(Long userId, String regionCode);

    void updateUserExperience(Long userId, Integer experience);

    void updateUserSalary(Long userId, Integer salary);

    void updateUserKeyword(Long userId, String keyword);

    void updateUserNotificationTime(Long userId, LocalTime time);

    void updateUserTimeZone(Long userId, String timeZone);

    void deleteUser(Long userId);
}

