package ru.mediaportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mediaportal.model.Podcast;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;

public interface PodcastRepository extends JpaRepository<Podcast, Long> {
    @EntityGraph(attributePaths = "episodes")
    List<Podcast> findAllByOrderByIdAsc();
}
