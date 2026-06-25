package com.ium.api.goods;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserGoodsLikeRepository extends JpaRepository<UserGoodsLike, Long> {
    List<UserGoodsLike> findByUserAccountIdOrderByLikedAtDesc(String userId);
    Optional<UserGoodsLike> findByUserAccountIdAndGoodsId(String userId, String goodsId);
    void deleteByUserAccountIdAndGoodsId(String userId, String goodsId);
}
