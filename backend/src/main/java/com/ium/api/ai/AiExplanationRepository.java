package com.ium.api.ai;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiExplanationRepository extends JpaRepository<AiExplanation, Long> {
    Optional<AiExplanation> findFirstByArtworkIdAndModeOrderByGeneratedAtDesc(String artworkId, String mode);

    void deleteByArtworkIdAndMode(String artworkId, String mode);
}
