package ru.mediaportal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=${TEST_DB_URL:jdbc:tc:postgresql:16-alpine:///portal_test}",
        "spring.datasource.username=${TEST_DB_USER:portal}",
        "spring.datasource.password=${TEST_DB_PASSWORD:portal_local}"
})
@AutoConfigureMockMvc
class PortalApiTest {
    private static final String ARTICLES = "/api/articles";
    private static final String VIDEOS = "/api/videos";
    private static final String PODCASTS = "/api/podcasts";
    private static final String EPISODE = """
            {"title":"Пилот","number":1,"durationSeconds":90,"audioUrl":"https://example.org/1.mp3"}
            """;
    private static final String PODCAST = """
            {"title":"История","episodes":[%s]}
            """;

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper mapper;
    @Autowired
    JdbcTemplate jdbc;

    private JsonNode send(MockHttpServletRequestBuilder request, String body, int expected) throws Exception {
        byte[] response = mvc.perform(request.contentType(APPLICATION_JSON).content(body))
                .andExpect(status().is(expected)).andReturn().getResponse().getContentAsByteArray();
        return mapper.readTree(response);
    }

    private String createAt(String path, String body) throws Exception {
        long id = send(post(path), body, 201).required("id").asLong();
        assertThat(id).isPositive();
        return path + "/" + id;
    }

    private void lifecycle(String path, String body) throws Exception {
        String url = createAt(path, body);
        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(get(url)).andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Пилот"));
        send(put(url), body.replace("Пилот", "Финал"), 200);
        mvc.perform(get(url)).andExpect(jsonPath("$.title").value("Финал"));
        mvc.perform(delete(url)).andExpect(status().isNoContent());
        mvc.perform(get(url)).andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
    }

    /**
     * Проверяет создание статьи, получение списка и чтение по ID.
     * После PUT повторное чтение должно вернуть новый заголовок, а после
     * удаления со статусом 204 запрос по прежнему ID должен вернуть 404.
     *
     * @throws Exception если не удалось выполнить запрос MockMvc или разобрать ответ
     */
    @Test
    void articleCrud() throws Exception {
        lifecycle(ARTICLES, """
                {"title":"Пилот","body":"Текст","author":"Анна","publicationDate":"2025-03-01"}
                """);
    }

    /**
     * Проверяет создание видео с URL и длительностью, получение списка и чтение
     * по ID. Изменённый заголовок должен сохраниться, а после удаления видео
     * запрос по прежнему ID должен вернуть 404.
     *
     * @throws Exception если не удалось выполнить запрос MockMvc или разобрать ответ
     */
    @Test
    void videoCrud() throws Exception {
        lifecycle(VIDEOS, """
                {"title":"Пилот","url":"https://example.org/1.mp4","durationSeconds":15}
                """);
    }

    /**
     * Проверяет создание, чтение, изменение и удаление эпизода в подкасте.
     * Запрос эпизода через ID другого подкаста должен вернуть 404, а попытка
     * повторно занять номер в том же подкасте — 409.
     *
     * @throws Exception если не удалось выполнить запрос MockMvc или разобрать ответ
     */
    @Test
    void episodesAreScopedToTheirPodcast() throws Exception {
        String owner = createAt(PODCASTS, PODCAST.formatted(""));
        String other = createAt(PODCASTS, PODCAST.formatted(""));
        lifecycle(owner + "/episodes", EPISODE);
        String episode = createAt(owner + "/episodes", EPISODE);
        mvc.perform(get(episode.replace(owner + "/", other + "/"))).andExpect(status().isNotFound());
        send(post(owner + "/episodes"), EPISODE, 409);
        mvc.perform(delete(owner)).andExpect(status().isNoContent());
        mvc.perform(delete(other)).andExpect(status().isNoContent());
    }

    /**
     * Проверяет сортировку эпизодов и полную замену списка через PUT.
     * При повторе номера API возвращает 409 и сохраняет исходный список.
     * При успешной замене оставшийся выпуск сохраняет ID и получает новый заголовок.
     * После удаления подкаста в PostgreSQL не должно остаться его эпизодов.
     *
     * @throws Exception если не удалось выполнить запрос MockMvc или разобрать ответ
     */
    @Test
    void podcastReplacementAndCascade() throws Exception {
        String second = EPISODE.replace("number\":1", "number\":2");
        String url = createAt(PODCASTS, PODCAST.formatted(second + "," + EPISODE));
        mvc.perform(get(PODCASTS)).andExpect(status().isOk());
        var original = send(get(url), "", 200).required("episodes");
        assertThat(original.get(0).get("number").asInt()).isOne();
        send(put(url), PODCAST.formatted(second + "," + second), 409);
        assertThat(send(get(url), "", 200).get("episodes")).isEqualTo(original);
        var changed = send(put(url), PODCAST.formatted(second.replace("Пилот", "Новый")), 200);
        assertThat(changed.at("/episodes/0/id")).isEqualTo(original.get(1).get("id"));
        mvc.perform(get(url)).andExpect(jsonPath("$.episodes.length()").value(1))
                .andExpect(jsonPath("$.episodes[0].title").value("Новый"));
        mvc.perform(delete(url)).andExpect(status().isNoContent());
        mvc.perform(get(url)).andExpect(status().isNotFound());
        long id = Long.parseLong(url.substring(url.lastIndexOf('/') + 1));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM episodes WHERE podcast_id=?", Long.class, id)).isZero();
    }

    /**
     * Проверяет ответ 400 для неверных полей видео, пустой статьи, некорректных
     * эпизодов, повреждённого JSON и нечислового ID. Для видео и статьи дополнительно
     * проверяет число ошибок в поле {@code fields}.
     *
     * @throws Exception если не удалось выполнить запрос MockMvc или разобрать ответ
     */
    @Test
    void invalidPayloadsUseConsistentErrors() throws Exception {
        var error = send(post(VIDEOS), """
                {"title":" ","url":"ftp://example.org","durationSeconds":0}
                """, 400);
        assertThat(error.get("fields").size()).isEqualTo(3);
        assertThat(send(post(ARTICLES), "{}", 400).get("fields").size()).isEqualTo(4);
        assertThat(send(post(PODCASTS), PODCAST.formatted("null"), 400).get("status").asInt()).isEqualTo(400);
        send(post(PODCASTS), PODCAST.formatted(EPISODE.replace("90", "-1")), 400);
        send(post(ARTICLES), "{", 400);
        send(get(VIDEOS + "/abc"), "", 400);
    }

    /**
     * Проверяет доступность документа OpenAPI и страницы Swagger UI по HTTP.
     * В разделе {@code paths} должно быть восемь путей — по два на каждый тип ресурса.
     *
     * @throws Exception если не удалось выполнить запрос MockMvc или разобрать ответ
     */
    @Test
    void swaggerDescribesAllResources() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths.length()").value(8));
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }
}
