package com.ium.api.artwork;

import com.ium.api.history.ViewingHistoryService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/artworks")
public class ArtworkController {
    private final ArtworkRepository artworks;
    private final ViewingHistoryService viewingHistory;

    public ArtworkController(ArtworkRepository artworks, ViewingHistoryService viewingHistory) {
        this.artworks = artworks;
        this.viewingHistory = viewingHistory;
    }

    @GetMapping("/{id}")
    @Cacheable(cacheNames = "artwork-detail", key = "#id")
    Artwork detail(@PathVariable String id) {
        return artworks.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Artwork not found: " + id));
    }

    @PostMapping("/{id}/view")
    void saveView(
            @PathVariable String id,
            @RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId
    ) {
        viewingHistory.record(userId, id);
    }
}
