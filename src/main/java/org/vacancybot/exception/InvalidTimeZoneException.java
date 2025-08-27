package org.vacancybot.exception;

public class InvalidTimeZoneException extends RuntimeException {
  public InvalidTimeZoneException(String timeZone) {
    super("Неверный формат часового пояса: " + timeZone + ". Используйте формат UTC+3, UTC-5, UTC+3:30");
  }
}