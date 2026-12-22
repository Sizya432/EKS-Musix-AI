package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LocalizedStrings
import com.example.data.activeDiscountPercent
import com.example.data.discountedPrice
import com.example.ui.EksViewModel
import com.example.ui.components.AutoBonusOfferBanner
import com.example.ui.components.TrialCountdownBanner
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.StudioTeal

@Composable
fun SubscriptionScreen(
    viewModel: EksViewModel,
    strings: LocalizedStrings
) {
    val settings by viewModel.appSettings.collectAsStateWithLifecycle()
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val access by viewModel.accessStatus.collectAsStateWithLifecycle()
    val myPayments by viewModel.myPayments.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current

    val methods = remember(settings) { settings.enabledPaymentMethods() }
    val discountPct = activeDiscountPercent(profile)

    var bonusCode by remember { mutableStateOf("") }
    var selectedMethodId by remember(methods) {
        mutableStateOf(methods.firstOrNull()?.id.orEmpty())
    }
    val selectedMethod = methods.firstOrNull { it.id == selectedMethodId } ?: methods.firstOrNull()
    var payerPhone by remember { mutableStateOf("") }
    var referenceCode by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Active Auto-Bonus / Discount Banner
        AutoBonusOfferBanner(
            settings = settings,
            onClaimCode = { viewModel.redeemBonusCode(it) }
        )

        // Live 7-Day Free Trial Countdown from Install Date
        if (access.isTrialActive) {
            TrialCountdownBanner(
                days = access.trialDaysRemaining,
                hours = access.trialHoursRemaining,
                minutes = access.trialMinutesRemaining,
                seconds = access.trialSecondsRemaining,
                startedAtMs = access.trialStartedAtMs
            )
        }

        // Active user discount badge if redeemed
        if (discountPct > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(StudioTeal.copy(alpha = 0.16f))
                    .border(1.dp, StudioTeal.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = StudioTeal)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "ACTIVE DISCOUNT: $discountPct% OFF",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioTeal
                    )
                    Text(
                        "Applied automatically to all payment options below (Code: ${profile?.activeDiscountCode.orEmpty()}).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryText
                    )
                }
            }
        }

        // Status & Dynamic Price Summary Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(listOf(Color(0xFF282012), ObsidianSurfaceHigh))
                )
                .border(1.dp, ChampagneGold.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Verified, contentDescription = null, tint = ChampagneGoldBright)
                Text(access.badgeLabel, style = MaterialTheme.typography.labelMedium, color = ChampagneGoldBright)
            }
            val headlinePrices = methods.take(3).joinToString("  •  ") { m ->
                "${discountedPrice(m.price, profile)} ${m.currency}"
            }
            Text(
                text = headlinePrices.ifBlank { "${settings.priceTzs} ${settings.currency}" },
                style = MaterialTheme.typography.displayMedium,
                color = IvoryText
            )
            Text(
                text = "per ${settings.planDurationDays} Days • Full-Length Transcription & All Exports",
                style = MaterialTheme.typography.labelMedium,
                color = ChampagneGoldBright
            )
            Text(
                text = settings.paymentTerms,
                style = MaterialTheme.typography.bodyMedium,
                color = ParchmentMuted
            )
        }

        // Bonus / Discount / Lifetime Code Redemption Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianSurface)
                .border(1.dp, StudioTeal.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = StudioTeal)
                Text(strings.redeemBonusCode, style = MaterialTheme.typography.titleLarge, color = IvoryText)
            }
            Text(
                text = "Have a free trial extension, percentage discount, or Lifetime Premium code? Apply it below.",
                style = MaterialTheme.typography.bodyMedium,
                color = ParchmentMuted
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = bonusCode,
                    onValueChange = { bonusCode = it.uppercase() },
                    placeholder = { Text("EKS-XXXX-XXXX") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("bonus_code_input")
                )
                Button(
                    onClick = {
                        viewModel.redeemBonusCode(bonusCode)
                        bonusCode = ""
                    },
                    enabled = bonusCode.trim().length >= 3,
                    colors = ButtonDefaults.buttonColors(containerColor = StudioTeal, contentColor = ObsidianVoid),
                    modifier = Modifier.height(52.dp).testTag("redeem_bonus_button")
                ) {
                    Text("Apply")
                }
            }
        }

        // Dynamic Payment Method Cards managed live by Admin
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianSurface)
                .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = ChampagneGoldBright)
                Text("Available Payment Methods", style = MaterialTheme.typography.titleLarge, color = IvoryText)
            }

            methods.forEachIndexed { idx, method ->
                val accent = when (idx % 3) {
                    0 -> CrimsonAlert
                    1 -> StudioTeal
                    else -> ChampagneGold
                }
                val finalPrice = discountedPrice(method.price, profile)
                PaymentNumberRow(
                    label = "${method.name}${if (method.country.isNotBlank()) " (${method.country})" else ""}",
                    number = method.number,
                    basePriceText = "${method.price} ${method.currency}",
                    finalPriceText = "$finalPrice ${method.currency}",
                    discounted = discountPct > 0 && finalPrice < method.price,
                    accent = accent,
                    onCopy = {
                        clipboard.setText(AnnotatedString(method.number))
                        viewModel.showToast("Copied ${method.name} number: ${method.number}")
                    }
                )
            }

            Text("Submit Payment Confirmation", style = MaterialTheme.typography.titleMedium, color = ChampagneGoldBright)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                methods.forEach { method ->
                    FilterChip(
                        selected = selectedMethod?.id == method.id,
                        onClick = { selectedMethodId = method.id },
                        label = { Text(method.name) }
                    )
                }
            }
            OutlinedTextField(
                value = payerPhone,
                onValueChange = { payerPhone = it },
                label = { Text("Your Phone / Account") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("payer_phone_input")
            )
            OutlinedTextField(
                value = referenceCode,
                onValueChange = { referenceCode = it },
                label = { Text("Transaction ID / Reference") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("payment_ref_input")
            )
            Button(
                onClick = {
                    val chosen = selectedMethod ?: return@Button
                    viewModel.submitPayment(chosen, payerPhone, referenceCode)
                    referenceCode = ""
                },
                enabled = selectedMethod != null && payerPhone.trim().length >= 5 && referenceCode.trim().length >= 3,
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_payment_button")
            ) {
                val payLabel = selectedMethod?.let {
                    "${strings.subscribeNow} (${discountedPrice(it.price, profile)} ${it.currency})"
                } ?: strings.subscribeNow
                Text(payLabel)
            }
        }

        // User's submission history
        if (myPayments.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(ObsidianSurfaceHigh)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Your Payment Submissions", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                myPayments.forEach { p ->
                    val statusColor = when (p.status) {
                        "approved" -> EmeraldLive
                        "rejected" -> CrimsonAlert
                        else -> ChampagneGoldBright
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            val displayCurrency = p.currency.ifBlank { if (p.provider == "Telebirr") "Birr" else "TZS" }
                            Text("${p.provider} • ${p.referenceCode}", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                            Text("${p.amountTzs} $displayCurrency • ${p.payerPhone}", style = MaterialTheme.typography.labelSmall, color = ParchmentMuted)
                        }
                        Text(p.status.uppercase(), style = MaterialTheme.typography.labelMedium, color = statusColor)
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun PaymentNumberRow(
    label: String,
    number: String,
    basePriceText: String,
    finalPriceText: String,
    discounted: Boolean,
    accent: Color,
    onCopy: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianSurfaceHigh)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = accent)
                if (discounted) {
                    Text(
                        basePriceText,
                        style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                        color = ParchmentMuted
                    )
                }
                Text(finalPriceText, style = MaterialTheme.typography.labelMedium, color = ChampagneGoldBright)
            }
            Text(number, style = MaterialTheme.typography.titleMedium, color = IvoryText)
        }
        IconButton(onClick = onCopy) {
            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy $label number", tint = IvoryText)
        }
    }
}
