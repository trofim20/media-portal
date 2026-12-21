package ru.mediaportal.dto;

import jakarta.validation.constraints.*;

public record VideoRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 2048) @HttpUrl String url,
        @NotNull @Positive Integer durationSeconds
) {}
