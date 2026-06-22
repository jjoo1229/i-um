package com.ium.api.artwork;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/artworks/{artworkId}/audio-guides")
@Tag(name = "음성 도슨트", description = "사전 생성된 작품별 음성 도슨트 조회 API")
public class ArtworkAudioGuideController {
    private static final String DEFAULT_VOICE = "Sohee";

    private final ArtworkAudioGuideRepository audioGuides;

    public ArtworkAudioGuideController(ArtworkAudioGuideRepository audioGuides) {
        this.audioGuides = audioGuides;
    }

    @GetMapping("/{mode}")
    @Operation(summary = "사전 생성 음성 도슨트 조회", description = "작품 ID와 해설 모드로 저장된 스크립트와 오디오 URL을 조회합니다.")
    ArtworkAudioGuide detail(
            @Parameter(description = "작품 ID") @PathVariable("artworkId") String artworkId,
            @Parameter(description = "해설 모드", example = "EASY") @PathVariable("mode") String mode
    ) {
        return audioGuides.findByArtworkIdAndModeAndVoice(artworkId, mode.toUpperCase(), DEFAULT_VOICE)
                .orElseThrow(() -> new EntityNotFoundException("Audio guide not found: " + artworkId + " " + mode));
    }
}
