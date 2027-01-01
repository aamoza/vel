package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SaveData
import com.example.engine.LevelCatalog
import com.example.model.Localization
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DeepSpace
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarGoldDeep
import com.example.ui.theme.VelqoraAmber
import com.example.ui.theme.VelqoraCoral
import com.example.ui.theme.VelqoraLavender
import com.example.ui.theme.VelqoraMint
import com.example.ui.theme.VelqoraSapphire
import com.example.ui.theme.VelqoraTurquoise
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeScreen(
    save: SaveData,
    canClaimDaily: Boolean,
    onContinueLevel: (Int) -> Unit,
    onOpenWorldMap: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenHub: () -> Unit,
    onOpenSettings: () -> Unit,
    onQuickToggleSound: () -> Unit
) {
    val lang = save.language
    val activeLevel = save.unlockedLevel.coerceIn(1, LevelCatalog.TOTAL_LEVELS)
    val realm = LevelCatalog.realmForLevel(activeLevel)
    val realmAccent = Color(realm.accentHex)
    val isAudioOn = save.musicEnabled || save.sfxEnabled

    val infinite = rememberInfiniteTransition(label = "home_fx")
    val floatY by infinite.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "floatY"
    )
    val auraSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Restart),
        label = "auraSpin"
    )
    val shimmerAlpha by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "shimmer"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Rich full-bleed floating crystal citadel background
        LocalArtImage(
            resId = R.drawable.img_velqora_hero,
            contentDescription = "Velqora Citadel",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Layered fantasy twilight atmosphere
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to DeepSpace.copy(alpha = 0.68f),
                        0.32f to Color(0xFF0C1C44).copy(alpha = 0.36f),
                        0.62f to DeepSpace.copy(alpha = 0.72f),
                        1.0f to DeepSpace.copy(alpha = 0.96f)
                    )
                )
        )

        // Ambient floating prism motes
        AmbientFloatingParticles(
            accentColor = realmAccent,
            secondaryColor = VelqoraLavender
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 92.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top HUD bar: Big Gems + Stars + Quick Sound & Daily Gift pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Gems Pill (bold, high contrast)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF0B193B).copy(alpha = 0.90f),
                        border = BorderStroke(1.5.dp, VelqoraTurquoise.copy(alpha = 0.85f)),
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Diamond, contentDescription = null, tint = VelqoraTurquoise, modifier = Modifier.size(20.dp))
                            Text(
                                text = "${save.gems}",
                                fontFamily = LalezarFontFamily,
                                fontSize = 19.sp,
                                color = SoftWhite
                            )
                        }
                    }

                    // Stars Pill
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF0B193B).copy(alpha = 0.90f),
                        border = BorderStroke(1.5.dp, StarGold.copy(alpha = 0.85f)),
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(20.dp))
                            Text(
                                text = "${save.totalStars}",
                                fontFamily = LalezarFontFamily,
                                fontSize = 19.sp,
                                color = SoftWhite
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Daily Gift quick badge
                    Box {
                        IconButton(
                            onClick = onOpenHub,
                            modifier = Modifier
                                .background(Color(0xFF0B193B).copy(alpha = 0.88f), CircleShape)
                                .border(1.5.dp, StarGold.copy(alpha = 0.75f), CircleShape)
                                .testTag("home_daily_icon")
                        ) {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = Localization.t("daily_rewards", lang), tint = StarGold)
                        }
                        if (canClaimDaily) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .align(Alignment.TopEnd)
                                    .background(VelqoraCoral, CircleShape)
                                    .border(1.5.dp, SoftWhite, CircleShape)
                            )
                        }
                    }

                    // Quick Sound Mute / Unmute toggle right on Main Menu
                    IconButton(
                        onClick = onQuickToggleSound,
                        modifier = Modifier
                            .background(Color(0xFF0B193B).copy(alpha = 0.88f), CircleShape)
                            .border(
                                1.5.dp,
                                (if (isAudioOn) VelqoraMint else VelqoraCoral).copy(alpha = 0.8f),
                                CircleShape
                            )
                            .testTag("home_sound_toggle")
                    ) {
                        Icon(
                            imageVector = if (isAudioOn) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                            contentDescription = Localization.t(if (isAudioOn) "sound_on" else "sound_off", lang),
                            tint = if (isAudioOn) VelqoraMint else VelqoraCoral
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Grand Animated Fantasy Crest + Orbiting Gems
            Box(
                modifier = Modifier
                    .size(156.dp)
                    .offset(y = floatY.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = size.minDimension * 0.44f

                    // Luminous radial aura
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                VelqoraTurquoise.copy(alpha = 0.55f * shimmerAlpha),
                                VelqoraLavender.copy(alpha = 0.30f * shimmerAlpha),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = r * 1.4f
                        ),
                        radius = r * 1.4f,
                        center = Offset(cx, cy)
                    )

                    // Arcane golden ring
                    drawCircle(
                        color = StarGold.copy(alpha = 0.58f),
                        radius = r * 1.05f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 3f)
                    )

                    // Orbiting prism gems
                    val gemColors = listOf(VelqoraTurquoise, VelqoraCoral, VelqoraLavender, VelqoraAmber, VelqoraMint, VelqoraSapphire)
                    gemColors.forEachIndexed { idx, col ->
                        val angleRad = Math.toRadians((auraSpin + idx * 60.0))
                        val gx = cx + (cos(angleRad) * r * 1.05f).toFloat()
                        val gy = cy + (sin(angleRad) * r * 1.05f).toFloat()
                        drawCircle(color = col.copy(alpha = 0.95f), radius = 10f, center = Offset(gx, gy))
                        drawCircle(color = Color.White, radius = 4f, center = Offset(gx - 2f, gy - 2f))
                    }

                    // Central Grand Faceted Prism Crystal
                    val outer = Path().apply {
                        moveTo(cx, cy - r * 0.88f)
                        lineTo(cx + r * 0.66f, cy)
                        lineTo(cx, cy + r * 0.88f)
                        lineTo(cx - r * 0.66f, cy)
                        close()
                    }
                    drawPath(
                        path = outer,
                        brush = Brush.linearGradient(
                            listOf(VelqoraTurquoise, VelqoraLavender, VelqoraAmber),
                            start = Offset(cx - r * 0.5f, cy - r * 0.8f),
                            end = Offset(cx + r * 0.6f, cy + r * 0.8f)
                        )
                    )
                    // Inner gleaming crown facet
                    val innerTop = Path().apply {
                        moveTo(cx, cy - r * 0.88f)
                        lineTo(cx + r * 0.30f, cy - r * 0.12f)
                        lineTo(cx - r * 0.30f, cy - r * 0.12f)
                        close()
                    }
                    drawPath(path = innerTop, color = Color.White.copy(alpha = 0.45f))
                    val innerBot = Path().apply {
                        moveTo(cx, cy + r * 0.88f)
                        lineTo(cx + r * 0.30f, cy - r * 0.12f)
                        lineTo(cx - r * 0.30f, cy - r * 0.12f)
                        close()
                    }
                    drawPath(path = innerBot, color = Color.White.copy(alpha = 0.22f))
                    drawPath(path = outer, color = StarGold.copy(alpha = 0.92f), style = Stroke(width = 4.5f))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Hero Golden-Rimmed Title "VELQORA"
            Text(
                text = "VELQORA",
                style = TextStyle(
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 48.sp,
                    letterSpacing = 6.sp,
                    color = SoftWhite,
                    shadow = Shadow(
                        color = VelqoraTurquoise.copy(alpha = 0.85f),
                        offset = Offset(0f, 4f),
                        blurRadius = 22f
                    )
                ),
                textAlign = TextAlign.Center
            )
            Text(
                text = Localization.t("tagline", lang),
                fontFamily = LalezarFontFamily,
                fontSize = 22.sp,
                color = StarGold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Current progress ribbon pill
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF0A1838).copy(alpha = 0.88f),
                border = BorderStroke(1.5.dp, realmAccent.copy(alpha = 0.7f))
            ) {
                Text(
                    text = "${Localization.t("level", lang)} $activeLevel  •  ${Localization.realmName(realm.key, lang)}",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = SoftWhite,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // PRIMARY HERO BUTTON: شروع بازی (Start Game)
            BeveledFantasyButton(
                label = Localization.t("start_game", lang),
                subLabel = "${Localization.t("level", lang)} $activeLevel / 1000",
                icon = Icons.Filled.PlayArrow,
                topColor = Color(0xFF42F5DE),
                bottomColor = Color(0xFF0EA3A5),
                borderColor = StarGold,
                contentColor = DeepSpace,
                height = 72.dp,
                isPrimary = true,
                testTag = "play_continue_button",
                onClick = { onContinueLevel(activeLevel) }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // SECONDARY BUTTON: نقشه قلمروها (World Map)
            BeveledFantasyButton(
                label = Localization.t("realms", lang),
                subLabel = if (lang == com.example.model.AppLanguage.FA) "مسیر زنجیره‌ای ۱۰ قلمرو" else "10 Connected Realm Paths",
                icon = Icons.Filled.Map,
                topColor = Color(0xFF28488E),
                bottomColor = Color(0xFF132652),
                borderColor = VelqoraTurquoise.copy(alpha = 0.85f),
                contentColor = SoftWhite,
                height = 62.dp,
                testTag = "open_realms_button",
                onClick = onOpenWorldMap
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ROW OF TWO BOLD BUTTONS: فروشگاه جواهرات + تنظیمات صدا
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BeveledFantasySquareButton(
                    label = Localization.t("gem_shop", lang),
                    icon = Icons.Filled.Storefront,
                    topColor = Color(0xFF5D3B8E),
                    bottomColor = Color(0xFF2E1B52),
                    borderColor = VelqoraLavender,
                    iconTint = StarGold,
                    modifier = Modifier.weight(1f),
                    testTag = "open_shop_button",
                    onClick = onOpenShop
                )
                BeveledFantasySquareButton(
                    label = Localization.t("sound_settings", lang),
                    icon = Icons.Filled.Tune,
                    topColor = Color(0xFF274569),
                    bottomColor = Color(0xFF13263E),
                    borderColor = VelqoraAmber,
                    iconTint = VelqoraAmber,
                    modifier = Modifier.weight(1f),
                    testTag = "settings_button",
                    onClick = onOpenSettings
                )
            }
        }
    }
}

