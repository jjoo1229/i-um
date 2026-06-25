package com.ium.api.exhibition;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExhibitionSectionRepository extends JpaRepository<ExhibitionSection, String> {
    List<ExhibitionSection> findByExhibitionIdOrderByDisplayOrderAsc(String exhibitionId);
}
