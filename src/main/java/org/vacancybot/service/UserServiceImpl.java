package org.vacancybot.service;

import org.vacancybot.exception.InvalidSearchParametersException;
import org.vacancybot.exception.UserNotFoundException;
import org.vacancybot.model.BotUser;
import org.vacancybot.model.SearchParams;
import org.vacancybot.repository.UserRepository;

import java.time.LocalTime;
import java.util.Optional;

public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public BotUser getOrCreateUser(Long userId, Long chatId) {
        Optional<BotUser> optionalUser = userRepository.findById(userId);
        if (optionalUser.isPresent()) {
            BotUser user = optionalUser.get();
            user.setChatId(chatId);
            userRepository.save(user);
            return user;
        } else {
            BotUser newUser = new BotUser(userId, chatId);
            userRepository.save(newUser);
            return newUser;
        }
    }

    @Override
    public Optional<BotUser> getUserById(Long userId) {
        return userRepository.findById(userId);
    }

    @Override
    public void updateUserSearchParams(Long userId, SearchParams params) {
        validateUserId(userId);
        validateParams(params);

        BotUser user = getUserById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        user.setSearchParams(params);
        userRepository.save(user);
    }

    @Override
    public void updateUserRegion(Long userId, String regionCode) {
        validateUserId(userId);

        BotUser user = getUserById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if (user.getSearchParams() == null) {
            user.setSearchParams(new SearchParams());
        }
        user.getSearchParams().setRegionCode(regionCode);
        userRepository.save(user);
    }

    @Override
    public void updateUserExperience(Long userId, Integer experience) {
        validateUserId(userId);

        BotUser user = getUserById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if (user.getSearchParams() == null) {
            user.setSearchParams(new SearchParams());
        }
        user.getSearchParams().setMinExperience(experience);
        userRepository.save(user);
    }

    @Override
    public void updateUserSalary(Long userId, Integer salary) {
        validateUserId(userId);

        BotUser user = getUserById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if (user.getSearchParams() == null) {
            user.setSearchParams(new SearchParams());
        }
        user.getSearchParams().setMinSalary(salary);
        userRepository.save(user);
    }

    @Override
    public void updateUserKeyword(Long userId, String keyword) {
        validateUserId(userId);

        BotUser user = getUserById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if (user.getSearchParams() == null) {
            user.setSearchParams(new SearchParams());
        }
        user.getSearchParams().setKeyword(keyword);
        userRepository.save(user);
    }

    @Override
    public void updateUserNotificationTime(Long userId, LocalTime time) {
        validateUserId(userId);
        validateTime(time);

        BotUser user = getUserById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        user.setNotificationTime(time);
        userRepository.save(user);
    }

    @Override
    public void updateUserTimeZone(Long userId, String timeZone) {
        validateUserId(userId);

        BotUser user = getUserById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        user.setTimeZone(timeZone);
        userRepository.save(user);
    }

    @Override
    public void deleteUser(Long userId) {
        validateUserId(userId);
        userRepository.deleteById(userId);
    }

    private void validateUserId(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("ID пользователя не может быть пустым");
        }
    }

    private void validateParams(SearchParams params) {
        if (params == null) {
            throw new InvalidSearchParametersException("Параметры поиска не могут быть пустыми");
        }
    }

    private void validateTime(LocalTime time) {
        if (time == null) {
            throw new IllegalArgumentException("Время уведомления не может быть пустым");
        }
    }
}

