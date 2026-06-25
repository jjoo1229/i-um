package com.ium.api.goods;

import com.ium.api.user.UserAccount;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.Instant;

@Entity
public class UserGoodsLike {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.EAGER)
    private UserAccount userAccount;
    @ManyToOne(fetch = FetchType.EAGER)
    private Goods goods;
    private Instant likedAt;

    protected UserGoodsLike() {
    }

    public UserGoodsLike(UserAccount userAccount, Goods goods, Instant likedAt) {
        this.userAccount = userAccount;
        this.goods = goods;
        this.likedAt = likedAt;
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

    public Instant getLikedAt() {
        return likedAt;
    }
}
