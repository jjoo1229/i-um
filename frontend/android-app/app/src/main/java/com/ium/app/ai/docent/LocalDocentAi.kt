package com.ium.app.ai.docent

import android.content.Context
import com.ium.app.ai.llm.LlmEngine
import com.ium.app.ai.llm.LlmEngineProvider
import com.ium.app.ai.llm.LlmModelDescriptor
import com.ium.app.ai.llm.LlmMessage
import com.ium.app.ai.llm.LlmParameters
import com.ium.app.ai.llm.LlmRequest
import com.ium.app.ai.llm.LlmRole
import com.ium.app.data.ArtworkUi
import com.ium.app.data.ChatMessageUi
import com.ium.app.data.ExplanationMode
import java.io.IOException

class LocalDocentAi(
    context: Context,
    private val engine: LlmEngine = LlmEngineProvider.createBestAvailable(context.applicationContext),
) {
    private val appContext = context.applicationContext

    suspend fun answer(
        artwork: ArtworkUi,
        question: String,
        history: List<ChatMessageUi>,
        mode: ExplanationMode = ExplanationMode.EASY,
    ): String {
        val messages = buildList {
            add(LlmMessage(LlmRole.SYSTEM, systemPrompt(artwork, mode)))
            history.takeLast(8).forEach { message ->
                add(
                    LlmMessage(
                        role = if (message.role == "user") LlmRole.USER else LlmRole.ASSISTANT,
                        content = message.text,
                    ),
                )
            }
            add(LlmMessage(LlmRole.USER, question))
        }
        val response = engine.generate(
            LlmRequest(
                messages = messages,
                parameters = LlmParameters(
                    maxOutputTokens = 512,
                    temperature = 0.2f,
                    topP = 0.9f,
                ),
            ),
        )
        return response.message.content.ifBlank { "답변을 생성하지 못했습니다. 다시 질문해 주세요." }
    }

    fun modelStatus(): String = engine.model.statusText()

    private fun systemPrompt(artwork: ArtworkUi, mode: ExplanationMode): String {
        val basePrompt = readAsset("prompts/base_chat.md")
            ?: "당신은 박물관의 전문 문화재 안내원입니다. 제공된 작품 정보 안에서만 한국어로 친절하게 답변하세요."
        return """
            $basePrompt

            현재 해설 스타일: ${mode.label}
            ${mode.styleGuide()}

            현재 해설 대상 작품:
            - 제목: ${artwork.title}
            - 영문명: ${artwork.englishTitle.orEmpty().ifBlank { "정보 없음" }}
            - 한자명/다른 명칭: ${artwork.hanjaTitle.orEmpty().ifBlank { "정보 없음" }}
            - 작가/제작자: ${artwork.artist}
            - 국적/시대: ${artwork.period.orEmpty().ifBlank { "정보 없음" }}
            - 재질: ${artwork.materialDetail.orEmpty().ifBlank { artwork.material }}
            - 분류: ${artwork.category.orEmpty().ifBlank { "정보 없음" }}
            - 출토지: ${artwork.excavationPlace.orEmpty().ifBlank { "정보 없음" }}
            - 상세 규격: ${artwork.sizing.orEmpty().ifBlank { "정보 없음" }}
            - 전시/소장처: ${artwork.location}
            - 데이터 출처: ${artwork.source.orEmpty().ifBlank { "정보 없음" }}
            - 외부 ID: ${artwork.externalId.orEmpty().ifBlank { "정보 없음" }}
            - 원문 URL: ${artwork.sourceUrl.orEmpty().ifBlank { "정보 없음" }}
            - 설명: ${artwork.summary}
            - 원본 메타데이터:
            ${artwork.originalMetadata.toPromptBlock()}

            답변 규칙:
            - 제공된 작품 정보에 없는 사실은 추측하지 말고, 확인이 필요하다고 말하세요.
            - 국적/시대, 재질, 분류, 출토지, 영문명, 한자명은 질문과 관련 있을 때만 자연스럽게 활용하세요.
            - 코드값(예: PS060...)은 그대로 말하지 말고, 의미를 확신할 수 없으면 언급하지 마세요.
            - 반드시 현재 해설 스타일을 반영하세요.
            - 질문이 단순 사실 확인이면 짧게 답하세요.
            - 질문이 작품 설명, 의미, 특징, 시대 배경을 묻는 경우에는 아래 형식을 따르세요.

            답변 형식:
            1. 첫 문단: 질문에 대한 핵심 답을 1-2문장으로 먼저 말하세요.
            2. 필요한 경우에만 "주요 특징", "시대와 문화적 맥락", "감상 포인트" 중 1-2개 섹션을 골라 짧게 설명하세요.
            3. 각 섹션은 1-2문장만 쓰세요.
            4. 답변이 길어질 것 같으면 섹션 수를 줄이고, 반드시 완결된 문장으로 끝내세요.

            출력 형식:
            - 제목 줄에는 굵은 표시나 마크다운 기호를 쓰지 마세요.
            - 불릿 기호나 별표(*)를 쓰지 마세요.
            - 섹션 제목은 "주요 특징", "시대와 문화적 맥락", "감상 포인트"처럼 짧게 쓰세요.
            - 전체 답변은 ${mode.targetLength()} 이내로 작성하세요.
            - 마지막 문장은 마침표나 물음표로 자연스럽게 끝내세요.
        """.trimIndent()
    }

    private fun ExplanationMode.styleGuide(): String =
        when (this) {
            ExplanationMode.EASY -> """
                쉬운 해설 지침:
                - 박물관에 처음 온 성인도 이해할 수 있게 쉬운 단어를 사용하세요.
                - 어려운 용어는 짧게 풀어서 설명하세요.
                - 친절한 해요체로 답변하세요.
            """.trimIndent()
            ExplanationMode.EXPERT -> """
                전문 해설 지침:
                - 조형, 제작 기법, 시대적 맥락, 문화사적 의미를 중심으로 답변하세요.
                - 전문 용어를 사용할 수 있지만 과장하거나 단정하지 마세요.
                - 차분하고 격식 있는 문체로 답변하세요.
            """.trimIndent()
            ExplanationMode.KIDS -> """
                어린이 해설 지침:
                - 초등학생도 이해할 수 있게 짧고 다정하게 말하세요.
                - 어려운 역사 용어 대신 비유와 관찰 포인트를 사용하세요.
                - 무섭거나 딱딱한 표현은 피하고 호기심을 이끌어 주세요.
            """.trimIndent()
            ExplanationMode.FOREIGN -> """
                외국어 해설 지침:
                - English로 답변하세요.
                - Keep the answer clear and concise for museum visitors.
                - Avoid unsupported historical claims.
            """.trimIndent()
        }

    private fun ExplanationMode.targetLength(): String =
        when (this) {
            ExplanationMode.EASY -> "5문장"
            ExplanationMode.EXPERT -> "6문장"
            ExplanationMode.KIDS -> "4문장"
            ExplanationMode.FOREIGN -> "5 sentences"
        }

    private fun String?.toPromptBlock(maxLength: Int = 900): String {
        val value = this?.trim().orEmpty()
        if (value.isBlank()) {
            return "정보 없음"
        }
        return if (value.length <= maxLength) {
            value
        } else {
            value.take(maxLength) + "\n...(metadata truncated)"
        }
    }

    private fun readAsset(path: String): String? =
        try {
            appContext.assets.open(path).bufferedReader().use { it.readText() }
        } catch (_: IOException) {
            null
        }

    private fun LlmModelDescriptor.statusText(): String =
        buildString {
            append(displayName)
            localAssetPath?.let { append("\n$it") }
        }
}
