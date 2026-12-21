package ru.mediaportal.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "articles")
public class Article {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    @Column(columnDefinition = "text")
    private String body;
    private String author;
    private LocalDate publicationDate;

    protected Article() {}

    public Article(String title, String body, String author, LocalDate publicationDate) {
        update(title, body, author, publicationDate);
    }

    public void update(String title, String body, String author, LocalDate publicationDate) {
        this.title = title;
        this.body = body;
        this.author = author;
        this.publicationDate = publicationDate;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getBody() { return body; }
    public String getAuthor() { return author; }
    public LocalDate getPublicationDate() { return publicationDate; }
}
