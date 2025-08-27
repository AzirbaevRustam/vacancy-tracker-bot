package org.vacancybot.repository;

import org.vacancybot.model.BotUser;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    Optional<BotUser> findById(Long userId);

    boolean existsById(Long userId);

    void save(BotUser user);

    void deleteById(Long userId);

    List<BotUser> findAll();
}