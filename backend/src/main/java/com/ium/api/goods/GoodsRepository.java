package com.ium.api.goods;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GoodsRepository extends JpaRepository<Goods, String> {
    List<Goods> findByArtworkId(String artworkId);

    List<Goods> findBySource(String source);

    Optional<Goods> findBySourceAndExternalId(String source, String externalId);
}
