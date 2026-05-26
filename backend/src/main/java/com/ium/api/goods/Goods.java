package com.ium.api.goods;

import com.ium.api.artwork.Artwork;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Goods {
    @Id
    private String id;
    private String name;
    private int price;
    private String imageUrl;
    private String recommendationReason;
    @ManyToOne(fetch = FetchType.EAGER)
    private Artwork artwork;

    protected Goods() {
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getRecommendationReason() {
        return recommendationReason;
    }

    public Artwork getArtwork() {
        return artwork;
    }
}
