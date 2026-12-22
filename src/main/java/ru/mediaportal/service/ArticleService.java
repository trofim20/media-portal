package ru.mediaportal.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mediaportal.dto.ArticleRequest;
import ru.mediaportal.dto.ArticleResponse;
import ru.mediaportal.error.MissingContent;
import ru.mediaportal.model.Article;
import ru.mediaportal.repository.ArticleRepository;
import org.springframework.data.domain.Sort;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ArticleService {
    private final ArticleRepository repository;

    public ArticleService(ArticleRepository repository) {
        this.repository = repository;
    }

    public List<ArticleResponse> list() {
        return repository.findAll(Sort.by("id")).stream().map(ArticleResponse::from).toList();
    }

    public ArticleResponse get(long id) {
        return ArticleResponse.from(find(id));
    }

    @Transactional
    public ArticleResponse create(ArticleRequest request) {
        Article entity = new Article(request.title(), request.body(), request.author(), request.publicationDate());
        return ArticleResponse.from(repository.save(entity));
    }

    @Transactional
    public ArticleResponse update(long id, ArticleRequest request) {
        Article entity = find(id);
        entity.update(request.title(), request.body(), request.author(), request.publicationDate());
        return ArticleResponse.from(entity);
    }

    @Transactional
    public void delete(long id) {
        repository.delete(find(id));
    }

    private Article find(long id) {
        return repository.findById(id).orElseThrow(() -> new MissingContent("Статья", id));
    }
}
