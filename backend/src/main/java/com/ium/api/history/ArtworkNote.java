package com.ium.api.history;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ium.api.artwork.Artwork;
import com.ium.api.user.UserAccount;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.Instant;

@Entity
public class ArtworkNote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.EAGER)
    private UserAccount userAccount;
    @ManyToOne(fetch = FetchType.EAGER)
    private Artwork artwork;
    private String note;
    private Instant updatedAt;

    protected ArtworkNote() {
    }

    public ArtworkNote(UserAccount userAccount, Artwork artwork, String note, Instant updatedAt) {
        this.userAccount = userAccount;
        this.artwork = artwork;
        this.note = note;
        this.updatedAt = updatedAt;
    }

    public void update(String note, Instant updatedAt) {
        this.note = note;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    @JsonIgnore
    public UserAccount getUserAccount() {
        return userAccount;
    }

    public Artwork getArtwork() {
        return artwork;
    }

    public String getNote() {
        return note;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
