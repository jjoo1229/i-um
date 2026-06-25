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
public class AiSuggestedQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    private Artwork artwork;
    private String mode;
    private Integer displayOrder;
    private String question;
    private Instant generatedAt;

    protected AiSuggestedQuestion() {
    }

    public AiSuggestedQuestion(Artwork artwork, String mode, Integer displayOrder, String question, Instant generatedAt) {
        this.artwork = artwork;
        this.mode = mode;
        this.displayOrder = displayOrder;
        this.question = question;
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

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public String getQuestion() {
        return question;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }
}
