package com.ium.api.exhibition;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class ExhibitionSection {
    @Id
    private String id;
    @ManyToOne(fetch = FetchType.EAGER)
    private Exhibition exhibition;
    @ManyToOne(fetch = FetchType.EAGER)
    private ExhibitionSection parent;
    private String title;
    private String description;
    private String floorLabel;
    private String venue;
    private String imageUrl;
    private String sourceUrl;
    private int displayOrder;

    protected ExhibitionSection() {
    }

    public ExhibitionSection(
            String id,
            Exhibition exhibition,
            ExhibitionSection parent,
            String title,
            String description,
            String floorLabel,
            String venue,
            String imageUrl,
            String sourceUrl,
            int displayOrder
    ) {
        this.id = id;
        this.exhibition = exhibition;
        this.parent = parent;
        this.title = title;
        this.description = description;
        this.floorLabel = floorLabel;
        this.venue = venue;
        this.imageUrl = imageUrl;
        this.sourceUrl = sourceUrl;
        this.displayOrder = displayOrder;
    }

    public void update(
            Exhibition exhibition,
            ExhibitionSection parent,
            String title,
            String description,
            String floorLabel,
            String venue,
            String imageUrl,
            String sourceUrl,
            int displayOrder
    ) {
        this.exhibition = exhibition;
        this.parent = parent;
        this.title = title;
        this.description = description;
        this.floorLabel = floorLabel;
        this.venue = venue;
        this.imageUrl = imageUrl;
        this.sourceUrl = sourceUrl;
        this.displayOrder = displayOrder;
    }

    public String getId() {
        return id;
    }

    public Exhibition getExhibition() {
        return exhibition;
    }

    public ExhibitionSection getParent() {
        return parent;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getFloorLabel() {
        return floorLabel;
    }

    public String getVenue() {
        return venue;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }
}
