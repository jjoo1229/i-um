package com.ium.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ium.app.data.ArtifactExperienceUi
import com.ium.app.data.DemoIumRepository
import com.ium.app.data.IumApiClient
import com.ium.app.theme.IumBorderSubtle
import com.ium.app.theme.IumBrand
import com.ium.app.theme.IumBrandSoft
import com.ium.app.theme.IumSurfaceMuted
import com.ium.app.theme.IumTextPrimary
import com.ium.app.theme.IumTextSecondary
import com.ium.app.theme.IumTextTertiary
import com.ium.app.ui.components.IumDetailTopBar
import com.ium.app.ui.components.IumOutlinedCard
import com.ium.app.ui.components.IumPrimaryButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ArtifactExperienceScreen(
    repository: DemoIumRepository,
    experienceId: String,
    onBack: () -> Unit,
    onArtwork: (String) -> Unit,
) {
    val experience = remember(experienceId) { repository.experience(experienceId) }
    val apiClient = remember { IumApiClient() }
    var selectedIndex by remember(experienceId) { mutableIntStateOf(-1) }
    var relatedArtworkId by remember(experienceId) { mutableStateOf<String?>(null) }
    var isArtworkResolving by remember(experienceId) { mutableStateOf(true) }
    val quiz = experience.quiz
    val isAnswered = selectedIndex >= 0
    val isCorrect = selectedIndex == quiz.correctAnswerIndex

    LaunchedEffect(experienceId) {
        isArtworkResolving = true
        runCatching {
            withContext(Dispatchers.IO) { apiClient.fetchArtworks() }
        }.onSuccess { remoteArtworks ->
            repository.replaceRemoteArtworks(remoteArtworks)
        }
        relatedArtworkId = repository.featuredArtwork().id
        isArtworkResolving = false
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            IumDetailTopBar(
                title = "NFC 체험",
                onBack = onBack,
            )
        }
        item {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    experience.locationLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = IumBrand,
                )
                Text(
                    experience.title,
                    style = MaterialTheme.typography.displayLarge,
                    color = IumTextPrimary,
                )
                Text(
                    "NFC 태깅으로 열린 짧은 체험입니다. 답을 고르면 바로 해설이 이어집니다.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = IumTextSecondary,
                )
            }
        }
        item {
            IumOutlinedCard(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = IumBrand,
                        )
                        Text(
                            "아-하 퀴즈",
                            style = MaterialTheme.typography.labelLarge,
                            color = IumBrand,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Text(
                        quiz.question,
                        style = MaterialTheme.typography.titleLarge,
                        color = IumTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        quiz.options.forEachIndexed { index, option ->
                            QuizOptionRow(
                                text = option,
                                selected = selectedIndex == index,
                                isCorrectAnswer = isAnswered && index == quiz.correctAnswerIndex,
                                isWrongSelection = isAnswered && selectedIndex == index && !isCorrect,
                                enabled = !isAnswered,
                                onClick = { selectedIndex = index },
                            )
                        }
                    }
                }
            }
        }
        if (isAnswered) {
            item {
                QuizResultCard(
                    experience = experience,
                    isCorrect = isCorrect,
                    relatedArtworkId = relatedArtworkId,
                    isArtworkResolving = isArtworkResolving,
                    onArtwork = onArtwork,
                )
            }
        }
    }
}

@Composable
private fun QuizOptionRow(
    text: String,
    selected: Boolean,
    isCorrectAnswer: Boolean,
    isWrongSelection: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)
    val borderColor = when {
        isCorrectAnswer -> IumBrand
        isWrongSelection -> Color(0xFFB94B4B)
        selected -> IumBrand
        else -> IumBorderSubtle
    }
    val backgroundColor = when {
        isCorrectAnswer -> IumBrandSoft
        isWrongSelection -> Color(0xFFFFF1F1)
        selected -> IumBrandSoft
        else -> Color.Transparent
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(backgroundColor)
            .border(1.dp, borderColor, shape)
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (selected || isCorrectAnswer) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (selected || isCorrectAnswer) borderColor else IumTextTertiary,
        )
        Text(
            text,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            color = IumTextPrimary,
            fontWeight = if (selected || isCorrectAnswer) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun QuizResultCard(
    experience: ArtifactExperienceUi,
    isCorrect: Boolean,
    relatedArtworkId: String?,
    isArtworkResolving: Boolean,
    onArtwork: (String) -> Unit,
) {
    IumOutlinedCard(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (isCorrect) IumBrandSoft else IumSurfaceMuted)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    if (isCorrect) "정답입니다" else "다시 기억해볼 포인트",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isCorrect) IumBrand else IumTextSecondary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                experience.quiz.description,
                style = MaterialTheme.typography.bodyLarge,
                color = IumTextPrimary,
            )
            IumPrimaryButton(
                text = if (isArtworkResolving) "작품 연결 확인 중" else "작품 상세로 이어보기",
                enabled = !isArtworkResolving && relatedArtworkId != null,
                onClick = { relatedArtworkId?.let(onArtwork) },
            )
        }
    }
}
