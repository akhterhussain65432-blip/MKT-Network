package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOutFromApp
import com.example.data.FirebaseAvailability
import com.example.data.LocalSessionStore
import com.example.data.MktRepository
import com.example.data.PendingRegistration
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.LocalMktShell
import com.example.i18n.AppStrings
import com.example.i18n.LanguagePrefs
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.findLanguage
import com.example.i18n.getAppStrings
import com.example.ui.MktViewModel
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.components.MktBackdrop
import com.example.ui.components.MktCoinAvatar
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TeamScreen
import com.example.ui.theme.CoralError
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MktNetworkTheme
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PlumBorder
import com.example.ui.theme.PlumElevated
import com.example.ui.theme.RoyalNight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MktNetworkTheme {
                MktNetworkApp()
            }
        }
    }
}

private enum class AuthRoute { REGISTER, LOGIN }

private enum class MainTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(Icons.Rounded.Bolt, Icons.Outlined.Bolt, "tab_home"),
    TEAM(Icons.Rounded.Groups, Icons.Outlined.Groups, "tab_team"),
    CHAT(Icons.Rounded.Forum, Icons.Outlined.Forum, "tab_chat"),
    PROFILE(Icons.Rounded.Person, Icons.Outlined.Person, "tab_profile");

    fun label(strings: AppStrings): String = when (this) {
        HOME -> strings.navHome
        TEAM -> strings.navTeam
        CHAT -> strings.navChat
        PROFILE -> strings.navProfile
    }
}

