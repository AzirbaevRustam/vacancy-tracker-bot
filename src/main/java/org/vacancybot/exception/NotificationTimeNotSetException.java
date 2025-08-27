package org.vacancybot.exception;

public class NotificationTimeNotSetException extends RuntimeException {
  public NotificationTimeNotSetException() {
    super("Время уведомления не задано");
  }
}