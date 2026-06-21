package com.ium.api.exhibition;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/exhibitions")
@Tag(name = "전시", description = "현재 전시와 전시 상세 조회 API")
public class ExhibitionController {
    private final ExhibitionRepository exhibitions;

    public ExhibitionController(ExhibitionRepository exhibitions) {
        this.exhibitions = exhibitions;
    }

    @GetMapping("/current")
    @Operation(summary = "현재 전시 조회", description = "홈 화면에 표시할 현재 진행 중인 전시 정보를 조회합니다.")
    Exhibition current() {
        return exhibitions.findFirstByCurrentTrue()
                .orElseThrow(() -> new EntityNotFoundException("Current exhibition not found"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "전시 상세 조회", description = "전시 ID로 전시명, 장소, 기간 등 상세 정보를 조회합니다.")
    Exhibition detail(@Parameter(description = "조회할 전시 ID", example = "impressionism-2024") @PathVariable("id") String id) {
        return exhibitions.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Exhibition not found: " + id));
    }
}
