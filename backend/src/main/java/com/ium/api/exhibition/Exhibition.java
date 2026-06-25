package com.ium.api.exhibition;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.LocalDate;

@Entity
public class Exhibition {
    @Id
    private String id;
    private String title;
    private String venue;
    private LocalDate startsOn;
    private LocalDate endsOn;
    private boolean current;
    private String type;
    private String status;
    @Column(columnDefinition = "text")
    private String subtitle;
    @Column(columnDefinition = "text")
    private String description;
    @Column(columnDefinition = "text")
    private String heroImageUrl;
    private String source;
    @Column(columnDefinition = "text")
    private String sourceUrl;
    private String externalId;
    private int displayOrder;

    protected Exhibition() {
    }

    public Exhibition(String id, String title, String venue, LocalDate startsOn, LocalDate endsOn, boolean current) {
        this(id, title, venue, startsOn, endsOn, current, "SPECIAL", current ? "CURRENT" : "PAST", null, null, null, null, null, null, 0);
    }

    public Exhibition(
            String id,
            String title,
            String venue,
            LocalDate startsOn,
            LocalDate endsOn,
            boolean current,
            String type,
            String status,
            String subtitle,
            String description,
            String heroImageUrl,
            String source,
            String sourceUrl,
            String externalId,
            int displayOrder
    ) {
        this.id = id;
        update(title, venue, startsOn, endsOn, current, type, status, subtitle, description, heroImageUrl, source, sourceUrl, externalId, displayOrder);
    }

    public void update(
            String title,
            String venue,
            LocalDate startsOn,
            LocalDate endsOn,
            boolean current,
            String type,
            String status,
            String subtitle,
            String description,
            String heroImageUrl,
            String source,
            String sourceUrl,
            String externalId,
            int displayOrder
    ) {
        this.title = title;
        this.venue = venue;
        this.startsOn = startsOn;
        this.endsOn = endsOn;
        this.current = current;
        this.type = type;
        this.status = status;
        this.subtitle = subtitle;
        this.description = description;
        this.heroImageUrl = heroImageUrl;
        this.source = source;
        this.sourceUrl = sourceUrl;
        this.externalId = externalId;
        this.displayOrder = displayOrder;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getVenue() {
        return venue;
    }

    public LocalDate getStartsOn() {
        return startsOn;
    }

    public LocalDate getEndsOn() {
        return endsOn;
    }

    public boolean isCurrent() {
        return current;
    }

    public String getType() {
        return type;
    }

    public String getStatus() {
        return status;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public String getDescription() {
        return description;
    }

    public String getHeroImageUrl() {
        return heroImageUrl;
    }

    public String getSource() {
        return source;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public String getExternalId() {
        return externalId;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }
}