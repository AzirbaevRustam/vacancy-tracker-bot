package org.vacancybot.commands;

import org.vacancybot.dto.UserRequest;

public interface BotCommand {
    void execute(UserRequest request);
}
