package ru.mediaportal;

import org.junit.jupiter.api.Test;
import ru.mediaportal.dto.*;
import ru.mediaportal.error.DuplicateEpisode;
import ru.mediaportal.error.MissingContent;
import ru.mediaportal.model.*;
import ru.mediaportal.repository.*;
import ru.mediaportal.service.*;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ServiceTest {
    private final PodcastRepository podcasts = mock(PodcastRepository.class);
    private final PodcastService service = new PodcastService(podcasts);
    private final EpisodeRequest first = new EpisodeRequest(1, "Старт", "https://example.org/a", 90);

    /**
     * Проверяет, что при создании подкаста с двумя выпусками под одним номером
     * сервис выбрасывает {@code DuplicateEpisode} до обращения к репозиторию.
     */
    @Test
    void duplicateNumbersPreventSave() {
        var request = new PodcastRequest("Наука", List.of(first, first));
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateEpisode.class);
        verifyNoInteractions(podcasts);
    }

    /**
     * Проверяет полную замену списка выпусков. Сервис обновляет название первого
     * выпуска, сохраняя тот же объект, удаляет пропущенный второй выпуск и добавляет
     * третий. В ответе номера идут по возрастанию, хотя запрос передан в обратном порядке.
     */
    @Test
    void replacementReusesMatchingEpisodeAndRemovesOmittedOnes() {
        Podcast podcast = new Podcast("Истории");
        Episode original = new Episode(podcast, 1, "Старый", "https://example.org/1", 10);
        podcast.getEpisodes().add(original);
        podcast.getEpisodes().add(new Episode(podcast, 2, "Лишний", "https://example.org/2", 30));
        when(podcasts.findById(3L)).thenReturn(Optional.of(podcast));
        var third = new EpisodeRequest(3, "Финал", "https://example.org/3", 60);
        var result = service.update(3, new PodcastRequest("Наука", List.of(third, first)));
        assertThat(result.episodes()).extracting(EpisodeResponse::number).containsExactly(1, 3);
        assertThat(podcast.getEpisodes().getFirst()).isSameAs(original);
        assertThat(original.getTitle()).isEqualTo("Старт");
    }

    /**
     * Проверяет, что сервис меняет длительность найденного видео на 30 секунд
     * и возвращает в ответе новый заголовок «Версия 2».
     */
    @Test
    void updateChangesManagedVideo() {
        var repository = mock(VideoRepository.class);
        var video = new Video("Пилот", "https://example.org/1", 10);
        when(repository.findById(7L)).thenReturn(Optional.of(video));
        var result = new VideoService(repository).update(7, new VideoRequest("Версия 2", "https://example.org/2", 30));
        assertThat(video.getDurationSeconds()).isEqualTo(30);
        assertThat(result.title()).isEqualTo("Версия 2");
    }

    /**
     * Проверяет удаление отсутствующей статьи. Сервис должен выбросить
     * {@code MissingContent} и не вызывать метод удаления репозитория.
     */
    @Test
    void missingArticleCannotBeDeleted() {
        var repository = mock(ArticleRepository.class);
        assertThatThrownBy(() -> new ArticleService(repository).delete(42)).isInstanceOf(MissingContent.class);
        verify(repository, never()).delete(any(Article.class));
    }
}
