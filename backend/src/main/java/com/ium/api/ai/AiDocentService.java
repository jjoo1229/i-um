package com.ium.api.ai;

import com.ium.api.artwork.Artwork;
import com.ium.api.artwork.ArtworkRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.Instant;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AiDocentService {
    private final ArtworkRepository artworks;
    private final AiExplanationRepository explanations;
    private final ApplicationContext applicationContext;
    private final boolean chatClientEnabled;
    private final ChatClient chatClient;

    public AiDocentService(
            ArtworkRepository artworks,
            AiExplanationRepository explanations,
            ApplicationContext applicationContext,
            @Value("${spring.ai.chat.client.enabled:false}") boolean chatClientEnabled
    ) {
        this.artworks = artworks;
        this.explanations = explanations;
        this.applicationContext = applicationContext;
        this.chatClientEnabled = chatClientEnabled;
        this.chatClient = null;
    }

    @Transactional
    public AiExplanation explain(String artworkId, String mode) {
        return explanations.findFirstByArtworkIdAndModeOrderByGeneratedAtDesc(artworkId, mode)
                .orElseGet(() -> {
                    Artwork artwork = artwork(artworkId);
                    String content = generate("""
                            You are I-um, a calm Korean museum docent.
                            Create a concise artwork explanation in Korean.
                            Mode: %s
                            Artwork: %s, artist: %s, year: %s, material: %s
                            Size: %s
                            Summary: %s
                            Source URL: %s
                            """.formatted(mode, artwork.getTitle(), artwork.getArtist().getName(), artwork.getYearLabel(), artwork.getMaterial(), artwork.getSizing(), artwork.getSummary(), artwork.getSourceUrl()));
                    return explanations.save(new AiExplanation(artwork, mode, content, Instant.now()));
                });
    }

    public ChatResponse chat(String artworkId, String question) {
        Artwork artwork = artwork(artworkId);
        String answer = generate("""
                You are I-um, a Korean museum AI Q&A docent.
                Answer based only on this artwork context. Be specific and helpful.
                Artwork: %s, artist: %s, year: %s, material: %s
                Size: %s
                Summary: %s
                Visitor question: %s
                """.formatted(artwork.getTitle(), artwork.getArtist().getName(), artwork.getYearLabel(), artwork.getMaterial(), artwork.getSizing(), artwork.getSummary(), question));
        return new ChatResponse(answer);
    }

    public RecommendationResponse recommendGoods(String artworkId) {
        Artwork artwork = artwork(artworkId);
        String rationale = generate("""
                Explain in Korean why artwork-linked museum goods can be recommended.
                Keep it short and museum-like, not commercial.
                Artwork: %s by %s
                Summary: %s
                """.formatted(artwork.getTitle(), artwork.getArtist().getName(), artwork.getSummary()));
        return new RecommendationResponse(rationale);
    }

    private Artwork artwork(String artworkId) {
        return artworks.findById(artworkId)
                .orElseThrow(() -> new EntityNotFoundException("Artwork not found: " + artworkId));
    }

    private String generate(String prompt) {
        ChatClient client = chatClient != null ? chatClient : buildChatClient();
        if (client == null) {
            return "AI 응답을 생성하려면 GEMINI_API_KEY를 설정하고 Spring AI Gemini 설정을 활성화하세요.";
        }
        return client.prompt().user(prompt).call().content();
    }

    private ChatClient buildChatClient() {
        if (!chatClientEnabled) {
            return null;
        }
        try {
            return applicationContext.getBean(ChatClient.Builder.class).build();
        } catch (BeansException | IllegalStateException exception) {
            return null;
        }
    }

    public record ChatResponse(String answer) {
    }

    public record RecommendationResponse(String rationale) {
    }
}
