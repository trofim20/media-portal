package ru.mediaportal.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record ArticleRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 1000000) String body,
        @NotBlank @Size(max = 120) String author,
        @NotNull LocalDate publicationDate
) {}
