package com.ium.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Nfc
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Museum
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ium.app.navigation.Screen
import com.ium.app.theme.IumBackground
import com.ium.app.theme.IumBorder
import com.ium.app.theme.IumBorderSubtle
import com.ium.app.theme.IumBrand
import com.ium.app.theme.IumBrandDark
import com.ium.app.theme.IumBrandSoft
import com.ium.app.theme.IumSurface
import com.ium.app.theme.IumSurfaceMuted
import com.ium.app.theme.IumTextPrimary
import com.ium.app.theme.IumTextSecondary
import com.ium.app.theme.IumTextTertiary

@Composable
fun IumBrandHeader(
    onMenuClick: (() -> Unit)? = null,
    onActionClick: (() -> Unit)? = null,
    navigationIcon: ImageVector = Icons.Default.Menu,
    navigationLabel: String = "메뉴",
    actionIcon: ImageVector = Icons.Default.Search,
    actionLabel: String = "검색",
) {
    Surface(color = IumBackground.copy(alpha = 0.95f), shadowElevation = 0.dp) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 12.dp),
            ) {
                if (onMenuClick != null) {
                    IconButton(
                        onClick = onMenuClick,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(44.dp),
                    ) {
                        Icon(navigationIcon, contentDescription = navigationLabel, tint = IumBrand)
                    }
                }
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("이음", style = MaterialTheme.typography.displayMedium.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize))
                    Text("I-um", style = MaterialTheme.typography.labelSmall)
                }
                if (onActionClick != null) {
                    IconButton(
                        onClick = onActionClick,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(44.dp),
                    ) {
                        Icon(actionIcon, contentDescription = actionLabel, tint = IumBrand)
                    }
                }
            }
            HorizontalDivider(color = IumBorderSubtle.copy(alpha = 0.8f))
        }
    }
}

@Composable
fun IumDetailTopBar(
    title: String,
    onBack: () -> Unit,
    actions: @Composable () -> Unit = {},
) {
    Surface(color = IumBackground.copy(alpha = 0.95f)) {
        HorizontalDivider(color = IumBorderSubtle.copy(alpha = 0.8f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로", tint = IumBrand)
            }
            Text(
                title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            actions()
        }
    }
}

@Composable
fun IumBottomBar(
    currentRoute: String?,
    onTabSelected: (Screen) -> Unit,
) {
    NavigationBar(
        containerColor = IumBackground,
        tonalElevation = 0.dp,
    ) {
        Screen.bottomTabs.forEach { screen ->
            val selected = when {
                screen == Screen.Home -> currentRoute == Screen.Home.route ||
                    currentRoute == Screen.Artworks.route ||
                    currentRoute?.startsWith("artwork/") == true
                else -> currentRoute == screen.route
            }
            NavigationBarItem(
                selected = selected,
                onClick = { onTabSelected(screen) },
                label = { Text(screen.tabLabel.orEmpty(), style = MaterialTheme.typography.labelSmall) },
                icon = {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            when (screen) {
                                Screen.Home -> Icons.Outlined.Museum
                                Screen.NfcGuide -> Icons.Default.Nfc
                                Screen.Goods -> Icons.Outlined.ShoppingBag
                                Screen.My -> Icons.Default.Person
                                else -> Icons.Default.Menu
                            },
                            contentDescription = screen.tabLabel,
                            tint = if (selected) IumBrand else IumTextTertiary,
                        )
                        if (selected) {
                            Box(
                                Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(top = 22.dp)
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(IumBrand),
                            )
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = IumBrand,
                    selectedTextColor = IumBrand,
                    unselectedIconColor = IumTextTertiary,
                    unselectedTextColor = IumTextTertiary,
                    indicatorColor = Color.Transparent,
                ),
            )
        }
    }
}

@Composable
fun IumOutlinedCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)
    Surface(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .border(1.dp, IumBorder.copy(alpha = 0.7f), shape),
        shape = shape,
        color = IumSurface,
    ) {
        content()
    }
}

@Composable
fun IumPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = true,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(8.dp)
    val backgroundColor = when {
        !enabled -> IumBorderSubtle
        filled -> IumBrand
        else -> Color.Transparent
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .background(backgroundColor)
            .then(
                if (!filled) Modifier.border(1.dp, IumBorderSubtle, shape) else Modifier,
            )
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = when {
                !enabled -> IumTextTertiary
                filled -> IumBackground
                else -> IumBrand
            },
        )
    }
}

@Composable
fun IumChipTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        tabs.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) IumBrand else IumSurface)
                    .border(
                        1.dp,
                        if (selected) IumBrand else IumBorder.copy(alpha = 0.7f),
                        RoundedCornerShape(50),
                    )
                    .clickable { onSelected(index) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) IumBackground else IumTextSecondary,
                )
            }
        }
    }
}

@Composable
fun IumNetworkImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    aspectRatio: Float? = null,
) {
    AsyncImage(
        model = url,
        contentDescription = contentDescription,
        modifier = modifier.then(
            aspectRatio?.let { Modifier.height(0.dp) } ?: Modifier,
        ),
        contentScale = ContentScale.Crop,
    )
}

@Composable
fun GalleryHeroBackground(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF234234),
                    IumBrand,
                    IumBrandDark,
                ),
            ),
        ),
    ) {
        Box(
            Modifier
                .align(Alignment.TopStart)
                .padding(start = 0.dp, top = 92.dp)
                .size(width = 96.dp, height = 144.dp)
                .border(1.dp, IumBorder.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.08f)),
        )
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 128.dp)
                .size(width = 112.dp, height = 176.dp)
                .border(1.dp, IumBorder.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.08f)),
        )
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 86.dp)
                .size(width = 80.dp, height = 112.dp)
                .border(1.dp, IumBorder.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.08f)),
        )
        Box(
            Modifier
                .align(Alignment.TopStart)
                .padding(start = 18.dp, top = 42.dp)
                .size(72.dp)
                .clip(CircleShape)
                .background(IumBorder.copy(alpha = 0.35f)),
        )
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(end = 62.dp, top = 58.dp)
                .size(96.dp)
                .clip(CircleShape)
                .background(IumBrandSoft.copy(alpha = 0.2f)),
        )
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(132.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, IumBrandDark),
                    ),
                ),
        )
    }
}

@Composable
fun LoginCloseButton(onClose: () -> Unit) {
    IconButton(
        onClick = onClose,
        modifier = Modifier
            .size(40.dp)
            .border(1.dp, IumBorderSubtle, CircleShape),
    ) {
        Icon(Icons.Default.Close, contentDescription = "닫기", tint = IumTextSecondary)
    }
}

@Composable
fun IumInfoBanner(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(IumBrandSoft.copy(alpha = 0.55f))
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = IumBrand)
            Text(body, style = MaterialTheme.typography.labelSmall, color = IumTextSecondary)
        }
    }
}
