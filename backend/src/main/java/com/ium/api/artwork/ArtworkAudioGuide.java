package com.ium.api.artwork;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.Instant;

@Entity
public class ArtworkAudioGuide {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.EAGER)
    private Artwork artwork;
    private String mode;
    private String voice;
    private String script;
    private String audioUrl;
    private Integer durationMs;
    private String textHash;
    private Instant generatedAt;

    protected ArtworkAudioGuide() {
    }

    public ArtworkAudioGuide(
            Artwork artwork,
            String mode,
            String voice,
            String script,
            String audioUrl,
            Integer durationMs,
            String textHash,
            Instant generatedAt
    ) {
        this.artwork = artwork;
        this.mode = mode;
        this.voice = voice;
        this.script = script;
        this.audioUrl = audioUrl;
        this.durationMs = durationMs;
        this.textHash = textHash;
        this.generatedAt = generatedAt;
    }

    public void update(String script, String audioUrl, Integer durationMs, String textHash, Instant generatedAt) {
        this.script = script;
        this.audioUrl = audioUrl;
        this.durationMs = durationMs;
        this.textHash = textHash;
        this.generatedAt = generatedAt;
    }

    public Long getId() {
        return id;
    }

    public Artwork getArtwork() {
        return artwork;
    }

    public String getMode() {
        return mode;
    }

    public String getVoice() {
        return voice;
    }

    public String getScript() {
        return script;
    }

    public String getAudioUrl() {
        return audioUrl;
    }

    public Integer getDurationMs() {
        return durationMs;
    }

    public String getTextHash() {
        return textHash;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }
}
