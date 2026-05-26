package com.ium.api.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ViewingHistoryRepository extends JpaRepository<ViewingHistory, Long> {
    List<ViewingHistory> findByUserAccountIdOrderByViewedAtDesc(String userId);
}
