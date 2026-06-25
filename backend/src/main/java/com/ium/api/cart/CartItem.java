package com.ium.api.cart;

import com.ium.api.goods.Goods;
import com.ium.api.user.UserAccount;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.EAGER)
    private UserAccount userAccount;
    @ManyToOne(fetch = FetchType.EAGER)
    private Goods goods;
    private int quantity;
    private String deliveryMethod;

    protected CartItem() {
    }

    public CartItem(UserAccount userAccount, Goods goods, int quantity, String deliveryMethod) {
        this.userAccount = userAccount;
        this.goods = goods;
        this.quantity = quantity;
        this.deliveryMethod = deliveryMethod;
    }

    public Long getId() {
        return id;
    }

    public UserAccount getUserAccount() {
        return userAccount;
    }

    public Goods getGoods() {
        return goods;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getDeliveryMethod() {
        return deliveryMethod;
    }

    public void increase(int amount) {
        this.quantity += amount;
    }

    public void updateQuantity(int quantity) {
        this.quantity = quantity;
    }
}
