package ru.mediaportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mediaportal.model.Article;

public interface ArticleRepository extends JpaRepository<Article, Long> {
}
