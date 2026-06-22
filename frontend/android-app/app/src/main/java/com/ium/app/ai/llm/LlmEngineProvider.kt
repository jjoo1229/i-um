package com.ium.app.ai.llm

import android.content.Context
import java.io.File

object LlmEngineProvider {
    const val DEFAULT_MODEL_FILE_NAME = "gemma-4-E2B-it.litertlm"

    fun createBestAvailable(
        context: Context,
        model: LlmModelDescriptor = defaultModel,
    ): LlmEngine {
        val modelFile = candidateModelFiles(context).firstOrNull { it.isFile }

        return if (modelFile == null) {
            PlaceholderLlmEngine(
                model = model.copy(
                    id = "${model.id}-missing",
                    displayName = "${model.displayName} (model not installed)",
                ),
            )
        } else {
            val cacheDir = File(context.cacheDir, "litertlm").apply { mkdirs() }
            LiteRtLmEngine(
                config = LiteRtLmEngineConfig(
                    modelPath = modelFile.absolutePath,
                    cacheDir = cacheDir.absolutePath,
                    preferredBackend = LiteRtLmBackend.GPU,
                    fallbackBackends = listOf(LiteRtLmBackend.CPU),
                    model = model.copy(
                        id = "gemma-4-e2b-litertlm",
                        displayName = "Gemma 4 E2B (LiteRT-LM)",
                        quantization = "LiteRT-LM mobile quantized",
                        contextWindowTokens = 4096,
                        localAssetPath = modelFile.absolutePath,
                    ),
                ),
            )
        }
    }

    fun candidateModelFiles(context: Context): List<File> =
        listOfNotNull(
            File(context.filesDir, "models/$DEFAULT_MODEL_FILE_NAME"),
            context.getExternalFilesDir(null)?.let { File(it, "models/$DEFAULT_MODEL_FILE_NAME") },
            File("/data/local/tmp/llm/$DEFAULT_MODEL_FILE_NAME"),
            File("/data/local/tmp/llm/model.litertlm"),
        )

    private val defaultModel = LlmModelDescriptor(
        id = "gemma-4-e2b-litertlm",
        displayName = "Gemma 4 E2B",
        quantization = "LiteRT-LM mobile quantized",
        contextWindowTokens = 4096,
    )
}
