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

    public MuseumCollectionController(KcisaCollectionImportService importer) {
        this.importer = importer;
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
}
