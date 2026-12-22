package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ContentCopy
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LocalizedStrings
import com.example.ui.EksViewModel
import com.example.ui.components.AutoBonusOfferBanner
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
    val access by viewModel.accessStatus.collectAsStateWithLifecycle()
    val myPayments by viewModel.myPayments.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current

    var bonusCode by remember { mutableStateOf("") }
    var provider by remember { mutableStateOf("Airtel Money") }
    var payerPhone by remember { mutableStateOf("") }
    var referenceCode by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Active Auto-Bonus Banner
        AutoBonusOfferBanner(
            settings = settings,
            onClaimCode = { viewModel.redeemBonusCode(it) }
        )

        // Status Card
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
                text = "${settings.priceTzs} ${settings.currency}  •  ${settings.telebirrPriceBirr} Birr",
                style = MaterialTheme.typography.displayMedium,
                color = IvoryText
            )
            Text(
                text = "per ${settings.planDurationDays} Days (Airtel Money / Telebirr)",
                style = MaterialTheme.typography.labelMedium,
                color = ChampagneGoldBright
            )
            Text(
                text = settings.paymentTerms,
                style = MaterialTheme.typography.bodyMedium,
                color = ParchmentMuted
            )
        }

        // Bonus / Lifetime Code Redemption Card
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
                text = "Have a promotional or Lifetime Premium bonus code? Enter it below to unlock immediately.",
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

        // Payment Method Cards (Copyable Airtel Money + Telebirr)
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
                Text("Pay via Mobile Money", style = MaterialTheme.typography.titleLarge, color = IvoryText)
            }

            PaymentNumberRow(
                label = "Airtel Money (Tanzania) • ${settings.priceTzs} ${settings.currency}",
                number = settings.airtelNumber,
                accent = CrimsonAlert,
                onCopy = {
                    clipboard.setText(AnnotatedString(settings.airtelNumber))
                    viewModel.showToast("Copied Airtel Money number: ${settings.airtelNumber}")
                }
            )
            PaymentNumberRow(
                label = "Telebirr (Ethiopia) • ${settings.telebirrPriceBirr} Birr",
                number = settings.telebirrNumber,
                accent = StudioTeal,
                onCopy = {
                    clipboard.setText(AnnotatedString(settings.telebirrNumber))
                    viewModel.showToast("Copied Telebirr number: ${settings.telebirrNumber}")
                }
            )

            Text("Submit Payment Confirmation", style = MaterialTheme.typography.titleMedium, color = ChampagneGoldBright)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Airtel Money", "Telebirr").forEach { method ->
                    FilterChip(
                        selected = provider == method,
                        onClick = { provider = method },
                        label = { Text(method) }
                    )
                }
            }
            OutlinedTextField(
                value = payerPhone,
                onValueChange = { payerPhone = it },
                label = { Text("Your Phone Number") },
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
                    viewModel.submitPayment(provider, payerPhone, referenceCode)
                    referenceCode = ""
                },
                enabled = payerPhone.trim().length >= 5 && referenceCode.trim().length >= 3,
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_payment_button")
            ) {
                Text(strings.subscribeNow)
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
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = accent)
            Text(number, style = MaterialTheme.typography.titleMedium, color = IvoryText)
        }
        IconButton(onClick = onCopy) {
            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy $label number", tint = IvoryText)
        }
    }
}
