package com.ium.app.data

enum class AuthStatus {
    Loading,
    Guest,
    Authenticated,
}

enum class ExplanationMode(val label: String) {
    EASY("쉬운 해설"),
    EXPERT("전문 해설"),
    KIDS("어린이 해설"),
    FOREIGN("외국어"),
}

data class ExhibitionUi(
    val id: String,
    val title: String,
    val period: String,
    val venue: String,
    val subtitle: String,
    val heroImageUrl: String? = null,
    val type: String? = null,
    val status: String? = null,
    val description: String? = null,
    val sourceUrl: String? = null,
)

data class ArtworkUi(
    val id: String,
    val title: String,
    val titleEn: String,
    val artist: String,
    val year: String,
    val material: String,
    val location: String,
    val summary: String,
    val imageUrl: String,
    val localImageUrl: String? = null,
    val audioGuideUrl: String? = null,
    val audioGuideScript: String? = null,
    val audioGuideDurationMs: Int? = null,
    val source: String? = null,
    val externalId: String? = null,
    val sourceUrl: String? = null,
    val sizing: String? = null,
    val englishTitle: String? = null,
    val hanjaTitle: String? = null,
    val period: String? = null,
    val materialDetail: String? = null,
    val category: String? = null,
    val excavationPlace: String? = null,
    val originalMetadata: String? = null,
)

data class GoodsUi(
    val id: String,
    val name: String,
    val price: Int,
    val artworkId: String,
    val reason: String,
    val imageUrl: String,
    val localImageUrl: String? = null,
    val audioGuideUrl: String? = null,
    val audioGuideScript: String? = null,
    val audioGuideDurationMs: Int? = null,
    val sourceUrl: String? = null,
    val category: String? = null,
    val soldOut: Boolean = false,
)

enum class CartDeliveryMethod(val label: String) {
    Pickup("픽업"),
    Delivery("배송"),
}

data class CartItemUi(val goods: GoodsUi, val quantity: Int, val id: Long? = null)

data class PendingOrderUi(
    val orderNumber: String,
    val method: CartDeliveryMethod,
    val items: List<CartItemUi>,
    val itemIds: Set<String>,
    val customerName: String,
    val phone: String,
    val pickupShopName: String? = null,
    val address: String? = null,
    val deliveryRequest: String? = null,
    val status: String = "상품 준비중",
    val orderedAtMillis: Long = System.currentTimeMillis(),
)

data class ViewingRecordUi(
    val artworkId: String,
    val taggedAt: String,
    val hasNote: Boolean,
)

data class ChatMessageUi(val role: String, val text: String)


data class AiExplanationUi(val content: String)

data class SuggestedQuestionsUi(val questions: List<String>)

data class AiChatAnswerUi(val answer: String)

data class AudioTimelineSegmentUi(
    val text: String,
    val startMs: Int,
    val endMs: Int,
)

data class AudioGuideUi(
    val script: String,
    val audioUrl: String,
    val durationMs: Int? = null,
    val timelineSegments: List<AudioTimelineSegmentUi> = emptyList(),
)

enum class ExperienceType {
    QUIZ,
    PUZZLE,
    STORY,
}

data class ArtifactExperienceUi(
    val experienceId: String,
    val artifactName: String,
    val title: String,
    val type: ExperienceType,
    val relatedArtworkId: String,
    val locationLabel: String,
    val quiz: QuizExperienceUi? = null,
    val puzzle: PuzzleExperienceUi? = null,
    val story: StoryExperienceUi? = null,
)

data class QuizExperienceUi(
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val description: String,
)

data class PuzzleExperienceUi(
    val hint: String,
    val boardImageUrl: String,
    val boardWidth: Int,
    val boardHeight: Int,
    val snapTolerance: Int,
    val totalPieces: Int,
    val pieces: List<PuzzlePieceUi>,
    val successMessage: String,
)

data class PuzzlePieceUi(
    val pieceId: String,
    val targetX: Int,
    val targetY: Int,
    val startX: Int,
    val startY: Int,
    val pieceWidth: Int,
    val pieceHeight: Int,
    val imageUrl: String,
)

data class StoryExperienceUi(
    val videoUrl: String,
    val interactionPrompt: String,
    val successEffect: String,
    val description: String,
)

