package com.ium.api.goods;

import com.ium.api.artwork.Artwork;
import com.ium.api.artwork.ArtworkRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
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
    private final ArtworkRepository artworks;
    private final MuseumShopGoodsImportService museumShopImporter;

    public GoodsController(GoodsRepository goods, ArtworkRepository artworks, MuseumShopGoodsImportService museumShopImporter) {
        this.goods = goods;
        this.artworks = artworks;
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
        return museumShopGoods;
    }

    @GetMapping("/goods/{id}")
    @Operation(summary = "굿즈 상세 조회", description = "굿즈 ID로 가격, 이미지, 추천 이유, 연결 작품 정보를 조회합니다.")
    Goods detail(@Parameter(description = "조회할 굿즈 ID", example = "museumshop-12345") @PathVariable("id") String id) {
        return goods.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Goods not found: " + id));
    }

    @GetMapping("/artworks/{artworkId}/goods")
    @Operation(summary = "작품 연관 굿즈 조회", description = "특정 작품과 연결된 굿즈 목록을 조회합니다.")
    List<Goods> byArtwork(@Parameter(description = "굿즈를 조회할 작품 ID", example = "water-lilies") @PathVariable("artworkId") String artworkId) {
        List<Goods> directGoods = goods.findByArtworkId(artworkId);
        if (!directGoods.isEmpty()) {
            return directGoods;
        }

        Artwork artwork = artworks.findById(artworkId)
                .orElseThrow(() -> new EntityNotFoundException("Artwork not found: " + artworkId));
        String artworkTitle = normalize(artwork.getTitle());
        return goods.findBySource(MUSEUMSHOP_SOURCE).stream()
                .filter(item -> relatedByTitle(artworkTitle, item))
                .sorted(Comparator.comparing(Goods::getName))
                .toList();
    }

    private boolean relatedByTitle(String artworkTitle, Goods item) {
        if (artworkTitle.length() < 4) {
            return false;
        }
        String goodsText = normalize(String.join(" ",
                nullToBlank(item.getName()),
                nullToBlank(item.getDescription()),
                nullToBlank(item.getCategory())
        ));
        if (goodsText.contains(artworkTitle)) {
            return true;
        }
        int overlap = longestCommonSubstringLength(goodsText, artworkTitle);
        return overlap >= 4 && (double) overlap / artworkTitle.length() >= 0.5;
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{IsAlphabetic}\\p{IsDigit}가-힣]+", "")
                .trim();
    }

    private String nullToBlank(String value) {
        return value == null ? "" : value;
    }

    private int longestCommonSubstringLength(String left, String right) {
        int[][] lengths = new int[left.length() + 1][right.length() + 1];
        int longest = 0;
        for (int i = 1; i <= left.length(); i++) {
            for (int j = 1; j <= right.length(); j++) {
                if (left.charAt(i - 1) == right.charAt(j - 1)) {
                    lengths[i][j] = lengths[i - 1][j - 1] + 1;
                    longest = Math.max(longest, lengths[i][j]);
                }
            }
        }
        return longest;
    }
}
