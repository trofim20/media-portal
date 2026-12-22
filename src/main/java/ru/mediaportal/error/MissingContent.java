package ru.mediaportal.error;

public class MissingContent extends RuntimeException {
    public MissingContent(String type, long id) {
        super(type + " с id=" + id + " не найден(а)");
    }
}
