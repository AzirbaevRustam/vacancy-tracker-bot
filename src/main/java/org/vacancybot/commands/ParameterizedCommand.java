package org.vacancybot.commands;

import org.vacancybot.dto.UserRequest;

public interface ParameterizedCommand {
    void execute(UserRequest request, String parameters);
}