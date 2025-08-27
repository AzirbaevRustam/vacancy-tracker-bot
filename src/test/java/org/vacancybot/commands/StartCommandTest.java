package org.vacancybot.commands;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.vacancybot.dto.UserRequest;
import org.vacancybot.model.BotUser;
import org.vacancybot.scheduler.SchedulerService;
import org.vacancybot.service.UserService;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StartCommandTest {

    @Mock
    private UserService userService;

    @Mock
    private SchedulerService schedulerService;

    @Mock
    private TelegramClient telegramClient;

    @InjectMocks
    private StartCommand startCommand;

    @Test
    void execute_WhenNewUser_ShouldCreateUserAndScheduleTask() {
        UserRequest request = new UserRequest(1L, 100L, "/start");
        when(userService.getUserById(1L)).thenReturn(Optional.empty());
        when(userService.getOrCreateUser(1L, 100L)).thenReturn(new BotUser(1L, 100L));

        startCommand.execute(request);

        verify(userService, times(1)).getOrCreateUser(1L, 100L);
        verify(schedulerService, times(1)).scheduleTaskForUser(any(BotUser.class));
    }

    @Test
    void execute_WhenExistingUser_ShouldWelcomeBack() {
        UserRequest request = new UserRequest(1L, 100L, "/start");
        BotUser existingUser = new BotUser(1L, 100L);
        existingUser.setTimeZone("UTC+3");

        when(userService.getUserById(1L)).thenReturn(Optional.of(existingUser));

        startCommand.execute(request);

        verify(userService, never()).getOrCreateUser(anyLong(), anyLong());
        verify(schedulerService, never()).scheduleTaskForUser(any());
    }
}