@Composable
private fun MktNetworkApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firebaseReady = remember(context) { FirebaseAvailability.isAvailable(context) }
    val localStore = remember(context) { LocalSessionStore(context) }
    val credentialManager = remember(context) {
        try {
            CredentialManager.create(context)
        } catch (_: Throwable) {
            null
        }
    }

    var languageCode by remember { mutableStateOf(LanguagePrefs.loadLanguageCode(context)) }
    val activeLanguage = remember(languageCode) { findLanguage(languageCode) }
    val activeStrings = remember(languageCode) { getAppStrings(languageCode) }
    var showLanguagePicker by remember { mutableStateOf(false) }

    var showSplash by remember { mutableStateOf(true) }
    var authRoute by remember { mutableStateOf(AuthRoute.REGISTER) }
    var pendingRegistration by remember { mutableStateOf<PendingRegistration?>(null) }

    var currentUser by remember {
        mutableStateOf(
            if (firebaseReady) {
                try { Firebase.auth.currentUser } catch (_: Throwable) { null }
            } else null
        )
    }
    var localProfile by remember {
        mutableStateOf(
            if (!firebaseReady && localStore.isSignedIn()) localStore.loadProfile() else null
        )
    }

    if (firebaseReady) {
        DisposableEffect(Unit) {
            val auth = try { Firebase.auth } catch (_: Throwable) { null }
            val listener = FirebaseAuth.AuthStateListener { fa ->
                currentUser = fa.currentUser
            }
            auth?.addAuthStateListener(listener)
            onDispose { auth?.removeAuthStateListener(listener) }
        }

        LaunchedEffect(Unit) {
            val alreadyIn = try { Firebase.auth.currentUser != null } catch (_: Throwable) { false }
            if (!alreadyIn && credentialManager != null) {
                attemptAutoSignIn(
                    context = context,
                    credentialManager = credentialManager,
                    scope = scope,
                    onAuthSuccess = {
                        currentUser = try { Firebase.auth.currentUser } catch (_: Throwable) { null }
                    },
                    onUnauthenticated = { }
                )
            }
        }
    }

    val layoutDirection = if (activeLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalAppLanguage provides activeLanguage,
        LocalAppStrings provides activeStrings,
        LocalLayoutDirection provides layoutDirection
    ) {
        if (showLanguagePicker) {
            LanguagePickerDialog(
                selectedCode = languageCode,
                onSelect = { selected ->
                    languageCode = selected.code
                    LanguagePrefs.saveLanguageCode(context, selected.code)
                },
                onDismiss = { showLanguagePicker = false }
            )
        }

        if (showSplash) {
            SplashScreen(onFinished = { showSplash = false })
        } else if (!firebaseReady) {
            val activeLocal = localProfile
            if (activeLocal == null) {
                Crossfade(
                    targetState = authRoute,
                    animationSpec = tween(260),
                    label = "localAuthCrossfade"
                ) { route ->
                    when (route) {
                        AuthRoute.REGISTER -> RegisterScreen(
                            onNavigateToLogin = { authRoute = AuthRoute.LOGIN },
                            onPrepareRegistration = { pendingRegistration = it },
                            onOpenLanguagePicker = { showLanguagePicker = true },
                            onAuthSuccess = { },
                            firebaseAvailable = false,
                            localStore = localStore,
                            onLocalAuthSuccess = { localProfile = it }
                        )
                        AuthRoute.LOGIN -> {
                            BackHandler { authRoute = AuthRoute.REGISTER }
                            LoginScreen(
                                onNavigateToRegister = { authRoute = AuthRoute.REGISTER },
                                onOpenLanguagePicker = { showLanguagePicker = true },
                                onAuthSuccess = { },
                                firebaseAvailable = false,
                                localStore = localStore,
                                onLocalAuthSuccess = { localProfile = it }
                            )
                        }
                    }
                }
            } else {
                key(activeLocal.userId) {
                    LocalMktShell(
                        store = localStore,
                        initialProfile = activeLocal,
                        onOpenLanguagePicker = { showLanguagePicker = true },
                        onLogout = {
                            localStore.logout()
                            localProfile = null
                            authRoute = AuthRoute.LOGIN
                        }
                    )
                }
            }
        } else {
            val user = currentUser
            if (user == null) {
                Crossfade(
                    targetState = authRoute,
                    animationSpec = tween(260),
                    label = "authCrossfade"
                ) { route ->
                    when (route) {
                        AuthRoute.REGISTER -> RegisterScreen(
                            onNavigateToLogin = { authRoute = AuthRoute.LOGIN },
                            onPrepareRegistration = { pendingRegistration = it },
                            onOpenLanguagePicker = { showLanguagePicker = true },
                            onAuthSuccess = {
                                currentUser = try { Firebase.auth.currentUser } catch (_: Throwable) { null }
                            }
                        )
                        AuthRoute.LOGIN -> {
                            BackHandler { authRoute = AuthRoute.REGISTER }
                            LoginScreen(
                                onNavigateToRegister = { authRoute = AuthRoute.REGISTER },
                                onOpenLanguagePicker = { showLanguagePicker = true },
                                onAuthSuccess = {
                                    currentUser = try { Firebase.auth.currentUser } catch (_: Throwable) { null }
                                }
                            )
                        }
                    }
                }
            } else {
                val uid = user.uid
                key(uid) {
                    AuthenticatedShell(
                        currentUserId = uid,
                        initialRegistration = pendingRegistration,
                        onOpenLanguagePicker = { showLanguagePicker = true },
                        onLogout = {
                            pendingRegistration = null
                            authRoute = AuthRoute.LOGIN
                            if (credentialManager != null) {
                                signOutFromApp(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onSignOutComplete = { currentUser = null }
                                )
                            } else {
                                try { Firebase.auth.signOut() } catch (_: Throwable) { }
                                currentUser = null
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedShell(
    currentUserId: String,
    initialRegistration: PendingRegistration?,
    onOpenLanguagePicker: () -> Unit,
    onLogout: () -> Unit
) {
    val strings = LocalAppStrings.current
    val viewModel: MktViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                MktViewModel(MktRepository(db), currentUserId, initialRegistration)
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val teamState by viewModel.teamState.collectAsStateWithLifecycle()
    val historyState by viewModel.historyState.collectAsStateWithLifecycle()
    val chatState by viewModel.chatState.collectAsStateWithLifecycle()
    val nowMs by viewModel.nowMs.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val rewardCelebration by viewModel.rewardCelebration.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var activeTab by remember { mutableStateOf(MainTab.HOME) }

    if (activeTab != MainTab.HOME) {
        BackHandler { activeTab = MainTab.HOME }
    }

    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    MktBackdrop(showConstellation = false) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = PlumElevated,
                            contentColor = GoldBright,
                            actionColor = GoldPrimary
                        )
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        Column {
                            HorizontalDivider(color = PlumBorder.copy(alpha = 0.6f), thickness = 1.dp)
                            NavigationBar(
                                containerColor = RoyalNight.copy(alpha = 0.96f),
                                windowInsets = WindowInsets.navigationBars,
                                tonalElevation = 0.dp
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    val tabLabel = tab.label(strings)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { activeTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tabLabel
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tabLabel,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = ObsidianVoid,
                                            selectedTextColor = GoldBright,
                                            indicatorColor = GoldPrimary,
                                            unselectedIconColor = TextMuted,
                                            unselectedTextColor = TextMuted
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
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
                    if (useRail) {
                        NavigationRail(
                            containerColor = RoyalNight.copy(alpha = 0.95f),
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.navigationBars),
                            header = {
                                Spacer(modifier = Modifier.height(12.dp))
                                MktCoinAvatar(size = 42.dp, ringWidth = 1.5.dp)
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                val tabLabel = tab.label(strings)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tabLabel
                                        )
                                    },
                                    label = { Text(tabLabel) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ObsidianVoid,
                                        selectedTextColor = GoldBright,
                                        indicatorColor = GoldPrimary,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        when (val pState = profileState) {
                            is UiState.Loading -> {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        CircularProgressIndicator(color = GoldPrimary)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = strings.syncingVault,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                            is UiState.Error -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "Unable to load profile",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = CoralError
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = pState.message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        TextButton(onClick = onLogout) {
                                            Text(strings.buttonLogout, color = GoldPrimary)
                                        }
                                    }
                                }
                            }
                            is UiState.Success -> {
                                val profile = pState.data ?: UserProfile(
                                    userId = currentUserId,
                                    fullName = Firebase.auth.currentUser?.displayName ?: "MKT",
                                    email = Firebase.auth.currentUser?.email ?: "",
                                    referralCode = MktRepository.generateReferralCode(currentUserId)
                                )
                                val teamMembers = (teamState as? UiState.Success)?.data.orEmpty()
                                val history = (historyState as? UiState.Success)?.data.orEmpty()
                                val messages = (chatState as? UiState.Success)?.data.orEmpty()
                                val metrics = viewModel.computeMetrics(profile, nowMs)

                                Crossfade(
                                    targetState = activeTab,
                                    animationSpec = tween(220),
                                    label = "tabCrossfade"
                                ) { tab ->
                                    when (tab) {
                                        MainTab.HOME -> HomeScreen(
                                            profile = profile,
                                            metrics = metrics,
                                            teamCount = teamMembers.size,
                                            isBusy = isBusy,
                                            rewardCelebration = rewardCelebration,
                                            onMineClick = { viewModel.onMiningButtonTapped(profile) },
                                            onDismissCelebration = { viewModel.dismissCelebration() },
                                            onInviteClick = { activeTab = MainTab.TEAM },
                                            onOpenLanguagePicker = onOpenLanguagePicker
                                        )
                                        MainTab.TEAM -> TeamScreen(
                                            profile = profile,
                                            members = teamMembers,
                                            onShowMessage = { viewModel.showMessage(it) },
                                            onOpenLanguagePicker = onOpenLanguagePicker
                                        )
                                        MainTab.CHAT -> ChatScreen(
                                            profile = profile,
                                            messages = messages,
                                            onSendMessage = { viewModel.sendMessage(profile, it, teamMembers.size) },
                                            onDeleteMessage = { viewModel.deleteMessage(it) },
                                            onOpenLanguagePicker = onOpenLanguagePicker
                                        )
                                        MainTab.PROFILE -> ProfileScreen(
                                            profile = profile,
                                            history = history,
                                            onUpdateName = { viewModel.updateFullName(it) },
                                            onOpenLanguagePicker = onOpenLanguagePicker,
                                            onLogout = onLogout
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
