package com.ium.api.cart;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUserAccountIdOrderByIdDesc(String userId);
    Optional<CartItem> findByUserAccountIdAndGoodsId(String userId, String goodsId);
}
