package ru.mediaportal.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mediaportal.dto.EpisodeRequest;
import ru.mediaportal.dto.EpisodeResponse;
import ru.mediaportal.error.MissingContent;
import ru.mediaportal.model.Episode;
import ru.mediaportal.repository.PodcastRepository;
import ru.mediaportal.error.DuplicateEpisode;
import ru.mediaportal.model.Podcast;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class EpisodeService {
    private final PodcastRepository repository;

    public EpisodeService(PodcastRepository repository) {
        this.repository = repository;
    }

    public List<EpisodeResponse> list(long podcastId) {
        return podcast(podcastId).getEpisodes().stream().map(EpisodeResponse::from).toList();
    }

    public EpisodeResponse get(long podcastId, long id) {
        return EpisodeResponse.from(find(podcast(podcastId), id));
    }

    @Transactional
    public EpisodeResponse create(long podcastId, EpisodeRequest request) {
        Podcast owner = podcast(podcastId);
        checkNumber(owner, request.number(), null);
        Episode episode = new Episode(owner, request.number(), request.title(), request.audioUrl(), request.durationSeconds());
        owner.getEpisodes().add(episode);
        repository.flush();
        return EpisodeResponse.from(episode);
    }

    @Transactional
    public EpisodeResponse update(long podcastId, long id, EpisodeRequest request) {
        Podcast owner = podcast(podcastId);
        Episode entity = find(owner, id);
        checkNumber(owner, request.number(), entity);
        entity.update(request.number(), request.title(), request.audioUrl(), request.durationSeconds());
        return EpisodeResponse.from(entity);
    }

    @Transactional
    public void delete(long podcastId, long id) {
        Podcast owner = podcast(podcastId);
        owner.getEpisodes().remove(find(owner, id));
    }

    private Podcast podcast(long id) {
        return repository.findById(id).orElseThrow(() -> new MissingContent("Подкаст", id));
    }

    private Episode find(Podcast owner, long id) {
        return owner.getEpisodes().stream().filter(e -> e.getId().equals(id)).findFirst()
                .orElseThrow(() -> new MissingContent("Эпизод", id));
    }

    private void checkNumber(Podcast owner, int number, Episode current) {
        if (owner.getEpisodes().stream().anyMatch(e -> e != current && e.getNumber() == number)) {
            throw new DuplicateEpisode(number);
        }
    }
}
