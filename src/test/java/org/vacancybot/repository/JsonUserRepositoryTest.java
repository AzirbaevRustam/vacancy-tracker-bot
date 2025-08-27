package org.vacancybot.repository;

import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.vacancybot.model.BotUser;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class JsonUserRepositoryTest {
    private JsonUserRepository repository;
    private final Path testDataDir = Path.of("test_data");

    @BeforeEach
    void setUp() throws Exception {
        if (Files.exists(testDataDir)) {
            FileUtils.deleteDirectory(testDataDir.toFile());
        }
        repository = new JsonUserRepository(testDataDir.toString());
    }

    @Test
    @DisplayName("Test save and find by id")
    void testSaveAndFindById() {
        BotUser user = new BotUser(123L, 123L);
        user.setNotificationTime(LocalTime.of(10, 30));
        user.getSearchParams().setKeyword("Java");

        repository.save(user);
        Optional<BotUser> foundUser = repository.findById(123L);

        assertTrue(foundUser.isPresent(), "Пользователь должен быть найден");
        assertEquals(user.getUserId(), foundUser.get().getUserId());
        assertEquals("Java", foundUser.get().getSearchParams().getKeyword());
        assertEquals(LocalTime.of(10, 30), foundUser.get().getNotificationTime());
    }

    @Test
    @DisplayName("Test find by id not exists")
    void testFindById_NotExists() {
        Optional<BotUser> foundUser = repository.findById(999L);
        assertFalse(foundUser.isPresent(), "Пользователь не должен быть найден");
    }

    @Test
    @DisplayName("Test delete by id")
    void testDeleteById() {
        BotUser user = new BotUser(123L, 123L);
        repository.save(user);
        assertTrue(repository.existsById(123L));

        repository.deleteById(123L);
        assertFalse(repository.existsById(123L));
    }
}
