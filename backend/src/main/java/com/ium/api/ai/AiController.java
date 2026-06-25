package com.ium.api.ai;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai/artworks/{artworkId}")
@Tag(name = "AI 도슨트", description = "작품 기반 AI 해설, Q&A, 굿즈 추천 문구 생성 API")
public class AiController {
    private final AiDocentService aiDocent;

    public AiController(AiDocentService aiDocent) {
        this.aiDocent = aiDocent;
    }

    @PostMapping("/explanations")
    @Operation(summary = "AI 작품 해설 생성/조회", description = "작품 정보와 요청 모드에 맞춰 도슨트 해설을 생성합니다. FOREIGN 모드는 영어로 생성하며, 같은 작품과 모드는 최근 생성 결과를 재사용합니다.")
    AiExplanation explain(
            @Parameter(description = "해설을 생성할 작품 ID", example = "water-lilies") @PathVariable("artworkId") String artworkId,
            @Valid @RequestBody ExplanationRequest request
    ) {
        return aiDocent.explain(artworkId, request.mode());
    }

    @PostMapping("/chat")
    @Operation(summary = "AI 작품 Q&A", description = "작품 맥락을 기준으로 관람객 질문에 답변합니다.")
    AiDocentService.ChatResponse chat(
            @Parameter(description = "질문 대상 작품 ID", example = "water-lilies") @PathVariable("artworkId") String artworkId,
            @Valid @RequestBody ChatRequest request
    ) {
        return aiDocent.chat(artworkId, request.question(), request.mode());
    }

    @PostMapping("/suggested-questions")
    @Operation(summary = "AI 추천 질문 생성/조회", description = "저장된 추천 질문을 우선 조회하고, 없으면 작품 정보와 해설 모드에 맞춰 생성한 뒤 저장합니다.")
    AiDocentService.SuggestedQuestionsResponse suggestedQuestions(
            @Parameter(description = "추천 질문을 생성할 작품 ID", example = "water-lilies") @PathVariable("artworkId") String artworkId,
            @Valid @RequestBody SuggestedQuestionsRequest request
    ) {
        return aiDocent.suggestedQuestions(artworkId, request.mode());
    }

    @PostMapping("/prepare")
    @Operation(summary = "AI 해설/추천 질문 사전 생성", description = "작품별 모드 해설과 추천 질문을 DB에 미리 생성합니다. force=true이면 기존 저장 결과를 삭제하고 다시 생성합니다.")
    AiDocentService.PrepareResponse prepare(
            @Parameter(description = "사전 생성 대상 작품 ID", example = "water-lilies") @PathVariable("artworkId") String artworkId,
            @RequestBody(required = false) PrepareRequest request
    ) {
        List<String> modes = request == null ? null : request.modes();
        boolean force = request != null && request.force();
        return aiDocent.prepare(artworkId, modes, force);
    }

    @PostMapping("/goods-recommendations")
    @Operation(summary = "AI 굿즈 추천 문구 생성", description = "작품과 연결된 굿즈를 추천할 때 사용할 짧은 도슨트식 설명 문구를 생성합니다.")
    AiDocentService.RecommendationResponse recommendGoods(
            @Parameter(description = "추천 문구를 생성할 작품 ID", example = "water-lilies") @PathVariable("artworkId") String artworkId
    ) {
        return aiDocent.recommendGoods(artworkId);
    }

    record ExplanationRequest(
            @Schema(description = "해설 모드. EASY, EXPERT, KIDS, FOREIGN 중 하나를 사용합니다.", example = "EASY")
            @NotBlank String mode
    ) {
    }

    record ChatRequest(
            @Schema(description = "관람객 질문", example = "왜 하늘이 보이지 않나요?")
            @NotBlank String question,
            @Schema(description = "해설 모드. FOREIGN이면 영어로 답변합니다.", example = "EASY")
            String mode
    ) {
    }

    record SuggestedQuestionsRequest(
            @Schema(description = "해설 모드. EASY, EXPERT, KIDS, FOREIGN 중 하나를 사용합니다.", example = "EASY")
            @NotBlank String mode
    ) {
    }

    record PrepareRequest(
            @Schema(description = "사전 생성할 모드 목록. 비우면 EASY, EXPERT, KIDS, FOREIGN 전체를 생성합니다.")
            List<String> modes,
            @Schema(description = "true이면 기존 저장 결과를 삭제하고 다시 생성합니다.", example = "false")
            boolean force
    ) {
    }
}
