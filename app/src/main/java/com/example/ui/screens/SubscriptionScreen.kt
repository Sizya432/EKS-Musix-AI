package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LocalizedStrings
import com.example.data.activeDiscountPercent
import com.example.data.discountedPrice
import com.example.data.formatCurrencyAmount
import com.example.data.lifetimePriceFor
import com.example.ui.EksViewModel
import com.example.ui.components.AutoBonusOfferBanner
import com.example.ui.components.PaymentProviderIcon
import com.example.ui.components.PaymentProviderTile
import com.example.ui.components.SelectedPaymentAmountCard
import com.example.ui.components.SubscriptionPlanCard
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
    var isLifetime by remember { mutableStateOf(false) }
    var selectedMethodId by remember { mutableStateOf<String?>(null) }
    val selectedMethod = methods.firstOrNull { it.id == selectedMethodId }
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
            Text(
                text = if (isLifetime) "Lifetime Premium" else "Monthly Premium",
                style = MaterialTheme.typography.displayMedium,
                color = IvoryText
            )
            Text(
                text = "Choose Monthly or Lifetime below, then tap Airtel Money or Telebirr to view your exact amount.",
                style = MaterialTheme.typography.bodyMedium,
                color = ParchmentMuted
            )
            Text(
                text = settings.paymentTerms,
                style = MaterialTheme.typography.labelSmall,
                color = ChampagneGoldBright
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
                text = strings.bonusCodeHint,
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
                    Text(strings.applyLabel)
                }
            }
        }

        // Subscription Plans: Monthly first, Lifetime directly after Monthly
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
                Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = ChampagneGoldBright)
                Text("Choose Your Plan", style = MaterialTheme.typography.titleLarge, color = IvoryText)
            }
            SubscriptionPlanCard(
                title = "Monthly Subscription",
                subtitle = "${settings.planDurationDays} days limitless transcription, Academy & all downloads",
                badgeText = "MONTHLY",
                selected = !isLifetime,
                accent = StudioTeal,
                onClick = { isLifetime = false },
                modifier = Modifier.fillMaxWidth(),
                testTag = "sub_plan_monthly"
            )
            SubscriptionPlanCard(
                title = "Lifetime Subscription",
                subtitle = "One-time payment — permanent Premium access forever with zero renewals",
                badgeText = "LIFETIME",
                selected = isLifetime,
                accent = ChampagneGoldBright,
                onClick = { isLifetime = true },
                modifier = Modifier.fillMaxWidth(),
                testTag = "sub_plan_lifetime"
            )
        }

        // Dynamic Payment Method Selector with Company Icons & Click-to-Reveal Amount
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianSurface)
                .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = ChampagneGoldBright)
                Text(strings.availablePayments, style = MaterialTheme.typography.titleLarge, color = IvoryText)
            }
            Text(
                "Tap a payment provider below to reveal the exact amount and account number.",
                style = MaterialTheme.typography.bodyMedium,
                color = ParchmentMuted
            )

            methods.chunked(2).forEach { rowMethods ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowMethods.forEach { method ->
                        PaymentProviderTile(
                            method = method,
                            selected = selectedMethodId == method.id,
                            onClick = { selectedMethodId = method.id },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowMethods.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            AnimatedVisibility(visible = selectedMethod != null) {
                selectedMethod?.let { m ->
                    val baseAmount = if (isLifetime) lifetimePriceFor(m) else m.price
                    val finalAmount = discountedPrice(baseAmount, profile)
                    val planTitle = if (isLifetime) "Lifetime" else "Monthly (${settings.planDurationDays} Days)"
                    SelectedPaymentAmountCard(
                        method = m,
                        planLabel = planTitle,
                        baseAmount = baseAmount,
                        finalAmount = finalAmount,
                        onCopyNumber = { num ->
                            clipboard.setText(AnnotatedString(num))
                            viewModel.showToast("Copied ${m.name} number: $num")
                        }
                    )
                }
            }

            Text(strings.submitPaymentTitle, style = MaterialTheme.typography.titleMedium, color = ChampagneGoldBright)

            OutlinedTextField(
                value = payerPhone,
                onValueChange = { payerPhone = it },
                label = { Text(strings.yourPhoneLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("payer_phone_input")
            )
            OutlinedTextField(
                value = referenceCode,
                onValueChange = { referenceCode = it },
                label = { Text(strings.transactionRefLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("payment_ref_input")
            )
            Button(
                onClick = {
                    val chosen = selectedMethod ?: return@Button
                    viewModel.submitPayment(chosen, payerPhone, referenceCode, isLifetime = isLifetime)
                    referenceCode = ""
                },
                enabled = selectedMethod != null && payerPhone.trim().length >= 5 && referenceCode.trim().length >= 3,
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_payment_button")
            ) {
                val payLabel = selectedMethod?.let { m ->
                    val baseAmount = if (isLifetime) lifetimePriceFor(m) else m.price
                    val finalAmount = discountedPrice(baseAmount, profile)
                    val planWord = if (isLifetime) "Lifetime" else "Monthly"
                    "Submit $planWord Payment (${formatCurrencyAmount(finalAmount)} ${m.currency})"
                } ?: "Select a payment method above"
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
                Text(strings.paymentHistoryTitle, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                myPayments.forEach { p ->
                    val statusColor = when (p.status) {
                        "approved" -> EmeraldLive
                        "rejected" -> CrimsonAlert
                        else -> ChampagneGoldBright
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PaymentProviderIcon(providerName = p.provider, size = 32.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            val displayCurrency = p.currency.ifBlank {
                                if (p.provider.contains("telebirr", ignoreCase = true)) "Birr" else "TZS"
                            }
                            Text("${p.provider} • ${p.referenceCode}", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                            Text("${formatCurrencyAmount(p.amountTzs)} $displayCurrency • ${p.payerPhone}", style = MaterialTheme.typography.labelSmall, color = ParchmentMuted)
                        }
                        Text(p.status.uppercase(), style = MaterialTheme.typography.labelMedium, color = statusColor)
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
    }
}
