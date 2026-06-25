package com.ium.api.history;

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
public class ViewingHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.EAGER)
    private UserAccount userAccount;
    @ManyToOne(fetch = FetchType.EAGER)
    private Artwork artwork;
    private Instant viewedAt;
    private String source;

    protected ViewingHistory() {
    }

    public ViewingHistory(UserAccount userAccount, Artwork artwork, Instant viewedAt, String source) {
        this.userAccount = userAccount;
        this.artwork = artwork;
        this.viewedAt = viewedAt;
        this.source = source;
    }

    public Long getId() {
        return id;
    }

    public UserAccount getUserAccount() {
        return userAccount;
    }

    public Artwork getArtwork() {
        return artwork;
    }

    public Instant getViewedAt() {
        return viewedAt;
    }

    public String getSource() {
        return source;
    }

    public void refresh(Instant viewedAt, String source) {
        this.viewedAt = viewedAt;
        this.source = source;
    }
}