//public class UserServiceImpl implements UserService {
//    private final UserRepository userRepository;
//
//    public UserServiceImpl(UserRepository userRepository) {
//        this.userRepository = userRepository;
//    }
//
//    @Override
//    public BotUser getOrCreateUser(Long userId, Long chatId) {
//        Optional<BotUser> optionalUser = userRepository.findById(userId);
//        if (optionalUser.isPresent()) {
//            BotUser user = optionalUser.get();
//            user.setChatId(chatId);
//            userRepository.save(user);
//            return user;
//        } else {
//            BotUser newUser = new BotUser(userId, chatId);
//            userRepository.save(newUser);
//            return newUser;
//        }
//    }
//
//    @Override
//    public Optional<BotUser> getUserById(Long userId) {
//        return userRepository.findById(userId);
//    }
//
//    @Override
//    public void updateUserSearchParams(Long userId, SearchParams params) {
//        validateUserId(userId);
//        validateParams(params);
//
//        Optional<BotUser> optionalUser = userRepository.findById(userId);
//        if (optionalUser.isPresent()) {
//            BotUser user = optionalUser.get();
//            user.setSearchParams(params);
//            userRepository.save(user);
//        } else {
//            throw new NoSuchElementException("Пользователь не существует");
//        }
//    }
//
//    @Override
//    public void updateUserRegion(Long userId, String regionCode) {
//        validateUserId(userId);
//
//        Optional<BotUser> optionalUser = userRepository.findById(userId);
//        if (optionalUser.isPresent()) {
//            BotUser user = optionalUser.get();
//            if (user.getSearchParams() == null) {
//                user.setSearchParams(new SearchParams());
//            }
//            user.getSearchParams().setRegionCode(regionCode);
//            userRepository.save(user);
//        } else {
//            throw new NoSuchElementException("Пользователь не существует");
//        }
//    }
//
//    @Override
//    public void updateUserExperience(Long userId, Integer experience) {
//        validateUserId(userId);
//
//        Optional<BotUser> optionalUser = userRepository.findById(userId);
//        if (optionalUser.isPresent()) {
//            BotUser user = optionalUser.get();
//            if (user.getSearchParams() == null) {
//                user.setSearchParams(new SearchParams());
//            }
//            user.getSearchParams().setMinExperience(experience);
//            userRepository.save(user);
//        } else {
//            throw new NoSuchElementException("Пользователь не существует");
//        }
//    }
//
//    @Override
//    public void updateUserSalary(Long userId, Integer salary) {
//        validateUserId(userId);
//
//        Optional<BotUser> optionalUser = userRepository.findById(userId);
//        if (optionalUser.isPresent()) {
//            BotUser user = optionalUser.get();
//            if (user.getSearchParams() == null) {
//                user.setSearchParams(new SearchParams());
//            }
//            user.getSearchParams().setMinSalary(salary);
//            userRepository.save(user);
//        } else {
//            throw new NoSuchElementException("Пользователь не существует");
//        }
//    }
//
//    @Override
//    public void updateUserKeyword(Long userId, String keyword) {
//        validateUserId(userId);
//
//        Optional<BotUser> optionalUser = userRepository.findById(userId);
//        if (optionalUser.isPresent()) {
//            BotUser user = optionalUser.get();
//            if (user.getSearchParams() == null) {
//                user.setSearchParams(new SearchParams());
//            }
//            user.getSearchParams().setKeyword(keyword);
//            userRepository.save(user);
//        } else {
//            throw new NoSuchElementException("Пользователь не существует");
//        }
//    }
//
//    @Override
//    public void updateUserNotificationTime(Long userId, LocalTime time) {
//        validateUserId(userId);
//        validateTime(time);
//
//        Optional<BotUser> optionalUser = userRepository.findById(userId);
//        if (optionalUser.isPresent()) {
//            BotUser user = optionalUser.get();
//            user.setNotificationTime(time);
//            userRepository.save(user);
//        } else {
//            throw new NoSuchElementException("Пользователь не существует");
//        }
//    }
//
//    @Override
//    public void updateUserTimeZone(Long userId, String timeZone) {
//        validateUserId(userId);
//
//        Optional<BotUser> optionalUser = userRepository.findById(userId);
//        if (optionalUser.isPresent()) {
//            BotUser user = optionalUser.get();
//            user.setTimeZone(timeZone);
//            userRepository.save(user);
//        } else {
//            throw new NoSuchElementException("Пользователь не существует");
//        }
//    }
//
//    @Override
//    public void deleteUser(Long userId) {
//        validateUserId(userId);
//        userRepository.deleteById(userId);
//    }
//
//    private void validateUserId(Long userId) {
//        if (userId == null) {
//            throw new IllegalArgumentException("ID пользователя не может быть пустым");
//        }
//    }
//
//    private void validateParams(SearchParams params) {
//        if (params == null) {
//            throw new IllegalArgumentException("Параметры поиска не могут быть пустыми");
//        }
//    }
//
//    private void validateTime(LocalTime time) {
//        if (time == null) {
//            throw new IllegalArgumentException("Время уведомления не может быть пустым");
//        }
//    }
//}
