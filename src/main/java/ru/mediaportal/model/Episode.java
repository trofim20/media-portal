package ru.mediaportal.model;

import jakarta.persistence.*;

@Entity
@Table(name = "episodes")
public class Episode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Integer number;
    private String title;
    private String audioUrl;
    private Integer durationSeconds;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "podcast_id")
    private Podcast podcast;

    protected Episode() {}

    public Episode(Podcast podcast, Integer number, String title, String audioUrl, Integer durationSeconds) {
        this.podcast = podcast;
        update(number, title, audioUrl, durationSeconds);
    }

    public void update(Integer number, String title, String audioUrl, Integer durationSeconds) {
        this.number = number;
        this.title = title;
        this.audioUrl = audioUrl;
        this.durationSeconds = durationSeconds;
    }

    public Long getId() { return id; }
    public Integer getNumber() { return number; }
    public String getTitle() { return title; }
    public String getAudioUrl() { return audioUrl; }
    public Integer getDurationSeconds() { return durationSeconds; }
}
