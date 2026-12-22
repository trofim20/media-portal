package ru.mediaportal.dto;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import java.util.List;

public record PodcastRequest(
        @NotBlank @Size(max = 200) String title,
        @NotNull List<@NotNull @Valid EpisodeRequest> episodes
) {}
