package com.ium.api.history;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtworkNoteRepository extends JpaRepository<ArtworkNote, Long> {
    List<ArtworkNote> findByUserAccountIdOrderByUpdatedAtDesc(String userId);
    Optional<ArtworkNote> findByUserAccountIdAndArtworkId(String userId, String artworkId);
    void deleteByUserAccountIdAndArtworkId(String userId, String artworkId);
}
