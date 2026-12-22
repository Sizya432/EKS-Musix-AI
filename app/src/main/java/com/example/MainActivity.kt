package com.example

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AiMusicRepository
import com.example.data.EksRepository
import com.example.data.LocalStrings
import com.example.data.LocalizationManager
import com.example.data.MusicTab
import com.example.data.configureAppCheck
import com.example.data.getAppFirstInstallTimeMs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.ui.EksViewModel
import com.example.ui.PendingExport
import com.example.ui.components.AccessStatusPill
import com.example.ui.components.EksMiniBadge
import com.example.ui.components.EksStartupSplashPopup
import com.example.ui.components.ShareTarget
import com.example.ui.components.launchAppShare
import com.example.ui.screens.AcademyScreen
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthHomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.SubscriptionScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EKSMusicTheme
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ParchmentMuted
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            EKSMusicTheme {
                EksAppRoot()
            }
        }
    }
}

@Composable
private fun EksAppRoot() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("eks_prefs", Context.MODE_PRIVATE) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var preAuthLanguage by remember {
        mutableStateOf(prefs.getString("preferred_language", "en") ?: "en")
    }
    var showSplashPopup by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val preAuthLangInfo = LocalizationManager.languageByCode(preAuthLanguage)
    val preAuthStrings = LocalizationManager.stringsFor(preAuthLanguage)
    CompositionLocalProvider(
        LocalLayoutDirection provides if (preAuthLangInfo.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
        LocalStrings provides preAuthStrings
    ) {
        val user = currentUser
        if (user == null) {
            AuthHomeScreen(
                languageCode = preAuthLanguage,
                onLanguageChange = { code ->
                    preAuthLanguage = code
                    prefs.edit().putString("preferred_language", code).apply()
                },
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        } else {
            key(user.uid) {
                val vm: EksViewModel = viewModel(
                    key = user.uid,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            val dbId = app.getString(R.string.firestore_database_id)
                            val db = FirebaseFirestore.getInstance(dbId)
                            EksViewModel(
                                repository = EksRepository(db),
                                aiRepository = AiMusicRepository(),
                                currentUserId = user.uid,
                                userEmail = user.email,
                                appInstallTimeMs = getAppFirstInstallTimeMs(app),
                                initialLanguageCode = preAuthLanguage,
                                onLanguagePersisted = { code ->
                                    preAuthLanguage = code
                                    prefs.edit().putString("preferred_language", code).apply()
                                }
                            )
                        }
                    }
                )
                EksAuthenticatedShell(
                    viewModel = vm,
                    onReplaySplash = { showSplashPopup = true },
                    onSignedOut = { currentUser = null }
                )
            }
        }
    }

    EksStartupSplashPopup(
        visible = showSplashPopup,
        onDismiss = { showSplashPopup = false }
    )
}

@Composable
private fun EksAuthenticatedShell(
    viewModel: EksViewModel,
    onReplaySplash: () -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val access by viewModel.accessStatus.collectAsStateWithLifecycle()
    val settings by viewModel.appSettings.collectAsStateWithLifecycle()
    val langCode by viewModel.selectedLanguageCode.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()

    val langInfo = LocalizationManager.languageByCode(langCode)
    val strings = LocalizationManager.stringsFor(langCode)
    val snackbarHostState = remember { SnackbarHostState() }
    val ioScope = rememberCoroutineScope()

    // SAF document saver fallback (API 24–28 or when MediaStore isn't available)
    var pendingFile by remember { mutableStateOf<PendingExport?>(null) }
    val saveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val file = pendingFile
        pendingFile = null
        val uri = result.data?.data
        if (result.resultCode == Activity.RESULT_OK && uri != null && file != null) {
            ioScope.launch {
                val saveErr = withContext(Dispatchers.IO) {
                    try {
                        val out = context.contentResolver.openOutputStream(uri)
                            ?: return@withContext "Unable to open destination file."
                        out.use {
                            it.write(file.bytes)
                            it.flush()
                        }
                        null
                    } catch (e: Exception) {
                        e.localizedMessage ?: "Write error"
                    }
                }
                if (saveErr == null) {
                    viewModel.showToast("Saved ${file.fileName}!")
                } else {
                    viewModel.showToast("Save failed: $saveErr")
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.pendingExport.collect { exp ->
            pendingFile = exp
            val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = exp.mimeType
                putExtra(Intent.EXTRA_TITLE, exp.fileName)
            }
            try {
                saveLauncher.launch(intent)
            } catch (e: Exception) {
                pendingFile = null
                viewModel.showToast("No file saver available: ${e.localizedMessage}")
            }
        }
    }

    LaunchedEffect(toastMsg) {
        val m = toastMsg ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(m)
        viewModel.clearToast()
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides if (langInfo.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
        LocalStrings provides strings
    ) {
        val navItems = buildList {
            add(Triple(MusicTab.STUDIO, strings.studio, Icons.Filled.GraphicEq))
            add(Triple(MusicTab.ACADEMY, strings.academy, Icons.Filled.School))
            add(Triple(MusicTab.PREMIUM, strings.premium, Icons.Filled.WorkspacePremium))
            add(Triple(MusicTab.SETTINGS, strings.settings, Icons.Filled.Settings))
            if (viewModel.isAdmin) {
                add(Triple(MusicTab.ADMIN, strings.admin, Icons.Filled.AdminPanelSettings))
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 840.dp

            Scaffold(
                containerColor = ObsidianBg,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ObsidianVoid)
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EksMiniBadge()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    launchAppShare(context, settings, ShareTarget.ALL) { notice ->
                                        viewModel.showToast(notice)
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = "Share EKS Music APK",
                                    tint = ChampagneGold
                                )
                            }
                            AccessStatusPill(
                                status = access,
                                onClick = { viewModel.selectTab(MusicTab.PREMIUM) }
                            )
                        }
                    }
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            containerColor = ObsidianSurface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            navItems.forEach { (tab, label, icon) ->
                                NavigationBarItem(
                                    selected = activeTab == tab,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ObsidianVoid,
                                        selectedTextColor = ChampagneGold,
                                        indicatorColor = ChampagneGold,
                                        unselectedIconColor = ParchmentMuted,
                                        unselectedTextColor = ParchmentMuted
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = ObsidianSurface,
                            windowInsets = WindowInsets.navigationBars,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            navItems.forEach { (tab, label, icon) ->
                                NavigationRailItem(
                                    selected = activeTab == tab,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ObsidianVoid,
                                        selectedTextColor = ChampagneGold,
                                        indicatorColor = ChampagneGold,
                                        unselectedIconColor = ParchmentMuted,
                                        unselectedTextColor = ParchmentMuted
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = if (useNavigationRail && activeTab != MusicTab.STUDIO) {
                            Modifier
                                .widthIn(max = 960.dp)
                                .fillMaxSize()
                        } else {
                            Modifier.fillMaxSize()
                        }
                        Box(modifier = contentModifier) {
                            when (activeTab) {
                                MusicTab.STUDIO -> StudioScreen(viewModel = viewModel, strings = strings)
                                MusicTab.ACADEMY -> AcademyScreen(viewModel = viewModel, strings = strings)
                                MusicTab.PREMIUM -> SubscriptionScreen(viewModel = viewModel, strings = strings)
                                MusicTab.SETTINGS -> SettingsScreen(
                                    viewModel = viewModel,
                                    onReplaySplash = onReplaySplash,
                                    onSignedOut = onSignedOut
                                )
                                MusicTab.ADMIN -> AdminScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}
