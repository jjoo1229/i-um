package com.ium.api.artwork;

import com.ium.api.history.ViewingHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.util.StringUtils;

@RestController
@RequestMapping("/api/artworks")
@Tag(name = "작품", description = "작품 상세 조회와 관람 기록 저장 API")
public class ArtworkController {
    private final ArtworkRepository artworks;
    private final ViewingHistoryService viewingHistory;

    public ArtworkController(ArtworkRepository artworks, ViewingHistoryService viewingHistory) {
        this.artworks = artworks;
        this.viewingHistory = viewingHistory;
    }

    @GetMapping
    @Operation(summary = "작품 목록 조회", description = "등록된 작품 목록을 조회합니다. KCISA import 데이터가 있으면 데모 seed 작품은 제외합니다.")
    List<Artwork> list() {
        List<Artwork> allArtworks = artworks.findAll();
        List<Artwork> importedArtworks = allArtworks.stream()
                .filter(artwork -> StringUtils.hasText(artwork.getSource()))
                .toList();
        return importedArtworks.isEmpty() ? allArtworks : importedArtworks;
    }

    @GetMapping("/{id}")
    @Operation(summary = "작품 상세 조회", description = "작품 ID로 작품 정보, 작가 정보, 전시 정보를 함께 조회합니다.")
    Artwork detail(@Parameter(description = "조회할 작품 ID", example = "water-lilies") @PathVariable("id") String id) {
        return artworks.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Artwork not found: " + id));
    }

    @PostMapping("/{id}/view")
    @Operation(summary = "작품 관람 기록 저장", description = "NFC 태그 또는 작품 상세 진입 시 사용자의 관람 이력에 작품을 기록합니다.")
    void saveView(
            @Parameter(description = "관람한 작품 ID", example = "water-lilies") @PathVariable("id") String id,
            @Parameter(description = "MVP용 데모 사용자 ID", example = "demo-user")
            @RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId
    ) {
        viewingHistory.record(userId, id);
    }
}
