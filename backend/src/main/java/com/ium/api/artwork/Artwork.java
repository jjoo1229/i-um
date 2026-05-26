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
    private String summary;
    @ManyToOne(fetch = FetchType.EAGER)
    private Artist artist;
    @ManyToOne(fetch = FetchType.EAGER)
    private Exhibition exhibition;

    protected Artwork() {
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

    public String getSummary() {
        return summary;
    }

    public Artist getArtist() {
        return artist;
    }

    public Exhibition getExhibition() {
        return exhibition;
    }
}
