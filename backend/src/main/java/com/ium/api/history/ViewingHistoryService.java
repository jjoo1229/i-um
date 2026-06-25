package com.ium.api.history;

import com.ium.api.artwork.ArtworkRepository;
import com.ium.api.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ViewingHistoryService {
    private final ViewingHistoryRepository viewingHistory;
    private final UserRepository users;
    private final ArtworkRepository artworks;

    public ViewingHistoryService(ViewingHistoryRepository viewingHistory, UserRepository users, ArtworkRepository artworks) {
        this.viewingHistory = viewingHistory;
        this.users = users;
        this.artworks = artworks;
    }

    @Transactional
    public ViewingHistory record(String userId, String artworkId) {
        Instant now = Instant.now();
        return viewingHistory.findByUserAccountIdAndArtworkId(userId, artworkId)
                .map(existing -> {
                    existing.refresh(now, "NFC");
                    return viewingHistory.save(existing);
                })
                .orElseGet(() -> viewingHistory.save(new ViewingHistory(
                        users.findById(userId).orElseThrow(() -> new EntityNotFoundException("User not found: " + userId)),
                        artworks.findById(artworkId).orElseThrow(() -> new EntityNotFoundException("Artwork not found: " + artworkId)),
                        now,
                        "NFC"
                )));
    }
}
