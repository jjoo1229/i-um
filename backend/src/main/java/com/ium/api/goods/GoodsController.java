package com.ium.api.goods;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "굿즈", description = "뮤지엄 굿즈 목록, 상세, 작품 연관 굿즈 조회 API")
public class GoodsController {
    private static final String MUSEUMSHOP_SOURCE = "MUSEUMSHOP";

    private final GoodsRepository goods;
    private final MuseumShopGoodsImportService museumShopImporter;

    public GoodsController(GoodsRepository goods, MuseumShopGoodsImportService museumShopImporter) {
        this.goods = goods;
        this.museumShopImporter = museumShopImporter;
    }

    @GetMapping("/goods")
    @Operation(summary = "굿즈 목록 조회", description = "등록된 전체 뮤지엄 굿즈 목록을 조회합니다.")
    List<Goods> list() {
        List<Goods> museumShopGoods = goods.findBySource(MUSEUMSHOP_SOURCE);
        if (museumShopGoods.isEmpty()) {
            museumShopImporter.importDefaultCategories(1, null);
            museumShopGoods = goods.findBySource(MUSEUMSHOP_SOURCE);
        }
        return museumShopGoods.isEmpty() ? goods.findAll() : museumShopGoods;
    }

    @GetMapping("/goods/{id}")
    @Operation(summary = "굿즈 상세 조회", description = "굿즈 ID로 가격, 이미지, 추천 이유, 연결 작품 정보를 조회합니다.")
    Goods detail(@Parameter(description = "조회할 굿즈 ID", example = "monet-scarf") @PathVariable("id") String id) {
        return goods.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Goods not found: " + id));
    }

    @GetMapping("/artworks/{artworkId}/goods")
    @Operation(summary = "작품 연관 굿즈 조회", description = "특정 작품과 연결된 굿즈 목록을 조회합니다.")
    List<Goods> byArtwork(@Parameter(description = "굿즈를 조회할 작품 ID", example = "water-lilies") @PathVariable("artworkId") String artworkId) {
        return goods.findByArtworkId(artworkId);
    }
}
