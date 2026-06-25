package com.ium.api.ai;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiSuggestedQuestionRepository extends JpaRepository<AiSuggestedQuestion, Long> {
    List<AiSuggestedQuestion> findByArtworkIdAndModeOrderByDisplayOrderAsc(String artworkId, String mode);

    void deleteByArtworkIdAndMode(String artworkId, String mode);
}
