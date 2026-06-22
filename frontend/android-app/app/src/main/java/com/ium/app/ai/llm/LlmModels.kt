package com.ium.app.ai.llm

enum class LlmRole {
    SYSTEM,
    USER,
    ASSISTANT,
    TOOL,
}

enum class FinishReason {
    STOP,
    LENGTH,
    TOOL_CALL,
    ERROR,
}

data class LlmMessage(
    val role: LlmRole,
    val content: String,
)

data class LlmParameters(
    val maxOutputTokens: Int = 512,
    val temperature: Float = 0.2f,
    val topP: Float = 0.9f,
)

data class LlmRequest(
    val messages: List<LlmMessage>,
    val parameters: LlmParameters = LlmParameters(),
    val metadata: Map<String, String> = emptyMap(),
)

data class LlmResponse(
    val message: LlmMessage,
    val finishReason: FinishReason = FinishReason.STOP,
    val metadata: Map<String, String> = emptyMap(),
)

data class LlmModelDescriptor(
    val id: String,
    val displayName: String,
    val quantization: String? = null,
    val contextWindowTokens: Int? = null,
    val localAssetPath: String? = null,
)
