package ru.mediaportal.dto;

import ru.mediaportal.model.Article;
import java.time.LocalDate;

public record ArticleResponse(Long id, String title, String body, String author, LocalDate publicationDate) {
    public static ArticleResponse from(Article entity) {
        return new ArticleResponse(entity.getId(), entity.getTitle(), entity.getBody(), entity.getAuthor(), entity.getPublicationDate());
    }
}
