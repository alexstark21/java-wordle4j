package ru.yandex.practicum.exceptions;

public class InvalidCharacters extends WordleGameException {

    public InvalidCharacters(final String message) {
        super(message);
    }
}
