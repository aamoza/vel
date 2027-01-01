package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SaveData
import com.example.model.AppLanguage
import com.example.model.BoosterType
import com.example.model.GemShopBoosterOffer
import com.example.model.Localization
import com.example.model.StoreCatalog
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardGlass
import com.example.ui.theme.DeepSpace
import com.example.ui.theme.MutedBlue
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.StarGold
import com.example.ui.theme.VelqoraAmber
import com.example.ui.theme.VelqoraCoral
import com.example.ui.theme.VelqoraLavender
import com.example.ui.theme.VelqoraMint
import com.example.ui.theme.VelqoraTurquoise

@Composable
fun ShopScreen(
    save: SaveData,
    onBuyWithGems: (GemShopBoosterOffer) -> Unit,
    onAttemptRealPurchase: (String) -> Unit
) {
    val lang = save.language
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ObsidianNavy, DeepSpace)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(Localization.t("shop", lang), style = MaterialTheme.typography.headlineMedium, color = SoftWhite)
            PrismGemPill(gems = save.gems)
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            item {
                Text(
                    text = Localization.t("boosters", lang),
                    style = MaterialTheme.typography.titleLarge,
                    color = VelqoraTurquoise
                )
            }
            items(StoreCatalog.gemBoosterOffers, key = { it.id }) { offer ->
                val icon = when (offer.boosterType) {
                    BoosterType.EXTRA_MOVES -> Icons.Filled.AddCircle
                    BoosterType.CRYSTAL_BOMB -> Icons.Filled.LocalFireDepartment
                    BoosterType.LIGHT_BEAM -> Icons.Filled.Bolt
                    BoosterType.RAINBOW_CORE -> Icons.Filled.AutoAwesome
                    BoosterType.SHUFFLE -> Icons.Filled.Shuffle
                    null -> Icons.Filled.CardGiftcard
                }
                val color = when (offer.boosterType) {
                    BoosterType.EXTRA_MOVES -> VelqoraMint
                    BoosterType.CRYSTAL_BOMB -> VelqoraAmber
                    BoosterType.LIGHT_BEAM -> VelqoraTurquoise
                    BoosterType.RAINBOW_CORE -> VelqoraLavender
                    BoosterType.SHUFFLE -> VelqoraCoral
                    null -> StarGold
                }
                val title = if (offer.isChest) Localization.t("reward_chest", lang)
                else Localization.boosterName(offer.boosterType!!, lang)

                val owned = when (offer.boosterType) {
                    BoosterType.EXTRA_MOVES -> save.boosters.extraMoves
                    BoosterType.CRYSTAL_BOMB -> save.boosters.crystalBomb
                    BoosterType.LIGHT_BEAM -> save.boosters.lightBeam
                    BoosterType.RAINBOW_CORE -> save.boosters.rainbowCore
                    BoosterType.SHUFFLE -> save.boosters.shuffle
                    null -> null
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CardGlass.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(30.dp))
                            Column {
                                Text(title, style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                                if (owned != null) {
                                    Text(
                                        text = if (lang == AppLanguage.FA) "موجودی: $owned" else "Owned: $owned",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedBlue
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = { onBuyWithGems(offer) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = DeepSpace),
                            modifier = Modifier.testTag("buy_${offer.id}")
                        ) {
                            Icon(Icons.Filled.Diamond, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${offer.gemCost}", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = Localization.t("store_packs", lang),
                    style = MaterialTheme.typography.titleLarge,
                    color = VelqoraAmber
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianNavy.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, VelqoraAmber.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = VelqoraAmber, modifier = Modifier.size(20.dp))
                        Text(
                            text = Localization.t("store_adapter_note", lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedBlue
                        )
                    }
                }
            }

            items(StoreCatalog.realMoneyPacks, key = { it.sku }) { pack ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CardGlass.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, CardBorder.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (lang == AppLanguage.FA) pack.titleFa else pack.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = SoftWhite
                            )
                            Text(
                                text = pack.sku,
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedBlue
                            )
                        }
                        OutlinedButton(
                            onClick = { onAttemptRealPurchase(pack.sku) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, VelqoraAmber.copy(alpha = 0.7f))
                        ) {
                            Text(Localization.t("buy", lang), color = VelqoraAmber)
                        }
                    }
                }
            }
        }
    }
}
