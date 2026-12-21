package ru.mediaportal.error;

public class DuplicateEpisode extends RuntimeException {
    public DuplicateEpisode(int number) {
        super("В подкасте повторяется номер эпизода " + number);
    }
}
