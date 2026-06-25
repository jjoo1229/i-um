package com.ium.api.goods;

import com.ium.api.user.UserRepository;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.persistence.EntityNotFoundException;
import java.time.Instant;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/me/goods-likes")
public class UserGoodsLikeController {
    private final UserGoodsLikeRepository likes;
    private final UserRepository users;
    private final GoodsRepository goods;

    public UserGoodsLikeController(UserGoodsLikeRepository likes, UserRepository users, GoodsRepository goods) {
        this.likes = likes;
        this.users = users;
        this.goods = goods;
    }

    @GetMapping
    List<Goods> list(
            @Parameter(description = "MVP용 데모 사용자 ID", example = "demo-user")
            @RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId
    ) {
        return likes.findByUserAccountIdOrderByLikedAtDesc(userId)
                .stream()
                .map(UserGoodsLike::getGoods)
                .toList();
    }

    @PostMapping("/{goodsId}")
    UserGoodsLike like(
            @Parameter(description = "MVP용 데모 사용자 ID", example = "demo-user")
            @RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId,
            @PathVariable("goodsId") String goodsId
    ) {
        return likes.findByUserAccountIdAndGoodsId(userId, goodsId)
                .orElseGet(() -> likes.save(new UserGoodsLike(
                        users.findById(userId).orElseThrow(() -> new EntityNotFoundException("User not found: " + userId)),
                        goods.findById(goodsId).orElseThrow(() -> new EntityNotFoundException("Goods not found: " + goodsId)),
                        Instant.now()
                )));
    }

    @DeleteMapping("/{goodsId}")
    @Transactional
    void unlike(
            @Parameter(description = "MVP용 데모 사용자 ID", example = "demo-user")
            @RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId,
            @PathVariable("goodsId") String goodsId
    ) {
        likes.deleteByUserAccountIdAndGoodsId(userId, goodsId);
    }
}
