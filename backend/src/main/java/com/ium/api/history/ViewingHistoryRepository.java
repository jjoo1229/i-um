package com.ium.api.history;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ViewingHistoryRepository extends JpaRepository<ViewingHistory, Long> {
    List<ViewingHistory> findByUserAccountIdOrderByViewedAtDesc(String userId);
    Optional<ViewingHistory> findByUserAccountIdAndArtworkId(String userId, String artworkId);
    void deleteByUserAccountIdAndArtworkId(String userId, String artworkId);
}
