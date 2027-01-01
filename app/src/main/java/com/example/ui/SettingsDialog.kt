package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.SaveData
import com.example.model.AppLanguage
import com.example.model.Localization
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DangerRose
import com.example.ui.theme.DeepSpace
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.VelqoraTurquoise

@Composable
fun SettingsDialog(
    save: SaveData,
    showResetConfirm: Boolean,
    onDismiss: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit,
    onRequestReset: (Boolean) -> Unit,
    onConfirmReset: () -> Unit
) {
    val lang = save.language
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianNavy,
            border = BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = Localization.t("settings", lang),
                    style = MaterialTheme.typography.headlineMedium,
                    color = SoftWhite
                )

                // Music Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.MusicNote, contentDescription = null, tint = VelqoraTurquoise)
                        Text(Localization.t("music", lang), color = SoftWhite)
                    }
                    Switch(checked = save.musicEnabled, onCheckedChange = { onToggleMusic() })
                }

                // SFX Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = VelqoraTurquoise)
                        Text(Localization.t("sfx", lang), color = SoftWhite)
                    }
                    Switch(checked = save.sfxEnabled, onCheckedChange = { onToggleSfx() })
                }

                // Language Toggle (Persian RTL <-> English LTR)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Language, contentDescription = null, tint = VelqoraTurquoise)
                        Text(Localization.t("language", lang), color = SoftWhite)
                    }
                    OutlinedButton(onClick = onToggleLanguage, shape = RoundedCornerShape(12.dp)) {
                        Text(if (lang == AppLanguage.FA) "فارسی / EN" else "English / فا", color = VelqoraTurquoise)
                    }
                }

                // Verified Offline Backup indicator
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SuccessMint.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, SuccessMint.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = SuccessMint)
                        Text(Localization.t("backup_status", lang), style = MaterialTheme.typography.labelLarge, color = SuccessMint)
                    }
                }

                if (!showResetConfirm) {
                    OutlinedButton(
                        onClick = { onRequestReset(true) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DangerRose.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(Localization.t("reset_progress", lang), color = DangerRose)
                    }
                } else {
                    Text(Localization.t("reset_confirm", lang), color = DangerRose, style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { onRequestReset(false) }, modifier = Modifier.weight(1f)) {
                            Text(Localization.t("cancel", lang), color = SoftWhite)
                        }
                        Button(
                            onClick = onConfirmReset,
                            colors = ButtonDefaults.buttonColors(containerColor = DangerRose, contentColor = SoftWhite),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(Localization.t("confirm", lang))
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = VelqoraTurquoise, contentColor = DeepSpace),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(Localization.t("back", lang))
                }
            }
        }
    }
}
