package com.ium.app.ai.llm

interface LlmEngine {
    val model: LlmModelDescriptor

    suspend fun generate(request: LlmRequest): LlmResponse
}
