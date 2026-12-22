package ru.mediaportal.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.mediaportal.dto.EpisodeRequest;
import ru.mediaportal.dto.EpisodeResponse;
import ru.mediaportal.service.EpisodeService;
import java.util.List;

@RestController
@RequestMapping("/api/podcasts/{podcastId}/episodes")
@Tag(name = "Эпизод")
public class EpisodeController {
    private final EpisodeService service;

    public EpisodeController(EpisodeService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EpisodeResponse create(@PathVariable long podcastId, @Valid @RequestBody EpisodeRequest request) {
        return service.create(podcastId, request);
    }

    @GetMapping
    public List<EpisodeResponse> list(@PathVariable long podcastId) {
        return service.list(podcastId);
    }

    @GetMapping("/{id}")
    public EpisodeResponse get(@PathVariable long podcastId, @PathVariable long id) {
        return service.get(podcastId, id);
    }

    @PutMapping("/{id}")
    public EpisodeResponse update(@PathVariable long podcastId, @PathVariable long id, @Valid @RequestBody EpisodeRequest request) {
        return service.update(podcastId, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long podcastId, @PathVariable long id) {
        service.delete(podcastId, id);
    }
}
