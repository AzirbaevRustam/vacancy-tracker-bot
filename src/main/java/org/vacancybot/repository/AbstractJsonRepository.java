package org.vacancybot.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public abstract class AbstractJsonRepository<T> {
    protected final ObjectMapper objectMapper;
    protected final String dataDirectory;

    protected AbstractJsonRepository(String dataDirectoryPath) {
        this.objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);


        this.dataDirectory = dataDirectoryPath;
        try {
            Files.createDirectories(Paths.get(this.dataDirectory));
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать директорию для данных: " + this.dataDirectory, e);
        }
    }

    protected abstract Path getFilePath(Long userId);

    protected void writeValue(Path filePath, T entity) throws IOException {
        objectMapper.writeValue(filePath.toFile(), entity);
    }

    protected T readValue(Path filePath, Class<T> valueType) throws IOException {
        return objectMapper.readValue(filePath.toFile(), valueType);
    }

    protected boolean deleteFile(Path filePath) throws IOException {
        return Files.deleteIfExists(filePath);
    }

    protected boolean fileExists(Path filePath) {
        return filePath.toFile().exists();
    }
}
