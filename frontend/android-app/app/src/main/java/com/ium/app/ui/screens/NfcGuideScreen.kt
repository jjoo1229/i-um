package com.ium.app.ui.screens

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.Nfc
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ium.app.disableArtworkNfcReader
import com.ium.app.enableIumNfcReader
import com.ium.app.theme.IumBrand
import com.ium.app.ui.components.IumBrandHeader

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
    val currentOnArtworkTag = rememberUpdatedState(onArtworkTag)
    val currentOnExperienceTag = rememberUpdatedState(onExperienceTag)

    DisposableEffect(activity) {
        activity?.enableIumNfcReader(
            onArtworkTag = { artworkId -> currentOnArtworkTag.value(artworkId) },
            onExperienceTag = { experienceId -> currentOnExperienceTag.value(experienceId) },
        )
        onDispose { activity?.disableArtworkNfcReader() }
    }

    Column(Modifier.fillMaxSize()) {
        IumBrandHeader(
            onMenuClick = {},
            onActionClick = onMyClick,
            actionIcon = Icons.Default.Person,
            actionLabel = "마이",
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NfcScanBackground)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(122.dp))

            NfcScanGraphic()

            Spacer(Modifier.height(34.dp))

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
                modifier = Modifier.padding(bottom = 30.dp),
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
    }
}

@Composable
private fun NfcScanGraphic() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(188.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(184.dp)
                .border(1.dp, NfcScanRing.copy(alpha = 0.42f), CircleShape),
        )
        Box(
            modifier = Modifier
                .size(134.dp)
                .border(1.dp, NfcScanRing.copy(alpha = 0.82f), CircleShape),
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
                tint = IumBrand,
                modifier = Modifier.size(46.dp),
            )
        }
    }
}
