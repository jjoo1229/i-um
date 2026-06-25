package com.ium.api.artwork;

import com.ium.api.exhibition.Exhibition;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Artwork {
    @Id
    private String id;
    private String title;
    private String yearLabel;
    private String material;
    private String imageUrl;
    private String localImageUrl;
    private String thumbnailUrl;
    private String summary;
    private String source;
    private String externalId;
    private String sourceUrl;
    private String sizing;
    private String englishTitle;
    private String hanjaTitle;
    private String period;
    private String materialDetail;
    private String category;
    private String excavationPlace;
    private String originalMetadata;
    @ManyToOne(fetch = FetchType.EAGER)
    private Artist artist;
    @ManyToOne(fetch = FetchType.EAGER)
    private Exhibition exhibition;

    protected Artwork() {
    }

    public Artwork(
            String id,
            String title,
            String yearLabel,
            String material,
            String imageUrl,
            String summary,
            Artist artist,
            Exhibition exhibition,
            String source,
            String externalId,
            String sourceUrl,
            String sizing,
            String englishTitle,
            String hanjaTitle,
            String period,
            String materialDetail,
            String category,
            String excavationPlace,
            String originalMetadata
    ) {
        this.id = id;
        this.title = title;
        this.yearLabel = yearLabel;
        this.material = material;
        this.imageUrl = imageUrl;
        this.summary = summary;
        this.artist = artist;
        this.exhibition = exhibition;
        this.source = source;
        this.externalId = externalId;
        this.sourceUrl = sourceUrl;
        this.sizing = sizing;
        this.englishTitle = englishTitle;
        this.hanjaTitle = hanjaTitle;
        this.period = period;
        this.materialDetail = materialDetail;
        this.category = category;
        this.excavationPlace = excavationPlace;
        this.originalMetadata = originalMetadata;
    }

    public void updateImportedData(
            String title,
            String yearLabel,
            String material,
            String imageUrl,
            String summary,
            Artist artist,
            Exhibition exhibition,
            String sourceUrl,
            String sizing,
            String englishTitle,
            String hanjaTitle,
            String period,
            String materialDetail,
            String category,
            String excavationPlace,
            String originalMetadata
    ) {
        this.title = title;
        this.yearLabel = yearLabel;
        this.material = material;
        this.imageUrl = imageUrl;
        this.summary = summary;
        this.artist = artist;
        this.exhibition = exhibition;
        this.sourceUrl = sourceUrl;
        this.sizing = sizing;
        this.englishTitle = englishTitle;
        this.hanjaTitle = hanjaTitle;
        this.period = period;
        this.materialDetail = materialDetail;
        this.category = category;
        this.excavationPlace = excavationPlace;
        this.originalMetadata = originalMetadata;
    }

    public void updateVisitorMetadata(
            String material,
            String imageUrl,
            String sizing,
            String englishTitle,
            String hanjaTitle,
            String period,
            String materialDetail,
            String category,
            String excavationPlace
    ) {
        this.material = material;
        this.imageUrl = imageUrl;
        this.sizing = sizing;
        this.englishTitle = englishTitle;
        this.hanjaTitle = hanjaTitle;
        this.period = period;
        this.materialDetail = materialDetail;
        this.category = category;
        this.excavationPlace = excavationPlace;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getYearLabel() {
        return yearLabel;
    }

    public String getMaterial() {
        return material;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getLocalImageUrl() {
        return localImageUrl;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void updateCachedImages(String localImageUrl, String thumbnailUrl) {
        this.localImageUrl = localImageUrl;
        this.thumbnailUrl = thumbnailUrl;
    }

    public String getSummary() {
        return summary;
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

    public String getSizing() {
        return sizing;
    }

    public String getEnglishTitle() {
        return englishTitle;
    }

    public String getHanjaTitle() {
        return hanjaTitle;
    }

    public String getPeriod() {
        return period;
    }

    public String getMaterialDetail() {
        return materialDetail;
    }

    public String getCategory() {
        return category;
    }

    public String getExcavationPlace() {
        return excavationPlace;
    }

    public String getOriginalMetadata() {
        return originalMetadata;
    }

    public Artist getArtist() {
        return artist;
    }

    public Exhibition getExhibition() {
        return exhibition;
    }
}
