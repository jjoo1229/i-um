package com.ium.api.goods;

import com.ium.api.artwork.Artwork;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.OffsetDateTime;

@Entity
public class Goods {
    @Id
    private String id;
    private String name;
    private int price;
    private String imageUrl;
    private String recommendationReason;
    private String source;
    private String externalId;
    private String sourceUrl;
    private String category;
    private String description;
    private boolean soldOut;
    private OffsetDateTime importedAt;
    @ManyToOne(fetch = FetchType.EAGER)
    private Artwork artwork;

    protected Goods() {
    }

    public Goods(
            String id,
            String name,
            int price,
            String imageUrl,
            String recommendationReason,
            Artwork artwork,
            String source,
            String externalId,
            String sourceUrl,
            String category,
            String description,
            boolean soldOut,
            OffsetDateTime importedAt
    ) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.imageUrl = imageUrl;
        this.recommendationReason = recommendationReason;
        this.artwork = artwork;
        this.source = source;
        this.externalId = externalId;
        this.sourceUrl = sourceUrl;
        this.category = category;
        this.description = description;
        this.soldOut = soldOut;
        this.importedAt = importedAt;
    }

    public void updateImportedData(
            String name,
            int price,
            String imageUrl,
            String recommendationReason,
            Artwork artwork,
            String sourceUrl,
            String category,
            String description,
            boolean soldOut,
            OffsetDateTime importedAt
    ) {
        this.name = name;
        this.price = price;
        this.imageUrl = imageUrl;
        this.recommendationReason = recommendationReason;
        this.artwork = artwork;
        this.sourceUrl = sourceUrl;
        this.category = category;
        this.description = description;
        this.soldOut = soldOut;
        this.importedAt = importedAt;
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

    public String getSource() {
        return source;
    }

    public String getExternalId() {
        return externalId;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public boolean isSoldOut() {
        return soldOut;
    }

    public OffsetDateTime getImportedAt() {
        return importedAt;
    }

    public Artwork getArtwork() {
        return artwork;
    }
}
