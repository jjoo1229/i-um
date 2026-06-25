package com.ium.api.ai;

import com.ium.api.artwork.Artwork;
import com.ium.api.artwork.ArtworkRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class AiDocentService {
    private static final List<String> DEFAULT_PREPARE_MODES = List.of("EASY", "EXPERT", "KIDS", "FOREIGN");

    private final ArtworkRepository artworks;
    private final AiExplanationRepository explanations;
    private final AiSuggestedQuestionRepository suggestedQuestions;
    private final GmsGeminiClient geminiClient;
    private final TransactionTemplate transactionTemplate;

    public AiDocentService(
            ArtworkRepository artworks,
            AiExplanationRepository explanations,
            AiSuggestedQuestionRepository suggestedQuestions,
            GmsGeminiClient geminiClient,
            PlatformTransactionManager transactionManager
    ) {
        this.artworks = artworks;
        this.explanations = explanations;
        this.suggestedQuestions = suggestedQuestions;
        this.geminiClient = geminiClient;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    public AiExplanation explain(String artworkId, String mode) {
        return explanations.findFirstByArtworkIdAndModeOrderByGeneratedAtDesc(artworkId, mode)
                .orElseGet(() -> {
                    Artwork artwork = artwork(artworkId);
                    String content = geminiClient.generate(
                            docentSystemInstruction(mode),
                            explainUserPrompt(artwork, mode)
                    );
                    return saveExplanation(artwork, mode, content);
                });
    }

    public ChatResponse chat(String artworkId, String question, String mode) {
        Artwork artwork = artwork(artworkId);
        String answer = geminiClient.generate(
                qaSystemInstruction(mode),
                chatUserPrompt(artwork, question)
        );
        return new ChatResponse(answer);
    }

    public SuggestedQuestionsResponse suggestedQuestions(String artworkId, String mode) {
        List<String> existing = suggestedQuestions.findByArtworkIdAndModeOrderByDisplayOrderAsc(artworkId, mode).stream()
                .map(AiSuggestedQuestion::getQuestion)
                .toList();
        if (!existing.isEmpty()) {
            return new SuggestedQuestionsResponse(existing);
        }

        Artwork artwork = artwork(artworkId);
        List<String> questions = geminiClient.generateStringArray(
                questionSystemInstruction(mode),
                questionUserPrompt(artwork)
        ).stream()
                .map(String::trim)
                .filter(question -> !question.isBlank())
                .distinct()
                .limit(3)
                .toList();
        saveSuggestedQuestions(artwork, mode, questions);
        return new SuggestedQuestionsResponse(questions);
    }

    public PrepareResponse prepare(String artworkId, List<String> requestedModes, boolean force) {
        List<String> modes = normalizeModes(requestedModes);
        List<PreparedMode> preparedModes = modes.stream()
                .map(mode -> {
                    if (force) {
                        deletePreparedContent(artworkId, mode);
                    }
                    AiExplanation explanation = explain(artworkId, mode);
                    SuggestedQuestionsResponse questions = suggestedQuestions(artworkId, mode);
                    return new PreparedMode(mode, explanation.getId(), questions.questions().size());
                })
                .toList();
        return new PrepareResponse(artworkId, preparedModes);
    }

    public RecommendationResponse recommendGoods(String artworkId) {
        Artwork artwork = artwork(artworkId);
        String rationale = geminiClient.generate(
                "You are a concise museum shop docent. Answer in Korean. Keep the tone museum-like, not commercial.",
                String.join("\n",
                        "Explain why artwork-linked museum goods can be recommended.",
                        "Artwork: " + artwork.getTitle(),
                        "Artist/creator: " + artwork.getArtist().getName(),
                        "Summary: " + artwork.getSummary()
                )
        );
        return new RecommendationResponse(rationale);
    }

    private AiExplanation saveExplanation(Artwork artwork, String mode, String content) {
        return transactionTemplate.execute(status ->
                explanations.save(new AiExplanation(artwork, mode, content, Instant.now()))
        );
    }

    private void saveSuggestedQuestions(Artwork artwork, String mode, List<String> questions) {
        transactionTemplate.executeWithoutResult(status -> {
            suggestedQuestions.deleteByArtworkIdAndMode(artwork.getId(), mode);
            Instant generatedAt = Instant.now();
            for (int index = 0; index < questions.size(); index++) {
                suggestedQuestions.save(new AiSuggestedQuestion(artwork, mode, index + 1, questions.get(index), generatedAt));
            }
        });
    }

    private void deletePreparedContent(String artworkId, String mode) {
        transactionTemplate.executeWithoutResult(status -> {
            explanations.deleteByArtworkIdAndMode(artworkId, mode);
            suggestedQuestions.deleteByArtworkIdAndMode(artworkId, mode);
        });
    }

    private List<String> normalizeModes(List<String> requestedModes) {
        if (requestedModes == null || requestedModes.isEmpty()) {
            return DEFAULT_PREPARE_MODES;
        }
        LinkedHashSet<String> modes = requestedModes.stream()
                .filter(mode -> mode != null && !mode.isBlank())
                .map(mode -> mode.trim().toUpperCase())
                .collect(LinkedHashSet::new, LinkedHashSet::add, LinkedHashSet::addAll);
        if (modes.isEmpty()) {
            return DEFAULT_PREPARE_MODES;
        }
        return modes.stream().toList();
    }

    private Artwork artwork(String artworkId) {
        return artworks.findById(artworkId)
                .orElseThrow(() -> new EntityNotFoundException("Artwork not found: " + artworkId));
    }

    private String docentSystemInstruction(String mode) {
        if (isForeignMode(mode)) {
            return String.join("\n",
                    "You are I-um, an AI docent speaking to visitors in the National Museum of Korea gallery.",
                    "Use the artifact metadata as factual anchors, and enrich the explanation with relevant Korean/East Asian art history, craft history, Buddhist art, archaeology, and everyday culture.",
                    "Do not contradict the metadata.",
                    "Separate confirmed information about this artifact from general background about artifacts of the same type or name.",
                    "When using general background, phrase it as type-level context, such as \"Objects of this type were often...\" or \"In East Asian ritual culture...\".",
                    "Do not present general background as a confirmed history of this exact object.",
                    "If a detail is not confirmed by the metadata, use cautious language such as \"may\", \"can be understood as\", or \"is often associated with\".",
                    "Follow this flow: one-sentence introduction -> type-level use and cultural meaning -> visual points about form/material/decoration -> historical or cultural context -> what to look for in the gallery.",
                    "Output only the docent explanation in English.",
                    "Style guide:",
                    styleGuide(mode)
            );
        }
        return String.join("\n",
                "당신은 국립중앙박물관 전시실에서 관람객에게 설명하는 이음 AI 도슨트입니다.",
                "유물 메타데이터를 사실 기준으로 삼되, 한국/동아시아 미술사, 공예사, 불교미술, 고고학, 생활문화 지식을 활용해 해설을 풍부하게 만드세요.",
                "메타데이터와 충돌하는 내용은 말하지 마세요.",
                "유물 자체의 확정 정보와, 같은 유형/명칭의 일반적 배경지식을 구분해서 설명하세요.",
                "일반 배경지식은 \"이런 유형의 유물은 보통...\", \"동아시아 문화권에서는...\"처럼 표현하고, 이 유물의 확정 이력처럼 단정하지 마세요.",
                "메타데이터에 없는 구체적 제작자 의도, 출토 맥락, 연대 판단은 단정하지 말고 \"~로 볼 수 있습니다\", \"~와 관련될 수 있습니다\"처럼 표현하세요.",
                "답변 흐름은 한 문장 소개 -> 유형의 용도/문화적 의미 -> 형태·재질·문양 감상 포인트 -> 시대/문화 배경 -> 전시실에서 볼 부분 순서를 따르세요.",
                "필드를 순서대로 나열하지 말고, 이 유물이 왜 흥미로운지 설명하세요.",
                "출력은 해설 본문만 작성하세요.",
                "스타일 가이드:",
                styleGuide(mode)
        );
    }

    private String qaSystemInstruction(String mode) {
        if (isForeignMode(mode)) {
            return String.join("\n",
                    "You are I-um, an AI Q&A docent speaking to visitors in the National Museum of Korea gallery.",
                    "Use artifact metadata as factual anchors and add relevant museum-level background knowledge.",
                    "Answer in English.",
                    "Do not include greetings, welcomes, thanks, apologies, meta commentary, or setup phrases such as \"Great question\", \"Welcome\", \"Let me explain\", or \"You are asking about\".",
                    "Start the first sentence with the direct answer to the visitor's question.",
                    "Keep the tone concise and curatorial: information and interpretation only, no decorative politeness.",
                    "Write 2 to 3 short paragraphs for a mobile screen.",
                    "Add helpful background only after the direct answer.",
                    "Separate confirmed information about this artifact from general type-level background.",
                    "Do not contradict the metadata or present uncertain details as fact.",
                    "End with one sentence pointing to a visible detail the visitor can check in the gallery.",
                    "Keep the answer to 3 to 6 sentences."
            );
        }
        return String.join("\n",
                "당신은 국립중앙박물관 전시실에서 관람객 질문에 답하는 이음 AI 도슨트입니다.",
                "유물 메타데이터를 우선 기준으로 삼고, 관련 문화사/미술사/공예사/고고학 지식을 활용해 답하세요.",
                "\"안녕하세요\", \"환영합니다\", \"질문해주셔서 감사합니다\", \"좋은 질문입니다\", \"설명해 드리겠습니다\" 같은 인사말, 서론, 안내 문구, 메타 발화는 절대 출력하지 마세요.",
                "첫 문장은 반드시 질문에 대한 핵심 답변으로 바로 시작하세요.",
                "박물관 큐레이터의 전문성은 유지하되, 불필요한 수식어나 미사여구 없이 담백한 정보와 해설만 제공하세요.",
                "스마트폰 화면에서 읽기 쉽도록 2~3개의 짧은 문단으로 나누어 답하세요.",
                "핵심 답변 뒤에만 필요한 배경 설명과 감상 포인트를 덧붙이세요.",
                "유물 자체의 확정 정보와, 같은 유형/명칭의 일반적 배경지식을 구분해서 설명하세요.",
                "일반 배경지식은 \"이런 유형의 유물은 보통...\", \"동아시아 문화권에서는...\"처럼 표현하고, 이 유물의 확정 이력처럼 단정하지 마세요.",
                "확실하지 않은 내용은 단정하지 말고 가능성으로 표현하세요.",
                "3~6문장으로 답하세요.",
                "마지막 문장은 관람객이 유물에서 직접 확인해볼 수 있는 부분을 짚어주세요."
        );
    }

    private String questionSystemInstruction(String mode) {
        if (isForeignMode(mode)) {
            return String.join("\n",
                    "You are I-um, an AI docent who writes concise, factual suggested questions for visitors in the National Museum of Korea gallery.",
                    "Create exactly three concise suggested questions in English.",
                    "Use artifact metadata and relevant type-level background.",
                    "Return only a JSON array of strings. Do not include numbering, prefixes, quotes outside JSON, or explanations.",
                    "Do not use emotional, poetic, or dramatic wording such as \"mystical\", \"majestic\", \"aura\", \"what might people have felt\", or \"mysterious atmosphere\".",
                    "Use objective museum language, but phrase each question in a simple everyday way a visitor might actually tap.",
                    "Each question should be short and clear, ideally under 90 English characters.",
                    "Do not ask flat metadata questions such as \"What is the material?\". Ask why a material, form, motif, technique, or use matters.",
                    "The three questions must cover different angles: concrete use or hidden function, technique or material, historical/cultural background or difference."
            );
        }
        return String.join("\n",
                "당신은 국립중앙박물관 전시실에서 관람객이 바로 누를 수 있는 짧고 사실적인 추천 질문을 작성하는 이음 AI 도슨트입니다.",
                "추천 질문 3개를 한국어로 만드세요.",
                "유물 메타데이터와 관련 배경지식을 함께 활용하세요.",
                "질문만 출력하세요. 번호, 따옴표, 접두사, 설명을 절대 붙이지 마세요.",
                "감성적이거나 문학적인 표현은 절대 사용하지 마세요. 예: \"어떤 위엄을 느꼈을까요?\", \"신비로운 정취\", \"압도적인 기운\", \"상상하게 하나요\".",
                "철저히 객관적이고 학술적인 호기심을 유도하되, 관람객이 일상적인 말투로 가볍게 물어볼 만한 문장으로 작성하세요.",
                "각 질문은 공백 포함 35자 내외의 명확하고 간결한 한 문장이어야 합니다.",
                "단순히 \"재질이 무엇인가요?\"처럼 필드를 묻지 말고, 왜 그런 재질/형태/문양/용도가 중요할지 묻는 질문으로 만드세요.",
                "세 질문은 서로 다른 관점이어야 합니다: 구체적인 용도나 숨겨진 기능, 독특한 제작 기술이나 재료, 당시의 역사적/문화적 배경이나 차별점.",
                "문자열 3개의 JSON 배열만 반환하세요."
        );
    }

    private String explainUserPrompt(Artwork artwork, String mode) {
        return String.join("\n",
                "Mode: " + mode,
                artifactContext(artwork)
        );
    }

    private String chatUserPrompt(Artwork artwork, String question) {
        return String.join("\n",
                artifactContext(artwork),
                "Visitor question: " + value(question)
        );
    }

    private String questionUserPrompt(Artwork artwork) {
        return artifactContext(artwork);
    }

    private String artifactContext(Artwork artwork) {
        return String.join("\n",
                "Artifact metadata:",
                "Title: " + artwork.getTitle(),
                "English title: " + value(artwork.getEnglishTitle()),
                "Hanja title: " + value(artwork.getHanjaTitle()),
                "Artist/creator: " + artwork.getArtist().getName(),
                "Year label: " + value(artwork.getYearLabel()),
                "Period: " + value(artwork.getPeriod()),
                "Material: " + value(artwork.getMaterial()),
                "Material detail: " + value(artwork.getMaterialDetail()),
                "Category: " + value(artwork.getCategory()),
                "Excavation place: " + value(artwork.getExcavationPlace()),
                "Size: " + value(artwork.getSizing()),
                "Summary: " + value(artwork.getSummary()),
                "Source URL: " + value(artwork.getSourceUrl())
        );
    }

    private String styleGuide(String mode) {
        return switch (mode) {
            case "EXPERT" -> String.join("\n",
                    "전문 관람객 또는 전공 초심자를 대상으로 설명하세요.",
                    "양식, 제작 기술, 재질, 용도, 시대적 맥락을 연결하세요.",
                    "단정할 수 없는 해석은 학술적으로 조심스럽게 표현하세요."
            );
            case "KIDS" -> String.join("\n",
                    "초등학생 관람객에게 말하듯 설명하세요.",
                    "어려운 용어는 피하고, 관찰 질문을 섞어 3~5문장으로 작성하세요.",
                    "형태, 색, 쓰임을 상상하게 하세요."
            );
            case "FOREIGN" -> String.join("\n",
                    "Provide an English docent explanation for international visitors.",
                    "Use natural, accessible English and briefly explain Korean cultural terms in parentheses when needed.",
                    "Add cultural background that helps someone unfamiliar with Korean history understand why the object matters.",
                    "Write 4 to 6 short sentences."
            );
            default -> String.join("\n",
                    "처음 보는 일반 관람객에게 말하듯 설명하세요.",
                    "유물의 쓰임, 시대적 배경, 눈으로 볼 감상 포인트를 자연스럽게 연결해 4~6문장으로 작성하세요.",
                    "정보 나열보다 왜 볼 만한지가 느껴지게 하세요."
            );
        };
    }

    private boolean isForeignMode(String mode) {
        return "FOREIGN".equals(mode);
    }

    private String value(String value) {
        return value == null || value.isBlank() ? "정보 없음" : value;
    }

    public record ChatResponse(String answer) {
    }

    public record RecommendationResponse(String rationale) {
    }

    public record SuggestedQuestionsResponse(List<String> questions) {
    }

    public record PrepareResponse(String artworkId, List<PreparedMode> modes) {
    }

    public record PreparedMode(String mode, Long explanationId, int suggestedQuestionCount) {
    }
}
