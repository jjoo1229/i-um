package com.ium.api.history;

import com.ium.api.artwork.ArtworkRepository;
import com.ium.api.user.UserRepository;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/me/artwork-notes")
public class ArtworkNoteController {
    private final ArtworkNoteRepository notes;
    private final UserRepository users;
    private final ArtworkRepository artworks;

    public ArtworkNoteController(ArtworkNoteRepository notes, UserRepository users, ArtworkRepository artworks) {
        this.notes = notes;
        this.users = users;
        this.artworks = artworks;
    }

    @GetMapping
    List<ArtworkNote> list(
            @Parameter(description = "MVP용 데모 사용자 ID", example = "demo-user")
            @RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId
    ) {
        return notes.findByUserAccountIdOrderByUpdatedAtDesc(userId);
    }

    @GetMapping("/{artworkId}")
    ArtworkNote detail(
            @Parameter(description = "MVP용 데모 사용자 ID", example = "demo-user")
            @RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId,
            @PathVariable("artworkId") String artworkId
    ) {
        return notes.findByUserAccountIdAndArtworkId(userId, artworkId)
                .orElseThrow(() -> new EntityNotFoundException("Artwork note not found: " + artworkId));
    }

    @PutMapping("/{artworkId}")
    ArtworkNote save(
            @Parameter(description = "MVP용 데모 사용자 ID", example = "demo-user")
            @RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId,
            @PathVariable("artworkId") String artworkId,
            @Valid @RequestBody SaveArtworkNoteRequest request
    ) {
        String trimmed = request.note().trim();
        if (trimmed.isBlank()) {
            delete(userId, artworkId);
            return null;
        }
        return notes.findByUserAccountIdAndArtworkId(userId, artworkId)
                .map(existing -> {
                    existing.update(trimmed, Instant.now());
                    return notes.save(existing);
                })
                .orElseGet(() -> notes.save(new ArtworkNote(
                        users.findById(userId).orElseThrow(() -> new EntityNotFoundException("User not found: " + userId)),
                        artworks.findById(artworkId).orElseThrow(() -> new EntityNotFoundException("Artwork not found: " + artworkId)),
                        trimmed,
                        Instant.now()
                )));
    }

    @DeleteMapping("/{artworkId}")
    @Transactional
    void delete(
            @Parameter(description = "MVP용 데모 사용자 ID", example = "demo-user")
            @RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId,
            @PathVariable("artworkId") String artworkId
    ) {
        notes.deleteByUserAccountIdAndArtworkId(userId, artworkId);
    }

    record SaveArtworkNoteRequest(String note) {
    }
}
