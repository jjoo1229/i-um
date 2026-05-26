package com.ium.api.exhibition;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExhibitionRepository extends JpaRepository<Exhibition, String> {
    Optional<Exhibition> findFirstByCurrentTrue();
}
