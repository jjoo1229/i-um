package com.ium.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object ExperienceAssetDataSource {
    private const val EXPERIENCE_ASSET_PATH = "demo/experiences.json"

    fun load(context: Context): List<ArtifactExperienceUi> {
        val json = context.assets.open(EXPERIENCE_ASSET_PATH).bufferedReader().use { it.readText() }
        val items = JSONArray(json)
        return List(items.length()) { index -> parseExperience(items.getJSONObject(index)) }
    }

    private fun parseExperience(item: JSONObject): ArtifactExperienceUi {
        val type = ExperienceType.valueOf(item.getString("contentType"))
        val contentData = item.getJSONObject("contentData")
        return ArtifactExperienceUi(
            experienceId = item.getString("experienceId"),
            artifactName = item.getString("artifactName"),
            title = item.getString("title"),
            type = type,
            relatedArtworkId = item.getString("relatedArtworkId"),
            locationLabel = item.optString("locationLabel", "\uC804\uC2DC\uC2E4"),
            quiz = if (type == ExperienceType.QUIZ) parseQuiz(contentData) else null,
            puzzle = if (type == ExperienceType.PUZZLE) parsePuzzle(contentData) else null,
            story = if (type == ExperienceType.STORY) parseStory(contentData) else null,
        )
    }

    private fun parseQuiz(item: JSONObject): QuizExperienceUi = QuizExperienceUi(
        question = item.getString("question"),
        options = item.getJSONArray("options").toStringList(),
        correctAnswerIndex = item.getInt("correctAnswerIndex"),
        description = item.getString("description"),
    )

    private fun parsePuzzle(item: JSONObject): PuzzleExperienceUi = PuzzleExperienceUi(
        hint = item.getString("hint"),
        boardImageUrl = item.getString("boardImageUrl"),
        boardWidth = item.getInt("boardWidth"),
        boardHeight = item.getInt("boardHeight"),
        snapTolerance = item.getInt("snapTolerance"),
        totalPieces = item.getInt("totalPieces"),
        pieces = item.getJSONArray("pieces").let { pieces ->
            List(pieces.length()) { index ->
                val piece = pieces.getJSONObject(index)
                PuzzlePieceUi(
                    pieceId = piece.getString("pieceId"),
                    targetX = piece.getInt("targetX"),
                    targetY = piece.getInt("targetY"),
                    startX = piece.getInt("startX"),
                    startY = piece.getInt("startY"),
                    pieceWidth = piece.getInt("pieceWidth"),
                    pieceHeight = piece.getInt("pieceHeight"),
                    imageUrl = piece.getString("imgUrl"),
                )
            }
        },
        successMessage = item.getString("successMessage"),
    )

    private fun parseStory(item: JSONObject): StoryExperienceUi = StoryExperienceUi(
        videoUrl = item.optString("videoUrl"),
        interactionPrompt = item.getString("interactionPrompt"),
        successEffect = item.optString("successEffect"),
        description = item.getString("description"),
    )

    private fun JSONArray.toStringList(): List<String> = List(length()) { index -> getString(index) }
}
