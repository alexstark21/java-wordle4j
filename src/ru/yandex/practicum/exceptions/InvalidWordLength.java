package ru.yandex.practicum.exceptions;

public class InvalidWordLength extends WordleGameException {
    private final int inputValue;

    public InvalidWordLength(String message, int inputValue) {
        super(message);
        this.inputValue = inputValue;
    }

    public String getDetailMessage() {
        return getMessage() + ": " + inputValue;
    }
}
