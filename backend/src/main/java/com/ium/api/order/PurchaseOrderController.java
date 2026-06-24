package com.ium.api.order;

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
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "주문", description = "주문 저장 및 조회 API")
public class PurchaseOrderController {
    private final PurchaseOrderRepository orders;
    private final UserRepository users;
    private final GoodsRepository goods;

    public PurchaseOrderController(PurchaseOrderRepository orders, UserRepository users, GoodsRepository goods) {
        this.orders = orders;
        this.users = users;
        this.goods = goods;
    }

    @GetMapping
    @Operation(summary = "주문 내역 조회", description = "사용자의 주문 내역을 최신순으로 조회합니다.")
    List<PurchaseOrder> list(
            @Parameter(description = "MVP 데모 사용자 ID", example = "demo-user")
            @RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId
    ) {
        return orders.findByUserAccountIdOrderByOrderedAtDesc(userId);
    }

    @PostMapping
    @Operation(summary = "주문 저장", description = "결제 완료 후 주문 내역을 저장합니다.")
    PurchaseOrder create(
            @Parameter(description = "MVP 데모 사용자 ID", example = "demo-user")
            @RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId,
            @Valid @RequestBody CreateOrderRequest request
    ) {
        return orders.findByOrderNumber(request.orderNumber())
                .orElseGet(() -> {
                    PurchaseOrder order = new PurchaseOrder(
                            request.orderNumber(),
                            users.findById(userId).orElseThrow(() -> new EntityNotFoundException("User not found: " + userId)),
                            request.method(),
                            request.customerName(),
                            request.phone(),
                            request.pickupShopName(),
                            request.address(),
                            request.deliveryRequest(),
                            request.paymentMethod(),
                            request.totalAmount()
                    );
                    request.items().forEach(item -> order.addItem(new PurchaseOrderItem(
                            order,
                            goods.findById(item.goodsId()).orElseThrow(() -> new EntityNotFoundException("Goods not found: " + item.goodsId())),
                            item.quantity(),
                            item.unitPrice()
                    )));
                    return orders.save(order);
                });
    }

    record CreateOrderRequest(
            @Schema(description = "주문번호", example = "207384449")
            @NotBlank String orderNumber,
            @Schema(description = "주문 방식", example = "Pickup")
            @NotBlank String method,
            @Schema(description = "주문자명", example = "홍길동")
            @NotBlank String customerName,
            @Schema(description = "휴대폰 번호", example = "01011112222")
            String phone,
            @Schema(description = "픽업 상품관명", example = "국립중앙박물관 상품관 1")
            String pickupShopName,
            @Schema(description = "배송지")
            String address,
            @Schema(description = "배송 요청사항", example = "문 앞에 놓아주세요")
            String deliveryRequest,
            @Schema(description = "결제수단", example = "토스페이먼츠")
            @NotBlank String paymentMethod,
            @Schema(description = "총 결제 금액", example = "45000")
            @Min(0) int totalAmount,
            @NotEmpty List<CreateOrderItemRequest> items
    ) {
    }

    record CreateOrderItemRequest(
            @Schema(description = "상품 ID", example = "monet-scarf")
            @NotBlank String goodsId,
            @Schema(description = "수량", example = "2")
            @Min(1) int quantity,
            @Schema(description = "상품 단가", example = "15000")
            @Min(0) int unitPrice
    ) {
    }
}
