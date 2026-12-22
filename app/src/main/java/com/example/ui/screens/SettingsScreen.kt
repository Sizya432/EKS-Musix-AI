package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LocalizationManager
import com.example.data.MusicTab
import com.example.data.signOutUser
import com.example.ui.EksViewModel
import com.example.ui.components.EksCrestLogo
import com.example.ui.components.GlobalLanguagePickerSheet
import com.example.ui.components.ReversedEksWordmark
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.StudioTeal

@Composable
fun SettingsScreen(
    viewModel: EksViewModel,
    onReplaySplash: () -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val access by viewModel.accessStatus.collectAsStateWithLifecycle()
    val langCode by viewModel.selectedLanguageCode.collectAsStateWithLifecycle()
    val strings = LocalizationManager.stringsFor(langCode)
    val currentLang = LocalizationManager.languageByCode(langCode)
    var showLanguagePicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Profile Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianSurface)
                .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            EksCrestLogo(size = 64.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(profile?.displayName ?: "Musician", style = MaterialTheme.typography.headlineMedium, color = IvoryText)
                Text(viewModel.userEmail ?: "", style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
                Text(
                    text = "${access.badgeLabel}  •  XP: ${profile?.quizScoreTotal ?: 0}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampagneGoldBright
                )
            }
        }

        // Global Language Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianSurfaceHigh)
                .border(1.dp, StudioTeal.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                .clickable { showLanguagePicker = true }
                .padding(16.dp)
                .testTag("settings_language_row"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Filled.Language, contentDescription = null, tint = StudioTeal)
                Column {
                    Text(strings.languageSetting, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                    Text("${currentLang.nativeName} (${currentLang.name})", style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
                }
            }
            Text("${LocalizationManager.globalLanguages.size}+", style = MaterialTheme.typography.labelMedium, color = StudioTeal)
        }

        // Replay Startup Logo Splash
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianSurfaceHigh)
                .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
                .clickable(onClick = onReplaySplash)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ChampagneGoldBright)
            Column(modifier = Modifier.weight(1f)) {
                Text("Preview EKS Logo Pop-Up", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                Text("View the startup crest with instruments & left-turned E", style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
            }
            ReversedEksWordmark(fontSize = 18.sp, color = ChampagneGold)
        }

        // Admin Console Shortcut (visible only to Admin email)
        if (viewModel.isAdmin) {
            Button(
                onClick = { viewModel.selectTab(MusicTab.ADMIN) },
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("open_admin_console_button")
            ) {
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Open Administration Console", style = MaterialTheme.typography.labelLarge)
            }
        }

        Spacer(Modifier.height(10.dp))

        OutlinedButton(
            onClick = {
                viewModel.stopPlayback()
                signOutUser(credentialManager, scope, onSignedOut)
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("sign_out_button")
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CrimsonAlert)
            Spacer(Modifier.width(8.dp))
            Text("Sign Out", color = CrimsonAlert)
        }
    }

    if (showLanguagePicker) {
        GlobalLanguagePickerSheet(
            selectedCode = langCode,
            onSelect = { viewModel.setLanguage(it.code) },
            onDismiss = { showLanguagePicker = false }
        )
    }
}
