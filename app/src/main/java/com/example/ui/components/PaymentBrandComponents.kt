package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.DEFAULT_AIRTEL_NUMBER
import com.example.data.DEFAULT_LIFETIME_PRICE_BIRR
import com.example.data.DEFAULT_LIFETIME_PRICE_TZS
import com.example.data.DEFAULT_PRICE_TZS
import com.example.data.DEFAULT_TELEBIRR_NUMBER
import com.example.data.DEFAULT_TELEBIRR_PRICE_BIRR
import com.example.data.PaymentMethodConfig
import com.example.data.defaultPaymentMethods
import com.example.data.formatCurrencyAmount
import com.example.data.lifetimePriceFor
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.StudioTeal

val AirtelRed = Color(0xFFE40000)
val TelebirrBlue = Color(0xFF0086CE)

fun paymentAccentColor(providerName: String): Color = when {
    providerName.contains("airtel", ignoreCase = true) -> AirtelRed
    providerName.contains("telebirr", ignoreCase = true) -> TelebirrBlue
    else -> ChampagneGold
}

@Composable
fun PaymentProviderIcon(
    providerName: String,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val resId = when {
        providerName.contains("airtel", ignoreCase = true) -> R.drawable.ic_airtel_money
        providerName.contains("telebirr", ignoreCase = true) -> R.drawable.ic_telebirr
        else -> null
    }
    if (resId != null) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = "$providerName logo",
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(10.dp))
        )
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(10.dp))
                .background(ChampagneGold.copy(alpha = 0.2f))
                .border(1.dp, ChampagneGold.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.AccountBalanceWallet,
                contentDescription = providerName,
                tint = ChampagneGoldBright,
                modifier = Modifier.size(size * 0.56f)
            )
        }
    }
}

/**
 * Clickable plan card used for Monthly & Lifetime selection on both the Unlock Premium dialog
 * and SubscriptionScreen.
 */
@Composable
fun SubscriptionPlanCard(
    title: String,
    subtitle: String,
    badgeText: String?,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent.copy(alpha = 0.16f) else ObsidianSurface)
            .border(
                width = if (selected) 1.6.dp else 1.dp,
                color = if (selected) accent else ObsidianBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
            .let { if (testTag.isNotBlank()) it.testTag(testTag) else it },
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = if (selected) accent else IvoryText)
            if (!badgeText.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(accent.copy(alpha = 0.22f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(badgeText, style = MaterialTheme.typography.labelSmall, color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ParchmentMuted)
    }
}

/**
 * Clickable payment provider selector tile featuring the company icon.
 * Clicking reveals the exact amount & payment contact for the chosen subscription plan.
 */
@Composable
fun PaymentProviderTile(
    method: PaymentMethodConfig,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = paymentAccentColor(method.name)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent.copy(alpha = 0.18f) else ObsidianSurfaceHigh)
            .border(
                width = if (selected) 1.8.dp else 1.dp,
                color = if (selected) accent else ObsidianBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp)
            .testTag("pay_provider_${method.id}")
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Selected",
                tint = accent,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PaymentProviderIcon(providerName = method.name, size = 44.dp)
            Text(
                text = method.name,
                style = MaterialTheme.typography.titleSmall,
                color = IvoryText,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                text = if (selected) "Selected" else method.country.ifBlank { "Tap for amount" },
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) accent else ParchmentMuted,
                maxLines = 1
            )
        }
    }
}

/**
 * Animated amount + phone number reveal card shown ONLY after the user taps a payment provider.
 */
@Composable
fun SelectedPaymentAmountCard(
    method: PaymentMethodConfig,
    planLabel: String,
    baseAmount: Long,
    finalAmount: Long,
    onCopyNumber: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = paymentAccentColor(method.name)
    val discounted = finalAmount < baseAmount
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    listOf(accent.copy(alpha = 0.16f), ObsidianSurfaceHigh)
                )
            )
            .border(1.4.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            .padding(14.dp)
            .testTag("selected_payment_amount_card"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PaymentProviderIcon(providerName = method.name, size = 42.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text("${method.name} • $planLabel", style = MaterialTheme.typography.labelMedium, color = IvoryText)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (discounted) {
                        Text(
                            "${formatCurrencyAmount(baseAmount)} ${method.currency}",
                            style = MaterialTheme.typography.bodyMedium.copy(textDecoration = TextDecoration.LineThrough),
                            color = ParchmentMuted
                        )
                    }
                    Text(
                        "${formatCurrencyAmount(finalAmount)} ${method.currency}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampagneGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianVoid.copy(alpha = 0.65f))
                .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Send payment to:", style = MaterialTheme.typography.labelSmall, color = ParchmentMuted)
                Text(method.number, style = MaterialTheme.typography.titleMedium, color = IvoryText, fontWeight = FontWeight.Bold)
            }
            IconButton(
                onClick = { onCopyNumber(method.number) },
                modifier = Modifier.size(48.dp).testTag("copy_selected_payment_number")
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy ${method.name} number", tint = ChampagneGoldBright)
            }
        }
    }
}

