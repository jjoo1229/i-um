package com.ium.api.cart;

import com.ium.api.goods.GoodsRepository;
import com.ium.api.user.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
@Tag(name = "장바구니", description = "사용자 장바구니 조회, 담기, 수량 변경, 삭제 API")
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
    @Operation(summary = "장바구니 조회", description = "MVP용 사용자 헤더 기준으로 장바구니 항목을 최신순으로 조회합니다.")
    List<CartItem> list(
            @Parameter(description = "MVP용 데모 사용자 ID", example = "demo-user")
            @RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId,
            @RequestParam(name = "method", required = false) String method
    ) {
        if (method == null || method.isBlank()) {
            return cartItems.findByUserAccountIdOrderByIdDesc(userId);
        }
        return cartItems.findByUserAccountIdAndDeliveryMethodOrderByIdDesc(userId, normalizeMethod(method));
    }

    @PostMapping("/items")
    @Operation(summary = "장바구니 담기", description = "굿즈를 장바구니에 담습니다. 이미 담긴 굿즈면 기존 수량을 증가시킵니다.")
    CartItem add(
            @Parameter(description = "MVP용 데모 사용자 ID", example = "demo-user")
            @RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId,
            @Valid @RequestBody AddCartItemRequest request
    ) {
        String method = normalizeMethod(request.method());
        return cartItems.findByUserAccountIdAndGoodsIdAndDeliveryMethod(userId, request.goodsId(), method)
                .map(existing -> {
                    existing.increase(request.quantity());
                    return cartItems.save(existing);
                })
                .orElseGet(() -> cartItems.save(new CartItem(
                        users.findById(userId).orElseThrow(() -> new EntityNotFoundException("User not found: " + userId)),
                        goods.findById(request.goodsId()).orElseThrow(() -> new EntityNotFoundException("Goods not found: " + request.goodsId())),
                        request.quantity(),
                        method
                )));
    }

    @PatchMapping("/items/{itemId}")
    @Operation(summary = "장바구니 수량 변경", description = "장바구니 항목 ID 기준으로 구매 수량을 변경합니다.")
    CartItem update(
            @Parameter(description = "장바구니 항목 ID", example = "1") @PathVariable("itemId") Long itemId,
            @Valid @RequestBody UpdateCartItemRequest request
    ) {
        CartItem item = cartItems.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Cart item not found: " + itemId));
        item.updateQuantity(request.quantity());
        return cartItems.save(item);
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "장바구니 항목 삭제", description = "장바구니 항목 ID 기준으로 항목을 삭제합니다.")
    void delete(@Parameter(description = "삭제할 장바구니 항목 ID", example = "1") @PathVariable("itemId") Long itemId) {
        cartItems.deleteById(itemId);
    }

    record AddCartItemRequest(
            @Schema(description = "담을 굿즈 ID", example = "monet-scarf")
            @NotBlank String goodsId,
            @Schema(description = "담을 수량", example = "1")
            @Min(1) int quantity,
            @Schema(description = "장바구니 방식", example = "Pickup")
            String method
    ) {
    }

    record UpdateCartItemRequest(
            @Schema(description = "변경할 수량", example = "2")
            @Min(1) int quantity
    ) {
    }

    private String normalizeMethod(String method) {
        if (method == null || method.isBlank()) {
            return "Pickup";
        }
        return method.equalsIgnoreCase("delivery") ? "Delivery" : "Pickup";
    }
}
