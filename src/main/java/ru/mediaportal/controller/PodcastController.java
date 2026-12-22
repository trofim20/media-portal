package ru.mediaportal.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.mediaportal.dto.PodcastRequest;
import ru.mediaportal.dto.PodcastResponse;
import ru.mediaportal.service.PodcastService;
import java.util.List;

@RestController
@RequestMapping("/api/podcasts")
@Tag(name = "Подкаст")
public class PodcastController {
    private final PodcastService service;

    public PodcastController(PodcastService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PodcastResponse create(@Valid @RequestBody PodcastRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<PodcastResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public PodcastResponse get(@PathVariable long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public PodcastResponse update(@PathVariable long id, @Valid @RequestBody PodcastRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }
}
