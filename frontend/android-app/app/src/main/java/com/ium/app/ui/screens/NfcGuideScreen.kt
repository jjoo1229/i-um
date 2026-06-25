package com.ium.app.ui.screens

import android.app.Activity
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.Nfc
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsControllerCompat
import com.ium.app.disableArtworkNfcReader
import com.ium.app.enableIumNfcReader
import com.ium.app.theme.IumBrand

private val NfcScanBackground = Color.Black
private val NfcScanRing = Color(0xFF272727)
private val NfcScanPrimaryText = Color(0xFFF2F2F2)
private val NfcScanSecondaryText = Color(0xFF7B7B7B)
private val NfcScanIconBackground = Color(0xFF111111)

@Composable
fun NfcGuideScreen(
    onMyClick: () -> Unit,
    onArtworkTag: (String) -> Unit,
    onExperienceTag: (String) -> Unit,
) {
    val activity = LocalContext.current as? Activity

    // 1. 시스템 바 아이콘/글자 색상 및 배경색 제어
    DisposableEffect(activity) {
        val window = activity?.window
        if (window != null) {
            val insetsController = WindowInsetsControllerCompat(window, window.decorView)

            // 기존 상태 백업
            val previousIsLightStatus = insetsController.isAppearanceLightStatusBars
            val previousIsLightNavigation = insetsController.isAppearanceLightNavigationBars
            val previousNavigationBarColor = window.navigationBarColor

            // 상단 상태바: 검은색 배경에 맞게 아이콘/글자색을 흰색(false)으로 고정
            insetsController.isAppearanceLightStatusBars = false

            // 하단 시스템바: 요청하신 대로 하얀색 배경 유지를 위해 색상 지정 및 아이콘을 어둡게(true) 설정
            window.navigationBarColor = android.graphics.Color.WHITE
            insetsController.isAppearanceLightNavigationBars = true

            onDispose {
                // 화면을 벗어날 때 원래 상태로 복구
                insetsController.isAppearanceLightStatusBars = previousIsLightStatus
                insetsController.isAppearanceLightNavigationBars = previousIsLightNavigation
                window.navigationBarColor = previousNavigationBarColor
            }
        } else {
            onDispose {}
        }
    }

    val currentOnArtworkTag = rememberUpdatedState(onArtworkTag)
    val currentOnExperienceTag = rememberUpdatedState(onExperienceTag)
    var showNfcHelp by remember { mutableStateOf(false) }

    // 2. NFC 태깅 센서 리스너 활성화
    DisposableEffect(activity) {
        activity?.enableIumNfcReader(
            onArtworkTag = { artworkId -> currentOnArtworkTag.value(artworkId) },
            onExperienceTag = { experienceId -> currentOnExperienceTag.value(experienceId) },
        )
        onDispose { activity?.disableArtworkNfcReader() }
    }

    // 3. 최상위 레이아웃
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NfcScanBackground)
    ) {
        // 내부 콘텐츠
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // 상단 상태바 영역과 그래픽 사이의 여백 확보
            Spacer(Modifier.height(100.dp))

            NfcScanGraphic()

            Spacer(Modifier.height(62.dp))

            Text(
                text = "작품 옆의 NFC 마크에\n휴대폰을 가까이 대주세요.",
                style = MaterialTheme.typography.titleLarge,
                color = NfcScanPrimaryText,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "작품 정보, AI 도슨트, 전시 체험이\n태그한 위치에 맞게 시작됩니다.",
                style = MaterialTheme.typography.bodyMedium,
                color = NfcScanSecondaryText,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 18.dp),
            )

            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .padding(bottom = 30.dp)
                    .clip(CircleShape)
                    .clickable { showNfcHelp = true }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Help,
                    contentDescription = null,
                    tint = NfcScanSecondaryText,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "태깅이 잘 안 되시나요?",
                    style = MaterialTheme.typography.labelSmall,
                    color = NfcScanSecondaryText,
                    textAlign = TextAlign.Center,
                )
            }
        }

        if (showNfcHelp) {
            AlertDialog(
                onDismissRequest = { showNfcHelp = false },
                title = { Text("NFC 태깅 안내") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("휴대폰 뒷면의 NFC 안테나 위치를 작품 옆 NFC 마크에 천천히 가까이 대주세요.")
                        Text("케이스가 두껍거나 금속 링/자석이 있으면 인식이 약할 수 있습니다.")
                        Text("인식이 안 되면 휴대폰의 NFC 기능이 켜져 있는지 확인하고, 마크 주변을 조금씩 움직여 보세요.")
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showNfcHelp = false }) {
                        Text("확인")
                    }
                },
            )
        }
    }
}

@Composable
private fun NfcScanGraphic() {
    val transition = rememberInfiniteTransition(label = "nfcPulse")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "nfcPulseProgress",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(256.dp),
        contentAlignment = Alignment.Center,
    ) {
        repeat(3) { index ->
            val progress = (pulse + index / 3f) % 1f
            val size = (92 + progress * 220).dp
            val alpha = (1f - progress).coerceIn(0f, 1f) * 0.78f
            Box(
                modifier = Modifier
                    .size(size)
                    .border(3.dp, Color(0xFFD1D1D1).copy(alpha = alpha), CircleShape),
            )
        }
        Box(
            modifier = Modifier
                .size(226.dp)
                .border(2.dp, NfcScanRing.copy(alpha = 0.42f), CircleShape),
        )
        Box(
            modifier = Modifier
                .size(162.dp)
                .border(2.dp, NfcScanRing.copy(alpha = 0.72f), CircleShape),
        )
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(NfcScanIconBackground)
                .border(1.dp, NfcScanRing, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Nfc,
                contentDescription = "NFC 태그",
                tint = Color.White,
                modifier = Modifier.size(46.dp),
            )
        }
    }
}
