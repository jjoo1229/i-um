package com.ium.api.exhibition;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/exhibitions")
public class ExhibitionController {
    private final ExhibitionRepository exhibitions;

    public ExhibitionController(ExhibitionRepository exhibitions) {
        this.exhibitions = exhibitions;
    }

    @GetMapping("/current")
    Exhibition current() {
        return exhibitions.findFirstByCurrentTrue()
                .orElseThrow(() -> new EntityNotFoundException("Current exhibition not found"));
    }

    @GetMapping("/{id}")
    Exhibition detail(@PathVariable String id) {
        return exhibitions.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Exhibition not found: " + id));
    }
}