@Composable
private fun BeveledFantasyButton(
    label: String,
    subLabel: String,
    icon: ImageVector,
    topColor: Color,
    bottomColor: Color,
    borderColor: Color,
    contentColor: Color,
    height: androidx.compose.ui.unit.Dp,
    isPrimary: Boolean = false,
    testTag: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .shadow(elevation = if (isPrimary) 14.dp else 8.dp, shape = shape, spotColor = borderColor)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(
                width = if (isPrimary) 2.5.dp else 1.8.dp,
                brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.85f), borderColor, StarGoldDeep)),
                shape = shape
            )
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = Color.White),
                onClick = onClick
            )
            .testTag(testTag)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        // Glossy top sheen bar
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(0.92f)
                .height(height * 0.30f)
                .offset(y = 3.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = if (isPrimary) 0.28f else 0.14f))
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isPrimary) contentColor else borderColor,
                modifier = Modifier.size(if (isPrimary) 36.dp else 30.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = label,
                    fontFamily = LalezarFontFamily,
                    fontSize = if (isPrimary) 27.sp else 23.sp,
                    color = contentColor,
                    maxLines = 1
                )
                Text(
                    text = subLabel,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = contentColor.copy(alpha = if (isPrimary) 0.82f else 0.78f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun BeveledFantasySquareButton(
    label: String,
    icon: ImageVector,
    topColor: Color,
    bottomColor: Color,
    borderColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .height(92.dp)
            .shadow(elevation = 8.dp, shape = shape, spotColor = borderColor)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(
                width = 1.8.dp,
                brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.7f), borderColor)),
                shape = shape
            )
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = Color.White),
                onClick = onClick
            )
            .testTag(testTag)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(0.86f)
                .height(22.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.14f))
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(30.dp))
            Text(
                text = label,
                fontFamily = LalezarFontFamily,
                fontSize = 19.sp,
                color = SoftWhite,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}
