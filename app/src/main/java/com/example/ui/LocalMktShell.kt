package com.example.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LocalSessionStore
import com.example.data.UserProfile
import com.example.i18n.AppStrings
import com.example.i18n.LocalAppStrings
import com.example.ui.components.MktBackdrop
import com.example.ui.components.MktCoinAvatar
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TeamScreen
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PlumBorder
import com.example.ui.theme.PlumElevated
import com.example.ui.theme.RoyalNight
import com.example.ui.theme.TextMuted
import kotlinx.coroutines.delay

private enum class LocalTab(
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
fun LocalMktShell(
    store: LocalSessionStore,
    initialProfile: UserProfile,
    onOpenLanguagePicker: () -> Unit,
    onLogout: () -> Unit
) {
    val strings = LocalAppStrings.current
    var profile by remember { mutableStateOf(initialProfile) }
    var history by remember { mutableStateOf(store.loadHistory()) }
    var messages by remember { mutableStateOf(store.loadMessages()) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var activeTab by remember { mutableStateOf(LocalTab.HOME) }
    var actionMessage by remember { mutableStateOf<String?>(null) }
    var rewardCelebration by remember { mutableStateOf<Double?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    if (activeTab != LocalTab.HOME) {
        BackHandler { activeTab = LocalTab.HOME }
    }

    LaunchedEffect(Unit) {
        while (true) {
            val now = System.currentTimeMillis()
            nowMs = now
            val current = profile
            when {
                current.miningActive && now >= current.miningEndsAtMs -> {
                    val claimed = store.claimCycle(now)
                    if (claimed != null) {
                        profile = claimed.first
                        history = store.loadHistory()
                        rewardCelebration = claimed.second
                        actionMessage = "Claimed +${"%.2f".format(claimed.second)} MKT! Next 24h cycle starting automatically."
                    }
                }
                !current.miningActive -> {
                    store.startCycle(now)?.let { profile = it }
                }
            }
            delay(1000L)
        }
    }

    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            actionMessage = null
        }
    }

    val metrics = store.computeMetrics(profile, nowMs)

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
                                LocalTab.entries.forEach { tab ->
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
                            LocalTab.entries.forEach { tab ->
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
                        Crossfade(
                            targetState = activeTab,
                            animationSpec = tween(220),
                            label = "localTabCrossfade"
                        ) { tab ->
                            when (tab) {
                                LocalTab.HOME -> HomeScreen(
                                    profile = profile,
                                    metrics = metrics,
                                    teamCount = 0,
                                    isBusy = false,
                                    rewardCelebration = rewardCelebration,
                                    onMineClick = {
                                        val now = System.currentTimeMillis()
                                        when {
                                            !profile.miningActive -> {
                                                store.startCycle(now)?.let {
                                                    profile = it
                                                    actionMessage = "MKT Claim Token started! Earning 0.08 MKT/hr for the next 24 hours."
                                                }
                                            }
                                            now >= profile.miningEndsAtMs -> {
                                                store.claimCycle(now)?.let { (updated, amount) ->
                                                    profile = updated
                                                    history = store.loadHistory()
                                                    rewardCelebration = amount
                                                    actionMessage = "Claimed +${"%.2f".format(amount)} MKT!"
                                                }
                                            }
                                            else -> {
                                                actionMessage = "MKT Claim Token is active. 2.00 MKT is credited automatically every 24 hours."
                                            }
                                        }
                                    },
                                    onDismissCelebration = { rewardCelebration = null },
                                    onInviteClick = { activeTab = LocalTab.TEAM },
                                    onOpenLanguagePicker = onOpenLanguagePicker
                                )
                                LocalTab.TEAM -> TeamScreen(
                                    profile = profile,
                                    members = emptyList(),
                                    onShowMessage = { actionMessage = it },
                                    onOpenLanguagePicker = onOpenLanguagePicker
                                )
                                LocalTab.CHAT -> ChatScreen(
                                    profile = profile,
                                    messages = messages,
                                    onSendMessage = { text ->
                                        messages = store.sendMessage(profile, text)
                                    },
                                    onDeleteMessage = { id ->
                                        messages = store.deleteMessage(id)
                                    },
                                    onOpenLanguagePicker = onOpenLanguagePicker
                                )
                                LocalTab.PROFILE -> ProfileScreen(
                                    profile = profile,
                                    history = history,
                                    onUpdateName = { name ->
                                        store.updateFullName(name)
                                            .onSuccess {
                                                profile = it
                                                actionMessage = "Display name updated."
                                            }
                                            .onFailure {
                                                actionMessage = it.localizedMessage ?: "Failed to update name."
                                            }
                                    },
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
