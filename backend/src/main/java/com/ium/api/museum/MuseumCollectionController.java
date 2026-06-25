package com.ium.api.museum;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/museum/kcisa/collections")
@Tag(name = "박물관 데이터 import", description = "국립중앙박물관 KCISA 소장품 API 데이터를 내부 DB로 가져오는 API")
public class MuseumCollectionController {
    private final KcisaCollectionImportService importer;
    private final DemoAssetPreparationService demoAssets;

    public MuseumCollectionController(KcisaCollectionImportService importer, DemoAssetPreparationService demoAssets) {
        this.importer = importer;
        this.demoAssets = demoAssets;
    }

    @PostMapping("/import")
    @Operation(
            summary = "국립중앙박물관 소장품 import",
            description = "KCISA 국립중앙박물관 소장품 검색 API를 호출해 artist와 artwork 테이블에 저장하거나 갱신합니다. KCISA_SERVICE_KEY 환경 변수가 필요합니다."
    )
    KcisaCollectionImportService.ImportResult importCollections(
            @Parameter(description = "가져올 페이지 번호", example = "1")
            @RequestParam(name = "pageNo", defaultValue = "1") int pageNo,
            @Parameter(description = "페이지당 가져올 소장품 수. 1부터 100까지 허용합니다.", example = "10")
            @RequestParam(name = "numOfRows", defaultValue = "10") int numOfRows
    ) {
        if (pageNo < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "pageNo must be greater than 0");
        }
        if (numOfRows < 1 || numOfRows > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "numOfRows must be between 1 and 100");
        }
        return importer.importPage(pageNo, numOfRows);
    }

    @PostMapping("/demo/prepare")
    @Operation(
            summary = "데모 데이터와 사전 생성 자산 준비",
            description = "KCISA 소장품 100개를 가져오고 이미지를 로컬 캐시한 뒤, 대표 10개 작품의 도슨트 스크립트와 Qwen TTS 오디오를 생성합니다."
    )
    DemoAssetPreparationService.DemoPrepareResult prepareDemoAssets(
            @Parameter(description = "가져올 작품 수. 0이면 기존 DB 데이터만 캐시합니다. 0부터 100까지 허용합니다.", example = "100")
            @RequestParam(name = "importCount", defaultValue = "100") int importCount,
            @Parameter(description = "음성 도슨트를 생성할 대표 작품 수. 1부터 20까지 허용합니다.", example = "10")
            @RequestParam(name = "audioCount", defaultValue = "10") int audioCount
    ) {
        if (importCount < 0 || importCount > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "importCount must be between 0 and 100");
        }
        if (audioCount < 1 || audioCount > 20) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "audioCount must be between 1 and 20");
        }
        return demoAssets.prepare(importCount, audioCount);
    }
    @PostMapping("/metadata/backfill")
    @Operation(
            summary = "기존 소장품 메타데이터 보강",
            description = "이미 DB에 저장된 KCISA 소장품의 sourceUrl 상세 페이지를 다시 읽어 영문명, 국적/시대, 재질, 분류, 출토지, 크기 값을 채웁니다. KCISA_SERVICE_KEY 없이도 실행할 수 있습니다."
    )
    KcisaCollectionImportService.MetadataBackfillResult backfillMetadata(
            @Parameter(description = "한 번에 보강할 최대 작품 수. 1부터 100까지 허용합니다.", example = "20")
            @RequestParam(name = "limit", defaultValue = "20") int limit
    ) {
        if (limit < 1 || limit > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "limit must be between 1 and 100");
        }
        return importer.backfillVisitorMetadata(limit);
    }
}
