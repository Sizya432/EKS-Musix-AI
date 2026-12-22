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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.EksViewModel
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
fun AdminScreen(
    viewModel: EksViewModel
) {
    if (!viewModel.isAdmin) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Administrator access only.", style = MaterialTheme.typography.headlineMedium, color = CrimsonAlert)
        }
        return
    }

    val clipboard = LocalClipboardManager.current
    val settings by viewModel.appSettings.collectAsStateWithLifecycle()
    val bonusCodes by viewModel.adminBonusCodes.collectAsStateWithLifecycle()
    val payments by viewModel.adminPayments.collectAsStateWithLifecycle()
    val lastCode by viewModel.lastCreatedCode.collectAsStateWithLifecycle()

    var priceText by remember(settings.priceTzs) { mutableStateOf(settings.priceTzs.toString()) }
    var currencyText by remember(settings.currency) { mutableStateOf(settings.currency) }
    var planDaysText by remember(settings.planDurationDays) { mutableStateOf(settings.planDurationDays.toString()) }
    var airtelText by remember(settings.airtelNumber) { mutableStateOf(settings.airtelNumber) }
    var telebirrText by remember(settings.telebirrNumber) { mutableStateOf(settings.telebirrNumber) }
    var telebirrPriceText by remember(settings.telebirrPriceBirr) { mutableStateOf(settings.telebirrPriceBirr.toString()) }
    var termsText by remember(settings.paymentTerms) { mutableStateOf(settings.paymentTerms) }
    var previewSecText by remember(settings.expiredPreviewSeconds) { mutableStateOf(settings.expiredPreviewSeconds.toString()) }

    var autoEnabled by remember(settings.autoBonusEnabled) { mutableStateOf(settings.autoBonusEnabled) }
    var autoGrantDays by remember { mutableStateOf(settings.autoBonusGrantDays.coerceAtLeast(1L).toString()) }
    var autoSpanHours by remember { mutableStateOf("24") }
    var autoMessage by remember(settings.autoBonusMessage) { mutableStateOf(settings.autoBonusMessage) }

    var customGrantDays by remember { mutableStateOf("30") }
    var customSpanHours by remember { mutableStateOf("72") }
    var customLabel by remember { mutableStateOf("VIP Promo") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = ChampagneGoldBright)
            Column {
                Text("Administration Console", style = MaterialTheme.typography.headlineLarge, color = IvoryText)
                Text("Control prices, payment numbers, terms, auto bonus codes & Lifetime keys", style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
            }
        }

        // 1. Pricing & Payment Terms Editor
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianSurface)
                .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Pricing & Payment Terms", style = MaterialTheme.typography.titleLarge, color = ChampagneGoldBright)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter(Char::isDigit) },
                    label = { Text("Price") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("admin_price_input")
                )
                OutlinedTextField(
                    value = currencyText,
                    onValueChange = { currencyText = it.uppercase() },
                    label = { Text("Currency") },
                    singleLine = true,
                    modifier = Modifier.width(100.dp)
                )
                OutlinedTextField(
                    value = planDaysText,
                    onValueChange = { planDaysText = it.filter(Char::isDigit) },
                    label = { Text("Days") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.width(88.dp)
                )
            }
            OutlinedTextField(
                value = airtelText,
                onValueChange = { airtelText = it },
                label = { Text("Airtel Money Number") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("admin_airtel_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = telebirrText,
                    onValueChange = { telebirrText = it },
                    label = { Text("Telebirr Number") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("admin_telebirr_input")
                )
                OutlinedTextField(
                    value = telebirrPriceText,
                    onValueChange = { telebirrPriceText = it.filter(Char::isDigit) },
                    label = { Text("Birr Price") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.width(120.dp).testTag("admin_telebirr_price_input")
                )
            }
            OutlinedTextField(
                value = previewSecText,
                onValueChange = { previewSecText = it.filter(Char::isDigit) },
                label = { Text("Locked Preview Limit (seconds)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = termsText,
                onValueChange = { termsText = it },
                label = { Text("Subscription Terms") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    viewModel.adminSaveSettings(
                        settings.copy(
                            priceTzs = priceText.toLongOrNull() ?: settings.priceTzs,
                            currency = currencyText.ifBlank { "TZS" },
                            planDurationDays = planDaysText.toLongOrNull()?.coerceAtLeast(1L) ?: 30L,
                            airtelNumber = airtelText,
                            telebirrNumber = telebirrText,
                            telebirrPriceBirr = telebirrPriceText.toLongOrNull() ?: settings.telebirrPriceBirr,
                            paymentTerms = termsText,
                            expiredPreviewSeconds = previewSecText.toLongOrNull()?.coerceIn(5L, 120L) ?: 20L
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_save_settings_button")
            ) {
                Text("Save Pricing & Terms Live")
            }
        }

        // 2. Automatic Bonus Code Campaign Generator (ON/OFF + Offer Span)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianSurface)
                .border(1.dp, StudioTeal.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Auto Bonus Code System", style = MaterialTheme.typography.titleLarge, color = StudioTeal)
                    Text("Automatically sends a live bonus code banner to all users who log in during the offer span.", style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
                }
                Switch(
                    checked = autoEnabled,
                    onCheckedChange = { autoEnabled = it },
                    modifier = Modifier.testTag("admin_auto_bonus_switch")
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = autoGrantDays,
                    onValueChange = { autoGrantDays = it.filter(Char::isDigit) },
                    label = { Text("Premium Days") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = autoSpanHours,
                    onValueChange = { autoSpanHours = it.filter(Char::isDigit) },
                    label = { Text("Offer Span (Hours)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = autoMessage,
                onValueChange = { autoMessage = it },
                label = { Text("Optional Banner Message") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    viewModel.adminToggleAutoBonus(
                        enabled = autoEnabled,
                        grantDays = autoGrantDays.toLongOrNull()?.coerceAtLeast(1L) ?: 7L,
                        spanHours = autoSpanHours.toLongOrNull()?.coerceAtLeast(1L) ?: 24L,
                        message = autoMessage
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = StudioTeal, contentColor = ObsidianVoid),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_apply_auto_bonus_button")
            ) {
                Text(if (autoEnabled) "Launch Auto Bonus & Broadcast Code" else "Disable Auto Bonus Campaign")
            }
            if (settings.autoBonusEnabled && settings.autoBonusCode.isNotBlank()) {
                Text(
                    "Active Campaign Code: ${settings.autoBonusCode}",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldLive
                )
            }
        }

        // 3. Lifetime & Custom Bonus Code Generator
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianSurfaceHigh)
                .border(1.dp, ChampagneGold.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = ChampagneGoldBright)
                Text("Generate Bonus & Lifetime Codes", style = MaterialTheme.typography.titleLarge, color = IvoryText)
            }

            // One-tap Lifetime Premium Bonus Code generator for the owner
            Button(
                onClick = {
                    viewModel.adminGenerateCode(
                        prefix = "EKS-LIFE",
                        grantLifetime = true,
                        grantDays = 0L,
                        offerSpanHours = 0L,
                        label = "Owner Lifetime Premium"
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_generate_lifetime_code_button")
            ) {
                Text("Generate Lifetime Premium Code (No Expiry)")
            }

            lastCode?.let { generated ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(EmeraldLive.copy(alpha = 0.14f))
                        .border(1.dp, EmeraldLive.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("LATEST GENERATED CODE", style = MaterialTheme.typography.labelSmall, color = EmeraldLive)
                        Text(generated, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                    }
                    IconButton(onClick = {
                        clipboard.setText(AnnotatedString(generated))
                        viewModel.showToast("Copied $generated")
                    }) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy code", tint = EmeraldLive)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = customGrantDays,
                    onValueChange = { customGrantDays = it.filter(Char::isDigit) },
                    label = { Text("Days") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = customSpanHours,
                    onValueChange = { customSpanHours = it.filter(Char::isDigit) },
                    label = { Text("Valid Hours") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = customLabel,
                onValueChange = { customLabel = it },
                label = { Text("Campaign Label") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = {
                    viewModel.adminGenerateCode(
                        prefix = "EKS-VIP",
                        grantLifetime = false,
                        grantDays = customGrantDays.toLongOrNull()?.coerceAtLeast(1L) ?: 30L,
                        offerSpanHours = customSpanHours.toLongOrNull()?.coerceAtLeast(1L) ?: 72L,
                        label = customLabel
                    )
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Generate Timed Bonus Code", color = ChampagneGoldBright)
            }

            if (bonusCodes.isNotEmpty()) {
                Text("Active & Past Codes (${bonusCodes.size})", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                bonusCodes.take(10).forEach { code ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianSurface)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(code.code, style = MaterialTheme.typography.labelMedium, color = if (code.grantLifetime) ChampagneGoldBright else StudioTeal)
                            Text(
                                "${if (code.grantLifetime) "LIFETIME" else "${code.grantDays}d"} • ${code.label}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ParchmentMuted
                            )
                        }
                        IconButton(onClick = {
                            clipboard.setText(AnnotatedString(code.code))
                            viewModel.showToast("Copied ${code.code}")
                        }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", tint = IvoryText)
                        }
                        Switch(
                            checked = code.active,
                            onCheckedChange = { viewModel.adminToggleCodeActive(code.code, it) }
                        )
                    }
                }
            }
        }

        // 4. Payment Approval Queue
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianSurface)
                .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Payments, contentDescription = null, tint = EmeraldLive)
                Text("Payment Verification Queue (${payments.size})", style = MaterialTheme.typography.titleLarge, color = IvoryText)
            }
            if (payments.isEmpty()) {
                Text("No payment submissions yet.", style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
            } else {
                payments.forEach { p ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianSurfaceHigh)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("${p.userName} (${p.userEmail})", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        val displayCurrency = p.currency.ifBlank { if (p.provider == "Telebirr") "Birr" else "TZS" }
                        Text("${p.provider} • ${p.payerPhone} • Ref: ${p.referenceCode} • ${p.amountTzs} $displayCurrency", style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
                        if (p.status == "pending") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.adminReviewPayment(p, approve = true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = ObsidianVoid),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Filled.Check, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Approve")
                                }
                                OutlinedButton(
                                    onClick = { viewModel.adminReviewPayment(p, approve = false) },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = null, tint = CrimsonAlert)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Reject", color = CrimsonAlert)
                                }
                            }
                        } else {
                            Text(
                                p.status.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (p.status == "approved") EmeraldLive else CrimsonAlert
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}
