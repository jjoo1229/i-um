package com.ium.api.goods;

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
@RequestMapping("/api/museum/goods")
@Tag(name = "Museum shop goods import", description = "Import goods from the National Museum Foundation shop into the local DB")
public class MuseumShopGoodsController {
    private final MuseumShopGoodsImportService importer;

    public MuseumShopGoodsController(MuseumShopGoodsImportService importer) {
        this.importer = importer;
    }

    @PostMapping("/import")
    @Operation(
            summary = "Import museum shop goods",
            description = "Reads a public museumshop.or.kr product list page and upserts goods into the local goods table. Defaults to the museum-specialized goods category."
    )
    MuseumShopGoodsImportService.ImportResult importGoods(
            @Parameter(description = "museumshop.or.kr product category code. Museum-specialized goods is 001009000.", example = "001009000")
            @RequestParam(name = "bcode", defaultValue = "001009000") String bcode,
            @Parameter(description = "List page number to import.", example = "1")
            @RequestParam(name = "page", defaultValue = "1") int page,
            @Parameter(description = "Optional artwork id to link imported goods to.", example = "kcisa-cpm-003-PS0100100100100333100000")
            @RequestParam(name = "artworkId", required = false) String artworkId
    ) {
        if (page < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page must be greater than 0");
        }
        return importer.importList(bcode, page, artworkId);
    }

    @PostMapping("/import/default-categories")
    @Operation(
            summary = "Import all default museum shop categories",
            description = "Imports public product list pages for the top-level museumshop.or.kr categories such as stationery, hobby/toys, books, craft goods, and museum-specialized goods."
    )
    MuseumShopGoodsImportService.ImportAllResult importDefaultCategories(
            @Parameter(description = "Maximum number of pages to crawl per category.", example = "2")
            @RequestParam(name = "maxPagesPerCategory", defaultValue = "1") int maxPagesPerCategory,
            @Parameter(description = "Optional artwork id to link imported goods to.", example = "kcisa-cpm-003-PS0100100100100333100000")
            @RequestParam(name = "artworkId", required = false) String artworkId
    ) {
        if (maxPagesPerCategory < 1 || maxPagesPerCategory > 20) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "maxPagesPerCategory must be between 1 and 20");
        }
        return importer.importDefaultCategories(maxPagesPerCategory, artworkId);
    }
}
