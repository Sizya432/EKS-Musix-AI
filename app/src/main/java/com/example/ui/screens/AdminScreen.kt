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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AdminPasswordHasher
import com.example.data.DEFAULT_EXPIRED_PREVIEW_SECONDS
import com.example.data.DEFAULT_SHARE_MESSAGE
import com.example.data.PaymentMethodConfig
import com.example.data.parseSafeHttpUrl
import com.example.ui.AdminLockState
import com.example.ui.EksViewModel
import com.example.ui.components.PaymentProviderIcon
import com.example.ui.components.ShareTarget
import com.example.ui.components.launchAppShare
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
import kotlinx.coroutines.delay

@Composable
fun AdminScreen(
    viewModel: EksViewModel
) {
    if (!viewModel.isAdmin) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = CrimsonAlert)
            Spacer(Modifier.height(8.dp))
            Text("Administrator access only.", style = MaterialTheme.typography.headlineMedium, color = CrimsonAlert)
            Text(
                "This console is strictly restricted to the verified app owner.",
                style = MaterialTheme.typography.bodyMedium,
                color = ParchmentMuted
            )
        }
        return
    }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val lockState by viewModel.adminLockState.collectAsStateWithLifecycle()
    val lockBusy by viewModel.adminLockBusy.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadAdminLockState()
    }

    if (lockState !is AdminLockState.Unlocked) {
        AdminPasswordGate(
            lockState = lockState,
            busy = lockBusy,
            onSetupPassword = { pwd, confirm -> viewModel.setupAdminPassword(pwd, confirm) },
            onUnlock = { pwd -> viewModel.unlockAdminConsole(pwd) },
            onRetryLoad = { viewModel.loadAdminLockState(forceRefresh = true) }
        )
        return
    }

    val settings by viewModel.appSettings.collectAsStateWithLifecycle()
    val bonusCodes by viewModel.adminBonusCodes.collectAsStateWithLifecycle()
    val payments by viewModel.adminPayments.collectAsStateWithLifecycle()
    val lastCode by viewModel.lastCreatedCode.collectAsStateWithLifecycle()
    val methods = remember(settings) { settings.resolvedPaymentMethods() }

    // Change Admin Password inline card state
    var showChangePassword by remember { mutableStateOf(false) }
    var currentAdminPwd by remember { mutableStateOf("") }
    var newAdminPwd by remember { mutableStateOf("") }
    var confirmAdminPwd by remember { mutableStateOf("") }
    var showPwdText by remember { mutableStateOf(false) }

    // App Sharing & APK Download Link
    var apkUrlText by remember(settings.apkDownloadUrl) { mutableStateOf(settings.apkDownloadUrl) }
    var shareMessageText by remember(settings.shareMessage) {
        mutableStateOf(settings.shareMessage.ifBlank { DEFAULT_SHARE_MESSAGE })
    }

    // General plan settings
    var planDaysText by remember(settings.planDurationDays) { mutableStateOf(settings.planDurationDays.toString()) }
    var termsText by remember(settings.paymentTerms) { mutableStateOf(settings.paymentTerms) }
    var previewSecText by remember(settings.expiredPreviewSeconds) { mutableStateOf(settings.expiredPreviewSeconds.toString()) }

    // Add new payment method form
    var newMethodName by remember { mutableStateOf("") }
    var newMethodNumber by remember { mutableStateOf("") }
    var newMethodPrice by remember { mutableStateOf("") }
    var newMethodCurrency by remember { mutableStateOf("USD") }
    var newMethodCountry by remember { mutableStateOf("") }

    // Auto Bonus / Discount Campaign Generator
    var autoEnabled by remember(settings.autoBonusEnabled) { mutableStateOf(settings.autoBonusEnabled) }
    var autoBenefitType by remember(settings.autoBonusType) {
        mutableStateOf(if (settings.autoBonusType == "discount") "discount" else "free")
    }
    var autoPercentText by remember(settings.autoBonusPercent) {
        mutableStateOf(settings.autoBonusPercent.coerceIn(1L, 99L).toString())
    }
    var autoGrantDays by remember(settings.autoBonusGrantDays) {
        mutableStateOf(settings.autoBonusGrantDays.coerceAtLeast(1L).toString())
    }
    var autoSpanHours by remember { mutableStateOf("24") }
    var autoMessage by remember(settings.autoBonusMessage) { mutableStateOf(settings.autoBonusMessage) }

    // Manual Bonus / Discount Code Generator
    var customBenefitType by remember { mutableStateOf("discount") }
    var customPercentText by remember { mutableStateOf("25") }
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = ChampagneGoldBright)
                Column {
                    Text("Administration Console", style = MaterialTheme.typography.headlineLarge, color = IvoryText)
                    Text(
                        "Owner + Password Protected • Live settings, codes & payments",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ParchmentMuted
                    )
                }
            }
            IconButton(
                onClick = { viewModel.lockAdminConsole() },
                modifier = Modifier.testTag("admin_lock_console_button")
            ) {
                Icon(Icons.Filled.Lock, contentDescription = "Lock Admin Console", tint = ChampagneGoldBright)
            }
        }

        // 1. Dynamic Payment Methods Manager (Add / Remove)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianSurface)
                .border(1.dp, ChampagneGold.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = ChampagneGoldBright)
                Text("Payment Methods (${methods.size})", style = MaterialTheme.typography.titleLarge, color = ChampagneGoldBright)
            }
            Text(
                "Add or remove any mobile money, bank, or wallet option shown live in Subscriptions.",
                style = MaterialTheme.typography.bodyMedium,
                color = ParchmentMuted
            )

            methods.forEach { method ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianSurfaceHigh)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PaymentProviderIcon(providerName = method.name, size = 32.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${method.name}${if (method.country.isNotBlank()) " (${method.country})" else ""}",
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText
                        )
                        Text(
                            "${method.number} • ${method.price} ${method.currency}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StudioTeal
                        )
                    }
                    IconButton(
                        onClick = { viewModel.adminRemovePaymentMethod(method.id) },
                        modifier = Modifier.testTag("admin_remove_method_${method.id}")
                    ) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Remove ${method.name}",
                            tint = CrimsonAlert
                        )
                    }
                }
            }

            Spacer(Modifier.height(2.dp))
            Text("Add New Payment Method", style = MaterialTheme.typography.titleMedium, color = IvoryText)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = newMethodName,
                    onValueChange = { newMethodName = it },
                    label = { Text("Provider Name") },
                    placeholder = { Text("e.g. M-Pesa, CBE Birr") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("admin_new_method_name")
                )
                OutlinedTextField(
                    value = newMethodCountry,
                    onValueChange = { newMethodCountry = it },
                    label = { Text("Country/Note") },
                    placeholder = { Text("e.g. Kenya") },
                    singleLine = true,
                    modifier = Modifier.width(120.dp)
                )
            }
            OutlinedTextField(
                value = newMethodNumber,
                onValueChange = { newMethodNumber = it },
                label = { Text("Phone / Account Number") },
                placeholder = { Text("+254700000000 or IBAN") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("admin_new_method_number")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = newMethodPrice,
                    onValueChange = { newMethodPrice = it.filter(Char::isDigit) },
                    label = { Text("Price") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("admin_new_method_price")
                )
                OutlinedTextField(
                    value = newMethodCurrency,
                    onValueChange = { newMethodCurrency = it.take(12) },
                    label = { Text("Currency") },
                    placeholder = { Text("TZS / Birr / KES") },
                    singleLine = true,
                    modifier = Modifier.width(130.dp)
                )
            }
            Button(
                onClick = {
                    val priceVal = newMethodPrice.toLongOrNull() ?: 0L
                    viewModel.adminAddPaymentMethod(
                        PaymentMethodConfig(
                            name = newMethodName,
                            number = newMethodNumber,
                            price = priceVal,
                            currency = newMethodCurrency.trim().ifBlank { "TZS" },
                            country = newMethodCountry.trim()
                        )
                    )
                    newMethodName = ""
                    newMethodNumber = ""
                    newMethodPrice = ""
                    newMethodCountry = ""
                },
                enabled = newMethodName.trim().length >= 2 && newMethodNumber.trim().length >= 4 && (newMethodPrice.toLongOrNull() ?: -1L) >= 0L,
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_add_payment_method_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Add Payment Method Live")
            }
        }

        // 2. Plan Terms & Preview Cap
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianSurface)
                .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Plan Duration & Terms", style = MaterialTheme.typography.titleLarge, color = IvoryText)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = planDaysText,
                    onValueChange = { planDaysText = it.filter(Char::isDigit) },
                    label = { Text("Plan Days") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = previewSecText,
                    onValueChange = { previewSecText = it.filter(Char::isDigit) },
                    label = { Text("Unpaid Preview (s)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = termsText,
                onValueChange = { termsText = it },
                label = { Text("Subscription Terms") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = {
                    viewModel.adminSaveSettings(
                        settings.copy(
                            planDurationDays = planDaysText.toLongOrNull()?.coerceAtLeast(1L) ?: 30L,
                            expiredPreviewSeconds = previewSecText.toLongOrNull()?.coerceIn(5L, 120L) ?: DEFAULT_EXPIRED_PREVIEW_SECONDS,
                            paymentTerms = termsText
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_save_settings_button")
            ) {
                Text("Save Plan Terms Live", color = ChampagneGoldBright)
            }
        }

        // 2b. App Sharing & APK Download Link
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianSurface)
                .border(1.dp, StudioTeal.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Share, contentDescription = null, tint = StudioTeal)
                Text("App Sharing & APK Link", style = MaterialTheme.typography.titleLarge, color = StudioTeal)
            }
            Text(
                "Paste your public APK download link (e.g., GitHub Releases or Drive) so users can share EKS Music directly to social media.",
                style = MaterialTheme.typography.bodyMedium,
                color = ParchmentMuted
            )
            OutlinedTextField(
                value = apkUrlText,
                onValueChange = { apkUrlText = it.trim() },
                label = { Text("APK Download URL (https://...)") },
                placeholder = { Text("https://github.com/.../releases/latest/download/app.apk") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("admin_apk_url_input")
            )
            OutlinedTextField(
                value = shareMessageText,
                onValueChange = { shareMessageText = it },
                label = { Text("Social Media Share Message") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth().testTag("admin_share_message_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val trimmedUrl = apkUrlText.trim()
                        if (trimmedUrl.isNotEmpty() && parseSafeHttpUrl(trimmedUrl) == null) {
                            viewModel.showToast("Enter a valid https:// or http:// URL.")
                            return@Button
                        }
                        viewModel.adminSaveSettings(
                            settings.copy(
                                apkDownloadUrl = trimmedUrl,
                                shareMessage = shareMessageText.trim().ifBlank { DEFAULT_SHARE_MESSAGE }
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StudioTeal, contentColor = ObsidianVoid),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("admin_save_apk_link_button")
                ) {
                    Text("Save Link Live")
                }
                OutlinedButton(
                    onClick = {
                        launchAppShare(
                            context = context,
                            settings = settings.copy(
                                apkDownloadUrl = apkUrlText.trim(),
                                shareMessage = shareMessageText.trim().ifBlank { DEFAULT_SHARE_MESSAGE }
                            ),
                            target = ShareTarget.ALL
                        ) { notice -> viewModel.showToast(notice) }
                    },
                    modifier = Modifier.height(48.dp).testTag("admin_test_share_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, tint = ChampagneGoldBright)
                    Spacer(Modifier.width(6.dp))
                    Text("Test", color = ChampagneGoldBright)
                }
            }
        }

        // 3. Automatic Code Generator (Discount % OR Free Access)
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
                    Text("Auto Code Generator", style = MaterialTheme.typography.titleLarge, color = StudioTeal)
                    Text(
                        "Automatically creates and broadcasts a live Free or Discount (%) code when turned ON.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ParchmentMuted
                    )
                }
                Switch(
                    checked = autoEnabled,
                    onCheckedChange = { autoEnabled = it },
                    modifier = Modifier.testTag("admin_auto_bonus_switch")
                )
            }

            Text("Offer Type", style = MaterialTheme.typography.labelMedium, color = ChampagneGoldBright)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = autoBenefitType == "free",
                    onClick = { autoBenefitType = "free" },
                    label = { Text("Free Access") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldLive.copy(alpha = 0.2f),
                        selectedLabelColor = EmeraldLive
                    ),
                    modifier = Modifier.testTag("admin_auto_type_free")
                )
                FilterChip(
                    selected = autoBenefitType == "discount",
                    onClick = { autoBenefitType = "discount" },
                    label = { Text("Discount (%)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StudioTeal.copy(alpha = 0.22f),
                        selectedLabelColor = StudioTeal
                    ),
                    modifier = Modifier.testTag("admin_auto_type_discount")
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (autoBenefitType == "discount") {
                    OutlinedTextField(
                        value = autoPercentText,
                        onValueChange = { autoPercentText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Discount %") },
                        placeholder = { Text("1-99") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("admin_auto_percent_input")
                    )
                }
                OutlinedTextField(
                    value = autoGrantDays,
                    onValueChange = { autoGrantDays = it.filter(Char::isDigit) },
                    label = { Text(if (autoBenefitType == "discount") "Discount Days" else "Free Days") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = autoSpanHours,
                    onValueChange = { autoSpanHours = it.filter(Char::isDigit) },
                    label = { Text("Valid Hours") },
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
                        benefitType = autoBenefitType,
                        discountPercent = autoPercentText.toLongOrNull()?.coerceIn(1L, 99L) ?: 20L,
                        grantDays = autoGrantDays.toLongOrNull()?.coerceAtLeast(1L) ?: 7L,
                        spanHours = autoSpanHours.toLongOrNull()?.coerceAtLeast(1L) ?: 24L,
                        message = autoMessage
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = StudioTeal, contentColor = ObsidianVoid),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_apply_auto_bonus_button")
            ) {
                val actionLabel = when {
                    !autoEnabled -> "Disable Auto Code Campaign"
                    autoBenefitType == "discount" -> "Auto-Generate ${autoPercentText.ifBlank { "20" }}% OFF Code Live"
                    else -> "Auto-Generate Free Access Code Live"
                }
                Text(actionLabel)
            }
            if (settings.autoBonusEnabled && settings.autoBonusCode.isNotBlank()) {
                val summary = if (settings.autoBonusType == "discount") {
                    "${settings.autoBonusPercent}% OFF"
                } else {
                    "FREE +${settings.autoBonusGrantDays}d"
                }
                Text(
                    "Active Broadcast: ${settings.autoBonusCode} ($summary)",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldLive
                )
            }
        }

        // 4. Manual Lifetime / Free / Discount Code Generator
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
                Text("Generate Custom & Lifetime Codes", style = MaterialTheme.typography.titleLarge, color = IvoryText)
            }

            Button(
                onClick = {
                    viewModel.adminGenerateCode(
                        prefix = "EKS-LIFE",
                        benefitType = "free",
                        discountPercent = 100L,
                        grantLifetime = true,
                        grantDays = 0L,
                        offerSpanHours = 0L,
                        label = "Owner Lifetime Premium"
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_generate_lifetime_code_button")
            ) {
                Text("Generate Lifetime Free Premium Code")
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
                FilterChip(
                    selected = customBenefitType == "free",
                    onClick = { customBenefitType = "free" },
                    label = { Text("Free Days") }
                )
                FilterChip(
                    selected = customBenefitType == "discount",
                    onClick = { customBenefitType = "discount" },
                    label = { Text("Discount %") }
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (customBenefitType == "discount") {
                    OutlinedTextField(
                        value = customPercentText,
                        onValueChange = { customPercentText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Percent %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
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
                    val isDisc = customBenefitType == "discount"
                    val pct = customPercentText.toLongOrNull()?.coerceIn(1L, 99L) ?: 25L
                    viewModel.adminGenerateCode(
                        prefix = if (isDisc) "EKS-OFF$pct" else "EKS-VIP",
                        benefitType = customBenefitType,
                        discountPercent = if (isDisc) pct else 100L,
                        grantLifetime = false,
                        grantDays = customGrantDays.toLongOrNull()?.coerceAtLeast(1L) ?: 30L,
                        offerSpanHours = customSpanHours.toLongOrNull()?.coerceAtLeast(1L) ?: 72L,
                        label = customLabel
                    )
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(
                    if (customBenefitType == "discount") "Generate ${customPercentText.ifBlank { "25" }}% Discount Code"
                    else "Generate Timed Free Code",
                    color = ChampagneGoldBright
                )
            }

            if (bonusCodes.isNotEmpty()) {
                Text("Active & Past Codes (${bonusCodes.size})", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                bonusCodes.take(12).forEach { code ->
                    val badge = when {
                        code.benefitType == "discount" -> "${code.discountPercent}% OFF (${code.grantDays}d)"
                        code.grantLifetime -> "LIFETIME FREE"
                        else -> "FREE +${code.grantDays}d"
                    }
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
                            Text(
                                code.code,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (code.grantLifetime) ChampagneGoldBright else StudioTeal
                            )
                            Text(
                                "$badge • ${code.label}",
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

        // 5. Payment Approval Queue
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
                        Text(
                            "${p.provider} • ${p.payerPhone} • Ref: ${p.referenceCode} • ${p.amountTzs} $displayCurrency",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ParchmentMuted
                        )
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

        // 6. Admin Password Security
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = StudioTeal)
                    Column {
                        Text("Admin Password Security", style = MaterialTheme.typography.titleLarge, color = StudioTeal)
                        Text(
                            "Protected by verified Google account + salted PBKDF2 password.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ParchmentMuted
                        )
                    }
                }
                OutlinedButton(
                    onClick = { showChangePassword = !showChangePassword },
                    modifier = Modifier.height(48.dp).testTag("admin_toggle_change_password")
                ) {
                    Text(if (showChangePassword) "Hide" else "Change", color = ChampagneGoldBright)
                }
            }

            AnimatedVisibility(visible = showChangePassword) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val vis = if (showPwdText) VisualTransformation.None else PasswordVisualTransformation()
                    OutlinedTextField(
                        value = currentAdminPwd,
                        onValueChange = { currentAdminPwd = it },
                        label = { Text("Current Password") },
                        singleLine = true,
                        visualTransformation = vis,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { showPwdText = !showPwdText }) {
                                Icon(
                                    if (showPwdText) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (showPwdText) "Hide passwords" else "Show passwords",
                                    tint = ParchmentMuted
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("admin_current_password_input")
                    )
                    OutlinedTextField(
                        value = newAdminPwd,
                        onValueChange = { newAdminPwd = it },
                        label = { Text("New Password (min ${AdminPasswordHasher.MIN_ADMIN_PASSWORD_LENGTH} chars)") },
                        singleLine = true,
                        visualTransformation = vis,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth().testTag("admin_new_password_input")
                    )
                    OutlinedTextField(
                        value = confirmAdminPwd,
                        onValueChange = { confirmAdminPwd = it },
                        label = { Text("Confirm New Password") },
                        singleLine = true,
                        visualTransformation = vis,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth().testTag("admin_confirm_new_password_input")
                    )
                    Button(
                        onClick = {
                            viewModel.changeAdminPassword(currentAdminPwd, newAdminPwd, confirmAdminPwd) { ok ->
                                if (ok) {
                                    currentAdminPwd = ""
                                    newAdminPwd = ""
                                    confirmAdminPwd = ""
                                    showChangePassword = false
                                }
                            }
                        },
                        enabled = !lockBusy &&
                            currentAdminPwd.isNotEmpty() &&
                            newAdminPwd.length >= AdminPasswordHasher.MIN_ADMIN_PASSWORD_LENGTH &&
                            newAdminPwd == confirmAdminPwd,
                        colors = ButtonDefaults.buttonColors(containerColor = StudioTeal, contentColor = ObsidianVoid),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_update_password_button")
                    ) {
                        Text(if (lockBusy) "Updating..." else "Update Admin Password")
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun AdminPasswordGate(
    lockState: AdminLockState,
    busy: Boolean,
    onSetupPassword: (String, String) -> Unit,
    onUnlock: (String) -> Unit,
    onRetryLoad: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val lockedUntil = (lockState as? AdminLockState.Locked)?.lockedUntilMs ?: 0L
    LaunchedEffect(lockedUntil) {
        if (lockedUntil > System.currentTimeMillis()) {
            while (System.currentTimeMillis() < lockedUntil) {
                nowMs = System.currentTimeMillis()
                delay(1000L)
            }
            nowMs = System.currentTimeMillis()
        }
    }
    val remainingLockSecs = if (lockedUntil > nowMs) ((lockedUntil - nowMs) / 1000L) + 1L else 0L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(ObsidianSurface)
                .border(1.dp, ChampagneGold.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (lockState is AdminLockState.NeedsSetup) Icons.Filled.Security else Icons.Filled.Lock,
                contentDescription = "Admin security lock",
                tint = ChampagneGoldBright,
                modifier = Modifier.size(44.dp)
            )

            when (lockState) {
                AdminLockState.Checking -> {
                    Text(
                        "Checking Security Lock...",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IvoryText,
                        textAlign = TextAlign.Center
                    )
                    CircularProgressIndicator(color = ChampagneGold, modifier = Modifier.size(28.dp))
                }

                AdminLockState.NeedsSetup -> {
                    Text(
                        "Create Your Admin Password",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampagneGoldBright,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "Set a private password for Administration settings so even if someone knows your email, they cannot access or change your controls. Stored only as a salted PBKDF2 hash.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ParchmentMuted,
                        textAlign = TextAlign.Center
                    )
                    val vis = if (showPassword) VisualTransformation.None else PasswordVisualTransformation()
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("New Admin Password (min ${AdminPasswordHasher.MIN_ADMIN_PASSWORD_LENGTH} chars)") },
                        singleLine = true,
                        visualTransformation = vis,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (showPassword) "Hide password" else "Show password",
                                    tint = ParchmentMuted
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("admin_setup_password_input")
                    )
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Confirm Admin Password") },
                        singleLine = true,
                        visualTransformation = vis,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth().testTag("admin_setup_confirm_input")
                    )
                    if (confirmPassword.isNotEmpty() && password != confirmPassword) {
                        Text("Passwords do not match.", style = MaterialTheme.typography.bodySmall, color = CrimsonAlert)
                    }
                    Button(
                        onClick = { onSetupPassword(password, confirmPassword) },
                        enabled = !busy &&
                            password.length >= AdminPasswordHasher.MIN_ADMIN_PASSWORD_LENGTH &&
                            password == confirmPassword,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_setup_submit_button")
                    ) {
                        if (busy) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = ObsidianVoid, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.LockOpen, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Save Password & Unlock")
                        }
                    }
                }

                is AdminLockState.Locked -> {
                    Text(
                        "Admin Console Locked",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IvoryText,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "Enter your personal admin password to continue.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ParchmentMuted,
                        textAlign = TextAlign.Center
                    )
                    val vis = if (showPassword) VisualTransformation.None else PasswordVisualTransformation()
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Admin Password") },
                        singleLine = true,
                        enabled = !busy && remainingLockSecs == 0L,
                        visualTransformation = vis,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (showPassword) "Hide password" else "Show password",
                                    tint = ParchmentMuted
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("admin_unlock_password_input")
                    )
                    if (remainingLockSecs > 0L) {
                        Text(
                            "Too many wrong attempts. Try again in ${remainingLockSecs}s.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CrimsonAlert,
                            textAlign = TextAlign.Center
                        )
                    } else if (!lockState.errorMessage.isNullOrBlank()) {
                        Text(
                            lockState.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CrimsonAlert,
                            textAlign = TextAlign.Center
                        )
                    }
                    Button(
                        onClick = {
                            val entered = password
                            password = ""
                            onUnlock(entered)
                        },
                        enabled = !busy && remainingLockSecs == 0L && password.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_unlock_submit_button")
                    ) {
                        if (busy) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = ObsidianVoid, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.LockOpen, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Unlock Console")
                        }
                    }
                    if (lockState.errorMessage?.contains("Unable to check", ignoreCase = true) == true) {
                        OutlinedButton(
                            onClick = onRetryLoad,
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Retry Connection", color = StudioTeal)
                        }
                    }
                }

                AdminLockState.Unlocked -> Unit
            }
        }
    }
}
