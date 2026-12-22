package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccessStatus
import com.example.data.AppLanguage
import com.example.data.AppSettings
import com.example.data.LocalStrings
import com.example.data.LocalizationManager
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.StudioTeal

@Composable
fun AccessStatusPill(
    status: AccessStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = when {
        status.isLifetime -> ChampagneGold.copy(alpha = 0.2f)
        status.hasFullAccess -> EmeraldContainer
        else -> CrimsonContainer
    }
    val fg = when {
        status.isLifetime -> ChampagneGoldBright
        status.hasFullAccess -> EmeraldLive
        else -> CrimsonAlert
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = if (status.hasFullAccess) Icons.Filled.Verified else Icons.Filled.Lock,
            contentDescription = status.badgeLabel,
            tint = fg,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = status.badgeLabel,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            fontSize = 10.sp
        )
    }
}

@Composable
fun TrialCountdownBanner(
    days: Int,
    hours: Int,
    minutes: Int,
    seconds: Int,
    startedAtMs: Long,
    onUpgradeClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val urgent = days == 0
    val accent = if (urgent) CrimsonAlert else ChampagneGoldBright
    val bgBrush = if (urgent) {
        Brush.horizontalGradient(listOf(Color(0xFF2D1218), Color(0xFF1A121D)))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF231E12), Color(0xFF0E2126)))
    }
    val installedDateLabel = remember(startedAtMs) {
        if (startedAtMs > 0L) {
            java.text.SimpleDateFormat("MMM d", java.util.Locale.getDefault()).format(java.util.Date(startedAtMs))
        } else {
            "install day"
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgBrush)
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            .padding(12.dp)
            .testTag("trial_countdown_banner"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Filled.Timer,
                    contentDescription = s.trialCountdownTitle,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = if (urgent) s.trialEndingSoonTitle else s.trialCountdownTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontSize = 10.sp
                    )
                    Text(
                        text = String.format(s.trialCountingFrom, installedDateLabel),
                        style = MaterialTheme.typography.labelSmall,
                        color = ParchmentMuted,
                        fontSize = 10.sp
                    )
                }
            }
            if (onUpgradeClick != null) {
                OutlinedButton(
                    onClick = onUpgradeClick,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("trial_countdown_upgrade_button")
                ) {
                    Text(s.premium, color = accent, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CountdownUnitTile(value = days.toString(), label = s.daysLabel, accent = accent, modifier = Modifier.weight(1f))
            CountdownUnitTile(value = String.format(java.util.Locale.US, "%02d", hours), label = s.hoursLabel, accent = accent, modifier = Modifier.weight(1f))
            CountdownUnitTile(value = String.format(java.util.Locale.US, "%02d", minutes), label = s.minutesLabel, accent = accent, modifier = Modifier.weight(1f))
            CountdownUnitTile(value = String.format(java.util.Locale.US, "%02d", seconds), label = s.secondsLabel, accent = StudioTeal, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun CountdownUnitTile(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ObsidianVoid.copy(alpha = 0.72f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = IvoryText
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontSize = 9.sp
        )
    }
}

@Composable
fun AutoBonusOfferBanner(
    settings: AppSettings,
    onClaimCode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val now = System.currentTimeMillis()
    val validCampaign = settings.autoBonusEnabled &&
        settings.autoBonusCode.isNotBlank() &&
        (settings.autoBonusOfferEndsAtMs == 0L || settings.autoBonusOfferEndsAtMs > now)
    if (!validCampaign) return

    val remHours = if (settings.autoBonusOfferEndsAtMs > now) {
        ((settings.autoBonusOfferEndsAtMs - now) / 3_600_000L).coerceAtLeast(1L)
    } else 0L

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF2B2110), Color(0xFF102A2E))
                )
            )
            .border(1.dp, ChampagneGold.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.CardGiftcard,
            contentDescription = "Bonus code offer",
            tint = ChampagneGoldBright,
            modifier = Modifier.size(28.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            val isDiscount = settings.autoBonusType == "discount"
            val offerTag = if (isDiscount) "${settings.autoBonusPercent}% OFF DISCOUNT" else "FREE +${settings.autoBonusGrantDays}d BONUS"
            Text(
                text = "$offerTag • ${if (remHours > 0) "${remHours}h left" else "Active"}",
                style = MaterialTheme.typography.labelMedium,
                color = ChampagneGoldBright,
                fontSize = 10.sp
            )
            Text(
                text = settings.autoBonusMessage.ifBlank {
                    if (isDiscount) {
                        "Claim ${settings.autoBonusCode} for ${settings.autoBonusPercent}% OFF Premium!"
                    } else {
                        "Claim ${settings.autoBonusCode} for +${settings.autoBonusGrantDays} days FREE Premium!"
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = IvoryText
            )
        }
        val s = LocalStrings.current
        Button(
            onClick = { onClaimCode(settings.autoBonusCode) },
            colors = ButtonDefaults.buttonColors(
                containerColor = ChampagneGold,
                contentColor = ObsidianVoid
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .height(48.dp)
                .testTag("claim_auto_bonus_button")
        ) {
            Text(s.claimLabel, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun ExportActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    locked: Boolean,
    accent: Color = ChampagneGold,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianSurfaceHigh)
            .border(1.dp, if (locked) CrimsonAlert.copy(alpha = 0.35f) else accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background((if (locked) CrimsonAlert else accent).copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (locked) Icons.Filled.Lock else icon,
                contentDescription = title,
                tint = if (locked) CrimsonAlert else accent,
                modifier = Modifier.size(20.dp)
            )
        }
        val s = LocalStrings.current
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = IvoryText
            )
            Text(
                text = if (locked) s.premiumRequiredToDownload else subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = if (locked) CrimsonAlert else ParchmentMuted
            )
        }
        Text(
            text = if (locked) s.unlockLabel else s.exportLabel,
            style = MaterialTheme.typography.labelMedium,
            color = if (locked) CrimsonAlert else accent
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalLanguagePickerSheet(
    selectedCode: String,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) LocalizationManager.globalLanguages
        else LocalizationManager.globalLanguages.filter {
            it.name.lowercase().contains(q) ||
                it.nativeName.lowercase().contains(q) ||
                it.code.lowercase().contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            val s = LocalStrings.current
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${s.globalLanguagesTitle} (${LocalizationManager.globalLanguages.size})",
                    style = MaterialTheme.typography.headlineMedium,
                    color = IvoryText
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = s.closeLabel, tint = ParchmentMuted)
                }
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(s.searchLanguageHint) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
                    .testTag("language_search_input")
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(filtered, key = { it.code }) { lang ->
                    val isSelected = lang.code == selectedCode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) ChampagneGold.copy(alpha = 0.16f) else Color.Transparent)
                            .clickable {
                                onSelect(lang)
                                onDismiss()
                            }
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = lang.nativeName,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSelected) ChampagneGoldBright else IvoryText
                            )
                            Text(
                                text = "${lang.name} • ${lang.code.uppercase()}${if (lang.isRtl) " • RTL" else ""}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ParchmentMuted
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Selected",
                                tint = ChampagneGoldBright
                            )
                        }
                    }
                }
            }
        }
    }
}
