package com.ium.app.ai.llm

import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Content
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.LogSeverity
import com.google.ai.edge.litertlm.Message
import com.google.ai.edge.litertlm.SamplerConfig
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

enum class LiteRtLmBackend {
    CPU,
    GPU,
    NPU,
}

data class LiteRtLmEngineConfig(
    val modelPath: String,
    val model: LlmModelDescriptor,
    val preferredBackend: LiteRtLmBackend = LiteRtLmBackend.GPU,
    val fallbackBackends: List<LiteRtLmBackend> = listOf(LiteRtLmBackend.CPU),
    val cacheDir: String? = null,
    val maxNumTokens: Int? = 4096,
    val maxNumImages: Int? = null,
    val cpuThreads: Int? = null,
    val npuNativeLibraryDir: String? = null,
    val nativeMinLogSeverity: LogSeverity = LogSeverity.ERROR,
)

class LiteRtLmEngine(
    private val config: LiteRtLmEngineConfig,
) : LlmEngine, AutoCloseable {
    override val model: LlmModelDescriptor = config.model

    private val initializationMutex = Mutex()

    @Volatile
    private var engine: Engine? = null

    @Volatile
    private var activeBackend: LiteRtLmBackend? = null

    override suspend fun generate(request: LlmRequest): LlmResponse = withContext(Dispatchers.IO) {
        val engine = ensureEngine()
        val preparedRequest = request.prepareForLiteRtLm()
        val conversationConfig = preparedRequest.toConversationConfig()
        val generatedText = engine.createConversation(conversationConfig).use { conversation ->
            conversation.sendMessage(preparedRequest.prompt).extractText()
        }

        LlmResponse(
            message = LlmMessage(
                role = LlmRole.ASSISTANT,
                content = generatedText,
            ),
            finishReason = FinishReason.STOP,
            metadata = buildMetadata(),
        )
    }

    override fun close() {
        engine?.close()
        engine = null
        activeBackend = null
    }

    private suspend fun ensureEngine(): Engine {
        engine?.takeIf { it.isInitialized() }?.let { return it }

        return initializationMutex.withLock {
            engine?.takeIf { it.isInitialized() }?.let { return@withLock it }

            withContext(Dispatchers.IO) {
                Engine.setNativeMinLogSeverity(config.nativeMinLogSeverity)
                val modelFile = File(config.modelPath)
                if (!modelFile.isFile || !modelFile.canRead()) {
                    throw IllegalStateException("LiteRT-LM model is not readable: ${config.modelPath}")
                }

                val backends = listOf(config.preferredBackend)
                    .plus(config.fallbackBackends)
                    .distinct()
                var lastFailure: Throwable? = null

                for (backend in backends) {
                    val candidate = Engine(
                        EngineConfig(
                            modelPath = config.modelPath,
                            backend = backend.toLiteRtBackend(),
                            maxNumTokens = config.maxNumTokens,
                            maxNumImages = config.maxNumImages,
                            cacheDir = config.cacheDir,
                        ),
                    )

                    try {
                        candidate.initialize()
                        if (!candidate.isInitialized()) {
                            lastFailure = IllegalStateException("${backend.name} backend did not initialize")
                            candidate.safeClose()
                            continue
                        }
                        engine = candidate
                        activeBackend = backend
                        return@withContext candidate
                    } catch (throwable: Throwable) {
                        lastFailure = throwable
                        candidate.safeClose()
                    }
                }

                throw IllegalStateException(
                    "Failed to initialize LiteRT-LM engine: ${config.modelPath}",
                    lastFailure,
                )
            }
        }
    }

    private fun Engine.safeClose() {
        try {
            if (isInitialized()) {
                close()
            }
        } catch (_: Throwable) {
            // Ignore cleanup failures so the next backend can be tried.
        }
    }

    private fun LiteRtLmBackend.toLiteRtBackend(): Backend =
        when (this) {
            LiteRtLmBackend.CPU -> Backend.CPU(config.cpuThreads)
            LiteRtLmBackend.GPU -> Backend.GPU()
            LiteRtLmBackend.NPU -> config.npuNativeLibraryDir?.let { nativeLibraryDir ->
                Backend.NPU(nativeLibraryDir)
            } ?: Backend.NPU()
        }

    private fun LlmRequest.prepareForLiteRtLm(): PreparedLiteRtLmRequest {
        val latestUserIndex = messages.indexOfLast { it.role == LlmRole.USER }
        val promptMessage = if (latestUserIndex >= 0) messages[latestUserIndex] else messages.lastOrNull()
        val history = messages.filterIndexed { index, message ->
            index != latestUserIndex && message.role != LlmRole.SYSTEM
        }
        val systemInstruction = messages
            .filter { it.role == LlmRole.SYSTEM }
            .joinToString(separator = "\n\n") { it.content }

        return PreparedLiteRtLmRequest(
            prompt = promptMessage?.content.orEmpty(),
            systemInstruction = systemInstruction,
            initialMessages = history.mapNotNull { it.toLiteRtMessage() },
            samplerConfig = SamplerConfig(
                topK = metadata["topK"]?.toIntOrNull() ?: DEFAULT_TOP_K,
                topP = parameters.topP.toDouble(),
                temperature = parameters.temperature.toDouble(),
                seed = metadata["seed"]?.toIntOrNull() ?: DEFAULT_SEED,
            ),
        )
    }

    private fun PreparedLiteRtLmRequest.toConversationConfig(): ConversationConfig =
        ConversationConfig(
            systemInstruction = Contents.of(systemInstruction),
            initialMessages = initialMessages,
            samplerConfig = samplerConfig,
        )

    private fun LlmMessage.toLiteRtMessage(): Message? =
        when (role) {
            LlmRole.USER -> Message.user(content)
            LlmRole.ASSISTANT -> Message.model(content)
            LlmRole.TOOL -> Message.tool(Contents.of(content))
            LlmRole.SYSTEM -> null
        }

    private fun Message.extractText(): String =
        contents.contents
            .filterIsInstance<Content.Text>()
            .joinToString(separator = "") { it.text }

    private fun buildMetadata(): Map<String, String> =
        mapOf(
            "engine" to "LiteRT-LM",
            "modelPath" to config.modelPath,
            "backend" to (activeBackend?.name ?: config.preferredBackend.name),
        )

    private data class PreparedLiteRtLmRequest(
        val prompt: String,
        val systemInstruction: String,
        val initialMessages: List<Message>,
        val samplerConfig: SamplerConfig,
    )

    companion object {
        private const val DEFAULT_TOP_K = 40
        private const val DEFAULT_SEED = 0

        init {
            try {
                System.loadLibrary("litertlm_jni")
            } catch (error: UnsatisfiedLinkError) {
                android.util.Log.e("LiteRtLmEngine", "Failed to load litertlm_jni library", error)
            }
        }
    }
}
