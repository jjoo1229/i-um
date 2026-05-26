package com.ium.api.goods;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class GoodsController {
    private final GoodsRepository goods;

    public GoodsController(GoodsRepository goods) {
        this.goods = goods;
    }

    @GetMapping("/goods")
    List<Goods> list() {
        return goods.findAll();
    }

    @GetMapping("/goods/{id}")
    Goods detail(@PathVariable String id) {
        return goods.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Goods not found: " + id));
    }

    @GetMapping("/artworks/{artworkId}/goods")
    List<Goods> byArtwork(@PathVariable String artworkId) {
        return goods.findByArtworkId(artworkId);
    }
}