/**
 * Home screen modal revealed ONLY when the user clicks "Unlock Premium".
 * Keeps payment terms and phone numbers hidden from the uncluttered Home screen until requested.
 */
@Composable
fun UnlockPremiumDetailsDialog(
    onDismiss: () -> Unit,
    onContinueToSignIn: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val methods = remember {
        defaultPaymentMethods(
            airtelNumber = DEFAULT_AIRTEL_NUMBER,
            priceTzs = DEFAULT_PRICE_TZS,
            telebirrNumber = DEFAULT_TELEBIRR_NUMBER,
            telebirrPriceBirr = DEFAULT_TELEBIRR_PRICE_BIRR
        )
    }
    var isLifetime by remember { mutableStateOf(false) }
    var selectedMethodId by remember { mutableStateOf<String?>(null) }
    var copiedNotice by remember { mutableStateOf<String?>(null) }
    val selectedMethod = methods.firstOrNull { it.id == selectedMethodId }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(22.dp),
            color = ObsidianSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ChampagneGold.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = ChampagneGoldBright)
                        Text("Unlock Premium", style = MaterialTheme.typography.headlineMedium, color = IvoryText)
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp).testTag("unlock_premium_close_button")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = IvoryText)
                    }
                }

                Text(
                    "Choose a plan below, then tap Airtel Money or Telebirr to reveal your exact amount and payment contact.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ParchmentMuted
                )

                // Plan Cards: Monthly first, Lifetime directly after Monthly
                SubscriptionPlanCard(
                    title = "Monthly Subscription",
                    subtitle = "30 days full limitless transcription, Conservatory Academy & all downloads",
                    badgeText = "MONTHLY",
                    selected = !isLifetime,
                    accent = StudioTeal,
                    onClick = { isLifetime = false },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "home_plan_monthly"
                )
                SubscriptionPlanCard(
                    title = "Lifetime Subscription",
                    subtitle = "One-time payment — permanent Premium access forever with zero renewals",
                    badgeText = "LIFETIME",
                    selected = isLifetime,
                    accent = ChampagneGoldBright,
                    onClick = { isLifetime = true },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "home_plan_lifetime"
                )

                Text(
                    "Select Payment Method (tap to view amount)",
                    style = MaterialTheme.typography.titleSmall,
                    color = IvoryText
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    methods.forEach { method ->
                        PaymentProviderTile(
                            method = method,
                            selected = selectedMethodId == method.id,
                            onClick = {
                                selectedMethodId = method.id
                                copiedNotice = null
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                AnimatedVisibility(visible = selectedMethod != null) {
                    selectedMethod?.let { m ->
                        val amount = if (isLifetime) lifetimePriceFor(m) else m.price
                        val planTitle = if (isLifetime) "Lifetime" else "Monthly (30 Days)"
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            SelectedPaymentAmountCard(
                                method = m,
                                planLabel = planTitle,
                                baseAmount = amount,
                                finalAmount = amount,
                                onCopyNumber = { num ->
                                    clipboard.setText(AnnotatedString(num))
                                    copiedNotice = "Copied ${m.name} number: $num"
                                }
                            )
                            copiedNotice?.let {
                                Text(it, style = MaterialTheme.typography.labelSmall, color = EmeraldLive)
                            }
                        }
                    }
                }

                // Benefits & Terms Summary inside Modal
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianSurfaceHigh)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PremiumFeatureLine(Icons.Filled.AutoAwesome, "Limitless full-length transcription during 7-day trial & paid Premium")
                    PremiumFeatureLine(Icons.Filled.MusicNote, "Download 44.1 kHz WAV, Piano Roll MP4, MIDI, PDF & MusicXML")
                    PremiumFeatureLine(Icons.Filled.School, "Full Conservatory Academy, 5-min lesson videos & Reharm Lab")
                    PremiumFeatureLine(Icons.Filled.CheckCircle, "After 7 days without paying, transcription is limited to the first 10s only")
                }

                Button(
                    onClick = onContinueToSignIn,
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("unlock_premium_signin_button")
                ) {
                    Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Sign In to Activate Premium", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Close", color = IvoryText)
                }
            }
        }
    }
}

@Composable
private fun PremiumFeatureLine(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(15.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = ParchmentMuted)
    }
}
