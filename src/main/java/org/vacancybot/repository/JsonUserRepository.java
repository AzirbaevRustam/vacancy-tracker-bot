package org.vacancybot.repository;

import org.vacancybot.model.BotUser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JsonUserRepository extends AbstractJsonRepository<BotUser> implements UserRepository {

    public JsonUserRepository() {
        super("data/users");
    }

    public JsonUserRepository(String testDataDirectoryPath) {
        super(testDataDirectoryPath);
    }

    @Override
    protected Path getFilePath(Long userId) {
        return Paths.get(dataDirectory, "user_" + userId + ".json");
    }

    @Override
    public Optional<BotUser> findById(Long userId) {
        Path filePath = getFilePath(userId);
        if (!fileExists(filePath)) {
            return Optional.empty();
        }
        try {
            BotUser user = readValue(filePath, BotUser.class);
            return Optional.of(user);
        } catch (IOException e) {
            System.err.println("Ошибка чтения файла пользователя " + userId + ": " + e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public boolean existsById(Long userId) {
        return fileExists(getFilePath(userId));
    }

    @Override
    public void save(BotUser user) {
        if (user == null || user.getUserId() == null) {
            throw new IllegalArgumentException("User or user ID cannot be null");
        }
        Path filePath = getFilePath(user.getUserId());
        try {
            writeValue(filePath, user);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось сохранить пользователя " + user.getUserId(), e);
        }
    }


    @Override
    public void deleteById(Long userId) {
        Path filePath = getFilePath(userId);
        try {
            boolean fileWasDeleted = deleteFile(filePath);
            if (!fileWasDeleted) {
                System.out.println("Файл для удаления не найден: " + filePath);
            }
        } catch (IOException e) {
            throw new RuntimeException("Не удалось удалить файл пользователя: " + filePath, e);
        }
    }

    @Override
    public List<BotUser> findAll() {
        List<BotUser> users = new ArrayList<>();
        try {
            Files.list(Paths.get(dataDirectory))
                    .filter(path -> path.toString().endsWith(".json"))
                    .forEach(path -> {
                        try {
                            BotUser user = readValue(path, BotUser.class);
                            users.add(user);
                        } catch (IOException e) {
                            System.err.println("Ошибка чтения файла: " + path + ": " + e.getMessage());
                        }
                    });
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при чтении списка пользователей", e);
        }
        return users;
    }
}