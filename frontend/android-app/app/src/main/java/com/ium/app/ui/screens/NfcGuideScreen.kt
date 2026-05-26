package com.ium.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.Nfc
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ium.app.theme.IumBrand
import com.ium.app.theme.IumBackground
import com.ium.app.theme.IumBrandSoft
import com.ium.app.theme.IumOak
import com.ium.app.theme.IumSurface
import com.ium.app.theme.IumTextSecondary
import com.ium.app.theme.IumTextTertiary
import com.ium.app.ui.components.IumBrandHeader
import com.ium.app.ui.components.IumOutlinedCard
import com.ium.app.ui.components.IumPrimaryButton

@Composable
fun NfcGuideScreen(onMyClick: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        IumBrandHeader(
            onMenuClick = {},
            onActionClick = onMyClick,
            actionIcon = Icons.Default.Person,
            actionLabel = "마이",
        )
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
        ) {
            IumOutlinedCard {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(IumBrandSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Nfc, null, tint = IumBrand, modifier = Modifier.size(22.dp))
                    }
                    Column {
                        Text("NFC 태그", style = MaterialTheme.typography.labelLarge, color = IumBrand)
                        Text(
                            "작품 앞에서 태그하면 해설, 음성 도슨트, 관련 굿즈가 바로 열립니다.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = IumTextSecondary,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.fillMaxWidth().aspectRatio(1f), contentAlignment = Alignment.Center) {
                    repeat(3) { i ->
                        Box(
                            Modifier
                                .size((304 - i * 64).dp)
                                .border(1.dp, IumOak.copy(alpha = 0.72f - i * 0.18f), CircleShape),
                        )
                    }
                    Box(
                        Modifier
                            .size(236.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(IumSurface)
                            .border(1.dp, IumOak.copy(alpha = 0.8f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            Modifier
                                .size(160.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(IumBrandSoft.copy(alpha = 0.4f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.Nfc, null, tint = IumBrand, modifier = Modifier.size(64.dp))
                        }
                        Box(
                            Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(IumBrand),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.Nfc, null, tint = IumBackground, modifier = Modifier.size(34.dp))
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("READY TO SCAN", style = MaterialTheme.typography.labelSmall, color = IumTextTertiary)
                Text(
                    "작품 옆 NFC 마크에\n휴대폰을 가까이 대주세요",
                    style = MaterialTheme.typography.displayLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 12.dp),
                )
                Text(
                    "태그가 인식되면 작품 상세와 AI 해설이 열리고, 관람 기록에 자동으로 저장됩니다.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = IumTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 16.dp),
                )
                IumPrimaryButton(
                    text = "태깅 완료 데모 보기",
                    onClick = {},
                    modifier = Modifier.padding(top = 24.dp),
                )
                Row(
                    modifier = Modifier.padding(top = 32.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.AutoMirrored.Filled.Help, null, tint = IumTextSecondary, modifier = Modifier.size(18.dp))
                    Text(
                        "태그가 잘 인식되지 않나요?",
                        style = MaterialTheme.typography.labelLarge,
                        color = IumTextSecondary,
                    )
                }
            }
        }
    }
}
