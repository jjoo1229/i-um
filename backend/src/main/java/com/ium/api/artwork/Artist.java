package com.ium.api.artwork;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Artist {
    @Id
    private String id;
    private String name;
    private String birthDeath;

    protected Artist() {
    }

    public Artist(String id, String name, String birthDeath) {
        this.id = id;
        this.name = name;
        this.birthDeath = birthDeath;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBirthDeath() {
        return birthDeath;
    }
}
