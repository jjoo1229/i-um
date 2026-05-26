package com.ium.api.exhibition;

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

    protected Exhibition() {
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
}
