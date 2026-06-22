package com.ium.app.ai.llm

class PlaceholderLlmEngine(
    override val model: LlmModelDescriptor = LlmModelDescriptor(
        id = "missing-local-model",
        displayName = "Local model not installed",
    ),
) : LlmEngine {
    override suspend fun generate(request: LlmRequest): LlmResponse {
        val latestQuestion = request.messages.lastOrNull { it.role == LlmRole.USER }?.content.orEmpty()
        val message = if (latestQuestion.isBlank()) {
            "로컬 AI 모델을 찾지 못했습니다. gemma-4-E2B-it.litertlm 파일을 기기에 넣은 뒤 다시 시도해 주세요."
        } else {
            "아직 로컬 AI 모델을 찾지 못했습니다. 모델 파일을 설치하면 이 질문에 대해 기기 안에서 답변할 수 있습니다.\n\n질문: $latestQuestion"
        }
        return LlmResponse(
            message = LlmMessage(
                role = LlmRole.ASSISTANT,
                content = message,
            ),
            finishReason = FinishReason.ERROR,
        )
    }
}
