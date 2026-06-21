package com.ium.api.artwork;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtworkRepository extends JpaRepository<Artwork, String> {
    Optional<Artwork> findBySourceAndExternalId(String source, String externalId);
}
