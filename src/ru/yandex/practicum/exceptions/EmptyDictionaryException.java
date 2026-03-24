package ru.yandex.practicum.exceptions;

public class EmptyDictionaryException extends WordleSystemException {

    public EmptyDictionaryException(String message) {
        super(message);
    }
}