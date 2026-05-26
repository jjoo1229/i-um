package com.ium.api.ai;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai/artworks/{artworkId}")
public class AiController {
    private final AiDocentService aiDocent;

    public AiController(AiDocentService aiDocent) {
        this.aiDocent = aiDocent;
    }

    @PostMapping("/explanations")
    AiExplanation explain(@PathVariable String artworkId, @Valid @RequestBody ExplanationRequest request) {
        return aiDocent.explain(artworkId, request.mode());
    }

    @PostMapping("/chat")
    AiDocentService.ChatResponse chat(@PathVariable String artworkId, @Valid @RequestBody ChatRequest request) {
        return aiDocent.chat(artworkId, request.question());
    }

    @PostMapping("/goods-recommendations")
    AiDocentService.RecommendationResponse recommendGoods(@PathVariable String artworkId) {
        return aiDocent.recommendGoods(artworkId);
    }

    record ExplanationRequest(@NotBlank String mode) {
    }

    record ChatRequest(@NotBlank String question) {
    }
}
