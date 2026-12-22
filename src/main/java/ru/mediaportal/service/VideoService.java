package ru.mediaportal.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mediaportal.dto.VideoRequest;
import ru.mediaportal.dto.VideoResponse;
import ru.mediaportal.error.MissingContent;
import ru.mediaportal.model.Video;
import ru.mediaportal.repository.VideoRepository;
import org.springframework.data.domain.Sort;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class VideoService {
    private final VideoRepository repository;

    public VideoService(VideoRepository repository) {
        this.repository = repository;
    }

    public List<VideoResponse> list() {
        return repository.findAll(Sort.by("id")).stream().map(VideoResponse::from).toList();
    }

    public VideoResponse get(long id) {
        return VideoResponse.from(find(id));
    }

    @Transactional
    public VideoResponse create(VideoRequest request) {
        Video entity = new Video(request.title(), request.url(), request.durationSeconds());
        return VideoResponse.from(repository.save(entity));
    }

    @Transactional
    public VideoResponse update(long id, VideoRequest request) {
        Video entity = find(id);
        entity.update(request.title(), request.url(), request.durationSeconds());
        return VideoResponse.from(entity);
    }

    @Transactional
    public void delete(long id) {
        repository.delete(find(id));
    }

    private Video find(long id) {
        return repository.findById(id).orElseThrow(() -> new MissingContent("Видео", id));
    }
}
