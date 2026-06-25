package com.ium.api.order;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    List<PurchaseOrder> findByUserAccountIdOrderByOrderedAtDesc(String userId);
    Optional<PurchaseOrder> findByOrderNumber(String orderNumber);
}
