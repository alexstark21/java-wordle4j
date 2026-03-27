package ru.yandex.practicum.exceptions;

public class WordNotFoundInDictionary extends WordleGameException {

    public WordNotFoundInDictionary(String message) {
        super(message);
    }
}
