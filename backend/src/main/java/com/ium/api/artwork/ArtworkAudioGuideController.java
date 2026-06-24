package com.ium.api.artwork;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/artworks/{artworkId}/audio-guides")
@Tag(name = "Audio guide", description = "Pre-generated artwork audio guide API")
public class ArtworkAudioGuideController {
    private static final String DEFAULT_VOICE = "Sohee";

    private final ArtworkAudioGuideRepository audioGuides;
    private final ObjectMapper objectMapper;

    public ArtworkAudioGuideController(ArtworkAudioGuideRepository audioGuides, ObjectMapper objectMapper) {
        this.audioGuides = audioGuides;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/{mode}")
    @Operation(summary = "Find audio guide", description = "Returns script, audio URL, duration, and optional timeline segments.")
    AudioGuideResponse detail(
            @Parameter(description = "Artwork ID") @PathVariable("artworkId") String artworkId,
            @Parameter(description = "Explanation mode", example = "EASY") @PathVariable("mode") String mode
    ) {
        ArtworkAudioGuide guide = audioGuides.findByArtworkIdAndModeAndVoice(artworkId, mode.toUpperCase(), DEFAULT_VOICE)
                .orElseThrow(() -> new EntityNotFoundException("Audio guide not found: " + artworkId + " " + mode));
        return AudioGuideResponse.from(guide, timeline(artworkId, mode));
    }

    private JsonNode timeline(String artworkId, String mode) {
        Path timelinePath = Path.of(
                "uploads",
                "audio-timelines",
                artworkId + "-" + mode.toLowerCase() + ".timeline.json"
        );
        if (!Files.exists(timelinePath)) {
            return null;
        }
        try {
            return objectMapper.readTree(timelinePath.toFile());
        } catch (IOException exception) {
            return null;
        }
    }

    record AudioGuideResponse(
            Long id,
            String mode,
            String voice,
            String script,
            String audioUrl,
            Integer durationMs,
            JsonNode timeline
    ) {
        static AudioGuideResponse from(ArtworkAudioGuide guide, JsonNode timeline) {
            return new AudioGuideResponse(
                    guide.getId(),
                    guide.getMode(),
                    guide.getVoice(),
                    guide.getScript(),
                    guide.getAudioUrl(),
                    guide.getDurationMs(),
                    timeline
            );
        }
    }
}
