package ru.mediaportal.dto;

import ru.mediaportal.model.Episode;

public record EpisodeResponse(Long id, Integer number, String title, String audioUrl, Integer durationSeconds) {
    public static EpisodeResponse from(Episode entity) {
        return new EpisodeResponse(entity.getId(), entity.getNumber(), entity.getTitle(), entity.getAudioUrl(), entity.getDurationSeconds());
    }
}
