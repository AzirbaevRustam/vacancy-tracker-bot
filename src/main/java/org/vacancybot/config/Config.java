package org.vacancybot.config;

public record Config(String botAPIToken) {
    public Config {
        if (botAPIToken == null || botAPIToken.isEmpty()) {
            throw new IllegalArgumentException("Token не задан!");
        }
    }
}