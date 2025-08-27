package org.vacancybot.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vacancybot.exception.UserNotFoundException;
import org.vacancybot.model.BotUser;
import org.vacancybot.repository.UserRepository;

import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private BotUser testUser;

    @BeforeEach
    void setUp() {
        testUser = new BotUser(1L, 100L);
    }

    @Test
    void getOrCreateUser_WhenUserExists_ShouldReturnExistingUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        BotUser result = userService.getOrCreateUser(1L, 100L);

        assertNotNull(result);
        assertEquals(1L, result.getUserId());
        verify(userRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    void getOrCreateUser_WhenUserNotExists_ShouldCreateNewUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        BotUser result = userService.getOrCreateUser(1L, 100L);

        assertNotNull(result);
        assertEquals(1L, result.getUserId());
        assertEquals(100L, result.getChatId());
        verify(userRepository, times(1)).save(any(BotUser.class));
    }

    @Test
    void updateUserRegion_WhenUserExists_ShouldUpdateRegion() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        userService.updateUserRegion(1L, "52");

        assertEquals("52", testUser.getSearchParams().getRegionCode());
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    void updateUserRegion_WhenUserNotExists_ShouldThrowException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            userService.updateUserRegion(1L, "52");
        });

        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUserNotificationTime_WithValidTime_ShouldUpdateTime() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        LocalTime time = LocalTime.of(10, 30);

        userService.updateUserNotificationTime(1L, time);

        assertEquals(time, testUser.getNotificationTime());
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    void updateUserNotificationTime_WithNullTime_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            userService.updateUserNotificationTime(1L, null);
        });

        verify(userRepository, never()).save(any());
    }

    @Test
    void deleteUser_ShouldCallRepository() {
        userService.deleteUser(1L);
        verify(userRepository, times(1)).deleteById(1L);
    }
}