package ru.mediaportal.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mediaportal.dto.PodcastRequest;
import ru.mediaportal.dto.PodcastResponse;
import ru.mediaportal.error.MissingContent;
import ru.mediaportal.model.Podcast;
import ru.mediaportal.repository.PodcastRepository;
import ru.mediaportal.error.DuplicateEpisode;
import ru.mediaportal.dto.EpisodeRequest;
import ru.mediaportal.model.Episode;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PodcastService {
    private final PodcastRepository repository;

    public PodcastService(PodcastRepository repository) {
        this.repository = repository;
    }

    public List<PodcastResponse> list() {
        return repository.findAllByOrderByIdAsc().stream().map(PodcastResponse::from).toList();
    }

    public PodcastResponse get(long id) {
        return PodcastResponse.from(find(id));
    }

    @Transactional
    public PodcastResponse create(PodcastRequest request) {
        Podcast podcast = new Podcast(request.title());
        replaceEpisodes(podcast, request.episodes());
        return PodcastResponse.from(repository.save(podcast));
    }

    @Transactional
    public PodcastResponse update(long id, PodcastRequest request) {
        Podcast entity = find(id);
        replaceEpisodes(entity, request.episodes());
        repository.flush();
        entity.update(request.title());
        return PodcastResponse.from(entity);
    }

    @Transactional
    public void delete(long id) {
        repository.delete(find(id));
    }

    private Podcast find(long id) {
        return repository.findById(id).orElseThrow(() -> new MissingContent("Подкаст", id));
    }

    // При полной замене совпадающий номер сохраняет идентификатор эпизода.
    private void replaceEpisodes(Podcast podcast, List<EpisodeRequest> requests) {
        var numbers = new HashSet<Integer>();
        for (var item : requests) {
            if (!numbers.add(item.number())) throw new DuplicateEpisode(item.number());
        }
        var episodes = podcast.getEpisodes();
        episodes.removeIf(e -> !numbers.contains(e.getNumber()));
        var existing = new java.util.HashMap<Integer, Episode>();
        episodes.forEach(e -> existing.put(e.getNumber(), e));
        for (var item : requests) {
            Episode episode = existing.get(item.number());
            if (episode == null) {
                episodes.add(new Episode(podcast, item.number(), item.title(), item.audioUrl(), item.durationSeconds()));
            } else {
                episode.update(item.number(), item.title(), item.audioUrl(), item.durationSeconds());
            }
        }
        episodes.sort(Comparator.comparingInt(Episode::getNumber));
    }
}
