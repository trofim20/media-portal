package ru.mediaportal.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.mediaportal.dto.VideoRequest;
import ru.mediaportal.dto.VideoResponse;
import ru.mediaportal.service.VideoService;
import java.util.List;

@RestController
@RequestMapping("/api/videos")
@Tag(name = "Видео")
public class VideoController {
    private final VideoService service;

    public VideoController(VideoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VideoResponse create(@Valid @RequestBody VideoRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<VideoResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public VideoResponse get(@PathVariable long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public VideoResponse update(@PathVariable long id, @Valid @RequestBody VideoRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }
}
