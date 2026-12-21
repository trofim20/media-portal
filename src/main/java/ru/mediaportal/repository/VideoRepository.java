package ru.mediaportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mediaportal.model.Video;

public interface VideoRepository extends JpaRepository<Video, Long> {
}
