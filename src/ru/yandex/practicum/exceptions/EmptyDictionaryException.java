package ru.yandex.practicum.exceptions;

public class EmptyDictionaryException extends WordleSystemException {

    public EmptyDictionaryException(final String message) {
        super(message);
    }
}