package com.ium.api.artwork;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtworkAudioGuideRepository extends JpaRepository<ArtworkAudioGuide, Long> {
    Optional<ArtworkAudioGuide> findByArtworkIdAndModeAndVoice(String artworkId, String mode, String voice);
}
