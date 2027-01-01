package com.example.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppLanguage
import com.example.model.Localization
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardGlass
import com.example.ui.theme.DeepSpace
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.StarGold
import com.example.ui.theme.VelqoraAmber
import com.example.ui.theme.VelqoraLavender
import com.example.ui.theme.VelqoraTurquoise
import kotlin.math.sin

@Composable
fun LocalArtImage(
    @DrawableRes resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

@DrawableRes
fun realmArtRes(artVariant: Int): Int = when (artVariant % 3) {
    0 -> R.drawable.img_realm_celestia
    1 -> R.drawable.img_realm_amber
    else -> R.drawable.img_realm_nebula
}

@Composable
fun PrismGemPill(gems: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = CardGlass.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, VelqoraTurquoise.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Diamond,
                contentDescription = "Prism Gems",
                tint = VelqoraTurquoise,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = gems.toString(),
                fontFamily = com.example.ui.theme.LalezarFontFamily,
                fontSize = androidx.compose.ui.unit.TextUnit(19f, androidx.compose.ui.unit.TextUnitType.Sp),
                color = SoftWhite
            )
        }
    }
}

@Composable
fun StarRow(stars: Int, size: Dp = 18.dp, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { idx ->
            Icon(
                imageVector = if (idx < stars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                contentDescription = null,
                tint = if (idx < stars) StarGold else Color.White.copy(alpha = 0.35f),
                modifier = Modifier.size(size)
            )
        }
    }
}

@Composable
fun AmbientFloatingParticles(
    accentColor: Color = VelqoraTurquoise,
    secondaryColor: Color = VelqoraLavender,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "particles")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val count = 18
        for (i in 0 until count) {
            val seedX = ((i * 73) % 100) / 100f
            val seedY = ((i * 41) % 100) / 100f
            val y = ((seedY - phase * (0.45f + (i % 4) * 0.1f)) % 1f + 1f) % 1f * h
            val x = seedX * w + sin((phase * 6.28f + i).toDouble()).toFloat() * 14f
            val radius = 2.5f + (i % 3) * 1.8f
            val color = if (i % 3 == 0) accentColor else if (i % 3 == 1) secondaryColor else VelqoraAmber
            drawCircle(color = color.copy(alpha = 0.25f + (i % 3) * 0.12f), radius = radius, center = Offset(x, y))
        }
    }
}

@Composable
fun FacetedPrismEmblem(modifier: Modifier = Modifier) {
    val pulse by rememberInfiniteTransition(label = "emblem").animateFloat(
        initialValue = 0.85f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(2400), RepeatMode.Reverse),
        label = "pulse"
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension * 0.42f
            // Soft aura glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        VelqoraTurquoise.copy(alpha = 0.48f * pulse),
                        VelqoraLavender.copy(alpha = 0.2f * pulse),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = r * 1.38f
                ),
                radius = r * 1.38f,
                center = Offset(cx, cy)
            )
            // Outer diamond crystal
            val diamond = Path().apply {
                moveTo(cx, cy - r)
                lineTo(cx + r * 0.78f, cy)
                lineTo(cx, cy + r)
                lineTo(cx - r * 0.78f, cy)
                close()
            }
            drawPath(
                path = diamond,
                brush = Brush.linearGradient(
                    colors = listOf(VelqoraTurquoise, VelqoraLavender, VelqoraAmber),
                    start = Offset(cx - r, cy - r),
                    end = Offset(cx + r, cy + r)
                )
            )
            // Inner bright facet
            val inner = Path().apply {
                moveTo(cx, cy - r * 0.56f)
                lineTo(cx + r * 0.44f, cy)
                lineTo(cx, cy + r * 0.56f)
                lineTo(cx - r * 0.44f, cy)
                close()
            }
            drawPath(path = inner, color = Color.White.copy(alpha = 0.36f))
            drawPath(path = diamond, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = 2.5f))
        }
    }
}

@Composable
fun VelqoraBottomNav(
    current: AppScreen,
    lang: AppLanguage,
    hasDailyBadge: Boolean,
    onSelect: (AppScreen) -> Unit
) {
    Surface(
        color = ObsidianNavy.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, CardBorder.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            modifier = Modifier.height(68.dp)
        ) {
            val items = listOf(
                Triple(AppScreen.HOME, "nav_home", Icons.Filled.Home to Icons.Outlined.Home),
                Triple(AppScreen.WORLD_MAP, "nav_map", Icons.Filled.Map to Icons.Outlined.Map),
                Triple(AppScreen.SHOP, "nav_shop", Icons.Filled.Storefront to Icons.Outlined.Storefront),
                Triple(AppScreen.PROGRESS_HUB, "nav_hub", Icons.Filled.CardGiftcard to Icons.Outlined.CardGiftcard)
            )
            items.forEach { (screen, labelKey, icons) ->
                val selected = current == screen
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelect(screen) },
                    modifier = Modifier.testTag("nav_${screen.name.lowercase()}"),
                    icon = {
                        Box {
                            Icon(
                                imageVector = if (selected) icons.first else icons.second,
                                contentDescription = Localization.t(labelKey, lang),
                                modifier = Modifier.size(24.dp)
                            )
                            if (screen == AppScreen.PROGRESS_HUB && hasDailyBadge) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .align(Alignment.TopEnd)
                                        .background(StarGold, RoundedCornerShape(50))
                                )
                            }
                        }
                    },
                    label = {
                        Text(
                            text = Localization.t(labelKey, lang),
                            fontFamily = com.example.ui.theme.LalezarFontFamily,
                            fontSize = androidx.compose.ui.unit.TextUnit(14f, androidx.compose.ui.unit.TextUnitType.Sp),
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepSpace,
                        selectedTextColor = VelqoraTurquoise,
                        indicatorColor = VelqoraTurquoise,
                        unselectedIconColor = SoftWhite.copy(alpha = 0.65f),
                        unselectedTextColor = SoftWhite.copy(alpha = 0.65f)
                    )
                )
            }
        }
    }
}
