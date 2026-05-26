package com.ium.api.cart;

import com.ium.api.goods.GoodsRepository;
import com.ium.api.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartItemRepository cartItems;
    private final UserRepository users;
    private final GoodsRepository goods;

    public CartController(CartItemRepository cartItems, UserRepository users, GoodsRepository goods) {
        this.cartItems = cartItems;
        this.users = users;
        this.goods = goods;
    }

    @GetMapping
    List<CartItem> list(@RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId) {
        return cartItems.findByUserAccountIdOrderByIdDesc(userId);
    }

    @PostMapping("/items")
    CartItem add(
            @RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId,
            @Valid @RequestBody AddCartItemRequest request
    ) {
        return cartItems.findByUserAccountIdAndGoodsId(userId, request.goodsId())
                .map(existing -> {
                    existing.increase(request.quantity());
                    return cartItems.save(existing);
                })
                .orElseGet(() -> cartItems.save(new CartItem(
                        users.findById(userId).orElseThrow(() -> new EntityNotFoundException("User not found: " + userId)),
                        goods.findById(request.goodsId()).orElseThrow(() -> new EntityNotFoundException("Goods not found: " + request.goodsId())),
                        request.quantity()
                )));
    }

    @PatchMapping("/items/{itemId}")
    CartItem update(@PathVariable Long itemId, @Valid @RequestBody UpdateCartItemRequest request) {
        CartItem item = cartItems.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Cart item not found: " + itemId));
        item.updateQuantity(request.quantity());
        return cartItems.save(item);
    }

    @DeleteMapping("/items/{itemId}")
    void delete(@PathVariable Long itemId) {
        cartItems.deleteById(itemId);
    }

    record AddCartItemRequest(@NotBlank String goodsId, @Min(1) int quantity) {
    }

    record UpdateCartItemRequest(@Min(1) int quantity) {
    }
}
