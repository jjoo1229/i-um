package com.ium.api.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

@Component
public class GmsGeminiClient {
    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String model;

    public GmsGeminiClient(
            RestClient.Builder restClientBuilder,
            ObjectMapper objectMapper,
            @Value("${app.ai.gms.base-url:https://gms.ssafy.io/gmsapi/generativelanguage.googleapis.com}") String baseUrl,
            @Value("${app.ai.gms.api-key:${GMS_KEY:}}") String apiKey,
            @Value("${app.ai.gms.model:gemini-3.5-flash}") String model
    ) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.model = model;
    }

    public boolean isConfigured() {
        return StringUtils.hasText(apiKey);
    }

    public String generate(String prompt) {
        return generate(null, prompt);
    }

    public String generate(String systemInstruction, String prompt) {
        return generate(systemInstruction, prompt, null);
    }

    public List<String> generateStringArray(String systemInstruction, String prompt) {
        String response = generate(
                systemInstruction,
                prompt,
                Map.of(
                        "responseMimeType", "application/json",
                        "responseSchema", Map.of(
                                "type", "ARRAY",
                                "items", Map.of("type", "STRING")
                        )
                )
        );
        try {
            return objectMapper.readValue(response, new TypeReference<>() {
            });
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Gemini returned invalid JSON array: " + response, exception);
        }
    }

    private String generate(String systemInstruction, String prompt, Map<String, Object> generationConfig) {
        if (!isConfigured()) {
            throw new IllegalStateException("GMS_KEY is not configured.");
        }

        Map<String, Object> body = new LinkedHashMap<>();
        if (StringUtils.hasText(systemInstruction)) {
            body.put("systemInstruction", Map.of(
                    "parts", List.of(Map.of("text", systemInstruction))
            ));
        }
        body.put("contents", List.of(Map.of(
                "role", "user",
                "parts", List.of(Map.of("text", prompt))
        )));
        if (generationConfig != null && !generationConfig.isEmpty()) {
            body.put("generationConfig", generationConfig);
        }

        GeminiResponse response = restClient.post()
                .uri("/v1beta/models/{model}:generateContent", model)
                .contentType(MediaType.APPLICATION_JSON)
                .header("x-goog-api-key", apiKey)
                .body(body)
                .retrieve()
                .body(GeminiResponse.class);

        if (response == null || response.candidates() == null || response.candidates().isEmpty()) {
            throw new IllegalStateException("Gemini returned an empty response.");
        }
        Candidate candidate = response.candidates().getFirst();
        if (candidate.content() == null || candidate.content().parts() == null) {
            throw new IllegalStateException("Gemini response has no content.");
        }
        return candidate.content().parts().stream()
                .map(Part::text)
                .filter(StringUtils::hasText)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Gemini response has no text."));
    }

    record GeminiResponse(List<Candidate> candidates) {
    }

    record Candidate(Content content) {
    }

    record Content(List<Part> parts) {
    }

    record Part(String text) {
    }
}
