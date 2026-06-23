package com.ium.api.exhibition;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/exhibitions")
@Tag(name = "전시", description = "현재 전시와 전시 상세 조회 API")
public class ExhibitionController {
    private final ExhibitionRepository exhibitions;
    private final ExhibitionSectionRepository sections;
    private final MuseumExhibitionImportService importer;

    public ExhibitionController(
            ExhibitionRepository exhibitions,
            ExhibitionSectionRepository sections,
            MuseumExhibitionImportService importer
    ) {
        this.exhibitions = exhibitions;
        this.sections = sections;
        this.importer = importer;
    }

    @GetMapping("/current")
    @Operation(summary = "현재 전시 조회", description = "홈 화면에 표시할 현재 진행 중인 전시 정보를 조회합니다.")
    Exhibition current() {
        return exhibitions.findFirstByCurrentTrueOrderByDisplayOrderAsc()
                .or(() -> exhibitions.findFirstByCurrentTrue())
                .orElseThrow(() -> new EntityNotFoundException("Current exhibition not found"));
    }

    @GetMapping
    @Operation(summary = "전시 목록 조회", description = "상태 또는 유형 기준으로 전시 목록을 조회합니다.")
    List<Exhibition> list(
            @Parameter(description = "전시 상태", example = "CURRENT") @RequestParam(value = "status", required = false) String status,
            @Parameter(description = "전시 유형", example = "PERMANENT") @RequestParam(value = "type", required = false) String type
    ) {
        if (type != null && !type.isBlank()) {
            return exhibitions.findByTypeOrderByDisplayOrderAscTitleAsc(type.toUpperCase());
        }
        if (status != null && !status.isBlank()) {
            return exhibitions.findByStatusOrderByDisplayOrderAscStartsOnAsc(status.toUpperCase());
        }
        return exhibitions.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "전시 상세 조회", description = "전시 ID로 전시명, 장소, 기간 등 상세 정보를 조회합니다.")
    Exhibition detail(@Parameter(description = "조회할 전시 ID", example = "nmok-permanent") @PathVariable("id") String id) {
        return exhibitions.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Exhibition not found: " + id));
    }

    @GetMapping("/{id}/sections")
    @Operation(summary = "전시 섹션 조회", description = "상설전시의 층/관/실 등 전시 내부 섹션을 조회합니다.")
    List<ExhibitionSection> sections(@PathVariable("id") String id) {
        return sections.findByExhibitionIdOrderByDisplayOrderAsc(id);
    }

    @PostMapping("/import/museum")
    @Operation(summary = "국립중앙박물관 전시 수집", description = "공식 상설전시/현재 특별전시 페이지를 조회해 전시 DB를 갱신합니다.")
    MuseumExhibitionImportService.ImportResult importMuseumExhibitions() {
        return importer.importMuseumExhibitions();
    }
}