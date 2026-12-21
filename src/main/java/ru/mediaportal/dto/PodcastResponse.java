package ru.mediaportal.dto;

import ru.mediaportal.model.Podcast;
import java.util.List;

public record PodcastResponse(Long id, String title, List<EpisodeResponse> episodes) {
    public static PodcastResponse from(Podcast entity) {
        return new PodcastResponse(entity.getId(), entity.getTitle(),
                entity.getEpisodes().stream().map(EpisodeResponse::from).toList());
    }
}
