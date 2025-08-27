package org.vacancybot.exception;

public class InvalidSearchParametersException extends RuntimeException {
    public InvalidSearchParametersException(String message) {
        super(message);
    }
}
