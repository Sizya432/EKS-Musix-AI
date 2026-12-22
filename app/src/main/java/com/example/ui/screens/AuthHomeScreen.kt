package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.LocalizationManager
import com.example.data.TRIAL_DURATION_MS
import com.example.data.attemptAutoSignIn
import com.example.data.getAppFirstInstallTimeMs
import com.example.data.onGoogleSignInClicked
import com.example.ui.components.EksCrestLogo
import com.example.ui.components.GlobalLanguagePickerSheet
import com.example.ui.components.ReversedEksWordmark
import com.example.ui.components.TrialCountdownBanner
import com.example.ui.components.UnlockPremiumDetailsDialog
import kotlinx.coroutines.delay
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.StudioTeal

@Composable
fun AuthHomeScreen(
    languageCode: String,
    onLanguageChange: (String) -> Unit,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showLanguagePicker by remember { mutableStateOf(false) }
    var showUnlockPremiumDialog by remember { mutableStateOf(false) }
    val strings = LocalizationManager.stringsFor(languageCode)
    val selectedLang = LocalizationManager.languageByCode(languageCode)
    val installTimeMs = remember { getAppFirstInstallTimeMs(context) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(ObsidianVoid, ObsidianBg, Color(0xFF0F1629)))
            )
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Language Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = { showLanguagePicker = true },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("auth_language_button")
                ) {
                    Icon(Icons.Filled.Language, contentDescription = "Select global language", tint = StudioTeal, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("${selectedLang.nativeName}", color = IvoryText, style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(Modifier.height(8.dp))

            EksCrestLogo(
                size = 176.dp,
                modifier = Modifier.widthIn(max = 320.dp)
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = strings.authTagline,
                style = MaterialTheme.typography.titleMedium,
                color = StudioTeal,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(14.dp))

            // Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_studio_hero),
                    contentDescription = "EKS Music AI Studio banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(ObsidianVoid.copy(alpha = 0.88f), Color.Transparent)
                            )
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = strings.freeTrialBanner,
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGoldBright
                        )
                        Text(
                            text = strings.authHeroSubtitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Live 7-Day Free Trial Countdown anchored to device install date
            val trialEndMs = installTimeMs + TRIAL_DURATION_MS
            val diffMs = (trialEndMs - nowMs).coerceAtLeast(0L)
            if (diffMs > 0L) {
                TrialCountdownBanner(
                    days = (diffMs / 86_400_000L).toInt(),
                    hours = ((diffMs % 86_400_000L) / 3_600_000L).toInt(),
                    minutes = ((diffMs % 3_600_000L) / 60_000L).toInt(),
                    seconds = ((diffMs % 60_000L) / 1_000L).toInt(),
                    startedAtMs = installTimeMs
                )
            } else {
                Text(
                    text = strings.authExpiredNotice,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CrimsonAlert,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(14.dp))

            // Registration & Sign-In Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(ObsidianSurface)
                    .border(1.dp, ChampagneGold.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.authRegisterTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = IvoryText,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = strings.authRegisterSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ParchmentMuted,
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = {
                        isLoading = true
                        errorMsg = null
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMsg = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ObsidianVoid
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("google_sign_in_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = ObsidianVoid,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.size(8.dp))
                        Text(strings.signInWithGoogle, style = MaterialTheme.typography.labelLarge)
                    }
                }

                errorMsg?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrimsonAlert,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Clean Unlock Premium Button (payment terms & contacts stay hidden until tapped)
            OutlinedButton(
                onClick = { showUnlockPremiumDialog = true },
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.4.dp,
                    color = ChampagneGold.copy(alpha = 0.85f)
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = ObsidianSurfaceHigh,
                    contentColor = ChampagneGoldBright
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("auth_unlock_premium_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.WorkspacePremium,
                    contentDescription = null,
                    tint = ChampagneGoldBright,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    text = "Unlock Premium",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGoldBright,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (showLanguagePicker) {
        GlobalLanguagePickerSheet(
            selectedCode = languageCode,
            onSelect = { onLanguageChange(it.code) },
            onDismiss = { showLanguagePicker = false }
        )
    }

    if (showUnlockPremiumDialog) {
        UnlockPremiumDetailsDialog(
            onDismiss = { showUnlockPremiumDialog = false },
            onContinueToSignIn = { showUnlockPremiumDialog = false }
        )
    }
}
