package com.ium.app.ui.screens

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsControllerCompat
import coil.compose.AsyncImage
import com.ium.app.data.DemoImages
import com.ium.app.theme.IumBrandDark
import com.ium.app.theme.IumBrandSoft
import com.ium.app.theme.IumOak
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val activity = LocalContext.current as? Activity
    
    // 시스템 바 아이콘 색상 제어 (진초록 배경을 위해 흰색으로 설정)
    DisposableEffect(activity) {
        val window = activity?.window
        if (window != null) {
            val insetsController = WindowInsetsControllerCompat(window, window.decorView)
            val previousIsLightStatus = insetsController.isAppearanceLightStatusBars
            val previousIsLightNavigation = insetsController.isAppearanceLightNavigationBars

            // false로 설정하면 어두운 배경에서 아이콘이 흰색으로 나옵니다.
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false

            onDispose {
                // 스플래시가 끝나면 원래 상태로 복구
                insetsController.isAppearanceLightStatusBars = previousIsLightStatus
                insetsController.isAppearanceLightNavigationBars = previousIsLightNavigation
            }
        } else {
            onDispose {}
        }
    }

    LaunchedEffect(Unit) {
        delay(2200)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IumBrandDark),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center) {
                repeat(3) { index ->
                    Box(
                        Modifier
                            .size((208 - index * 48).dp)
                            .border(1.dp, IumOak.copy(alpha = 0.36f - index * 0.08f), CircleShape),
                    )
                }
                AsyncImage(
                    model = DemoImages.WATER_LILIES,
                    contentDescription = "수련",
                    modifier = Modifier
                        .size(112.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, IumOak.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop,
                )
            }
            Spacer(Modifier.height(40.dp))
            Text(
                "이음",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                "I-um",
                style = MaterialTheme.typography.labelSmall,
                color = IumBrandSoft,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "작품 앞에서 바로 이어지는\nAI 전시 도슨트",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.75f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp),
            )
        }
    }
}
