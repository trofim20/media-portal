package ru.mediaportal.dto;

import ru.mediaportal.model.Video;

public record VideoResponse(Long id, String title, String url, Integer durationSeconds) {
    public static VideoResponse from(Video entity) {
        return new VideoResponse(entity.getId(), entity.getTitle(), entity.getUrl(), entity.getDurationSeconds());
    }
}
