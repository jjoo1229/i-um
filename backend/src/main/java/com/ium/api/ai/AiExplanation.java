package com.ium.api.ai;

import com.ium.api.artwork.Artwork;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.Instant;

@Entity
public class AiExplanation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.EAGER)
    private Artwork artwork;
    private String mode;
    private String content;
    private Instant generatedAt;

    protected AiExplanation() {
    }

    public AiExplanation(Artwork artwork, String mode, String content, Instant generatedAt) {
        this.artwork = artwork;
        this.mode = mode;
        this.content = content;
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

    public String getContent() {
        return content;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }
}
