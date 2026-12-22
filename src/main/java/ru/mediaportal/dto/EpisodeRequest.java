package ru.mediaportal.dto;

import jakarta.validation.constraints.*;

public record EpisodeRequest(
        @NotNull @Positive Integer number,
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 2048) @HttpUrl String audioUrl,
        @NotNull @Positive Integer durationSeconds
) {}
