package com.ium.api.order;

import com.ium.api.user.UserAccount;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class PurchaseOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String orderNumber;
    @ManyToOne(fetch = FetchType.EAGER)
    private UserAccount userAccount;
    private String method;
    private String customerName;
    private String phone;
    private String pickupShopName;
    private String address;
    private String deliveryRequest;
    private String paymentMethod;
    private int totalAmount;
    private String status;
    private OffsetDateTime orderedAt;
    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseOrderItem> items = new ArrayList<>();

    protected PurchaseOrder() {
    }

    public PurchaseOrder(
            String orderNumber,
            UserAccount userAccount,
            String method,
            String customerName,
            String phone,
            String pickupShopName,
            String address,
            String deliveryRequest,
            String paymentMethod,
            int totalAmount
    ) {
        this.orderNumber = orderNumber;
        this.userAccount = userAccount;
        this.method = method;
        this.customerName = customerName;
        this.phone = phone;
        this.pickupShopName = pickupShopName;
        this.address = address;
        this.deliveryRequest = deliveryRequest;
        this.paymentMethod = paymentMethod;
        this.totalAmount = totalAmount;
        this.status = "PRODUCT_PREPARING";
        this.orderedAt = OffsetDateTime.now();
    }

    public void addItem(PurchaseOrderItem item) {
        items.add(item);
    }

    public Long getId() {
        return id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public UserAccount getUserAccount() {
        return userAccount;
    }

    public String getMethod() {
        return method;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getPhone() {
        return phone;
    }

    public String getPickupShopName() {
        return pickupShopName;
    }

    public String getAddress() {
        return address;
    }

    public String getDeliveryRequest() {
        return deliveryRequest;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public int getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public OffsetDateTime getOrderedAt() {
        return orderedAt;
    }

    public List<PurchaseOrderItem> getItems() {
        return items;
    }
}
