package ru.mediaportal.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.mediaportal.dto.ArticleRequest;
import ru.mediaportal.dto.ArticleResponse;
import ru.mediaportal.service.ArticleService;
import java.util.List;

@RestController
@RequestMapping("/api/articles")
@Tag(name = "Статья")
public class ArticleController {
    private final ArticleService service;

    public ArticleController(ArticleService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ArticleResponse create(@Valid @RequestBody ArticleRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<ArticleResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public ArticleResponse get(@PathVariable long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public ArticleResponse update(@PathVariable long id, @Valid @RequestBody ArticleRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }
}
