package com.ium.api.exhibition;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExhibitionRepository extends JpaRepository<Exhibition, String> {
    Optional<Exhibition> findFirstByCurrentTrueOrderByDisplayOrderAsc();

    List<Exhibition> findByStatusOrderByDisplayOrderAscStartsOnAsc(String status);

    List<Exhibition> findByTypeOrderByDisplayOrderAscTitleAsc(String type);

    Optional<Exhibition> findFirstByCurrentTrue();
}