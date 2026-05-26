package com.ium.api.goods;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GoodsRepository extends JpaRepository<Goods, String> {
    List<Goods> findByArtworkId(String artworkId);
}
