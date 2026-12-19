package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ActiveScreen
import com.example.data.AppDatabase
import com.example.data.ClubRepository
import com.example.data.NavTab
import com.example.ui.screens.AviatorCricketScreen
import com.example.ui.screens.BlackjackScreen
import com.example.ui.screens.ChickenRoadScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.OtpAuthScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.screens.VideoPokerScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoyalCrestTheme
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SlateCardElevated
import com.example.viewmodel.ClubViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        val repository = ClubRepository(applicationContext, AppDatabase.getInstance(applicationContext))

        setContent {
            RoyalCrestTheme {
                val vm: ClubViewModel = viewModel(factory = ClubViewModel.Factory(repository))
                RoyalCrestApp(viewModel = vm)
            }
        }
    }
}

@Composable
private fun RoyalCrestApp(viewModel: ClubViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackMessage) {
        val msg = uiState.snackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackMessage()
        }
    }

    if (uiState.initializing) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = RoyalGold)
        }
        return
    }

    if (!uiState.isAuthenticated || uiState.player == null) {
        OtpAuthScreen(
            uiState = uiState,
            onCountryCodeChange = viewModel::setCountryCode,
            onPhoneDigitsChange = viewModel::setPhoneDigits,
            onRequestOtp = viewModel::requestOtp,
            onOtpInputChange = viewModel::setOtpInput,
            onFillDemoOtp = viewModel::fillDemoOtp,
            onVerifyOtp = viewModel::verifyOtp,
            onBackToPhone = viewModel::backToPhoneEntry,
            onOnboardingNameChange = viewModel::setOnboardingName,
            onOnboardingAvatarSelect = viewModel::setOnboardingAvatar,
            onFinishOnboarding = viewModel::finishOnboarding
        )
        return
    }

    val player = uiState.player ?: return
    val isInGame = uiState.activeScreen != ActiveScreen.Lobby

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        val useRail = maxWidth >= 600.dp && !isInGame

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = SlateCardElevated,
                        contentColor = ChampagneGold
                    )
                }
            },
            bottomBar = {
                if (!isInGame && !useRail) {
                    RoyalBottomNavBar(
                        activeTab = uiState.activeTab,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    RoyalNavigationRail(
                        activeTab = uiState.activeTab,
                        onSelectTab = viewModel::selectTab
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (uiState.activeScreen) {
                        ActiveScreen.AviatorCricket -> AviatorCricketScreen(
                            chipsBalance = player.chipsBalance,
                            recentMultipliers = uiState.recentCricketMultipliers,
                            hapticsEnabled = uiState.hapticsEnabled,
                            onPlaceBet = viewModel::placeVirtualBet,
                            onSettleRound = viewModel::recordGameRound,
                            onBack = viewModel::closeGameToLobby
                        )

                        ActiveScreen.ChickenRoad -> ChickenRoadScreen(
                            chipsBalance = player.chipsBalance,
                            hapticsEnabled = uiState.hapticsEnabled,
                            onPlaceBet = viewModel::placeVirtualBet,
                            onSettleRound = viewModel::recordGameRound,
                            onBack = viewModel::closeGameToLobby
                        )

                        ActiveScreen.Blackjack -> BlackjackScreen(
                            chipsBalance = player.chipsBalance,
                            hapticsEnabled = uiState.hapticsEnabled,
                            onPlaceBet = viewModel::placeVirtualBet,
                            onSettleRound = viewModel::recordGameRound,
                            onBack = viewModel::closeGameToLobby
                        )

                        ActiveScreen.VideoPoker -> VideoPokerScreen(
                            chipsBalance = player.chipsBalance,
                            hapticsEnabled = uiState.hapticsEnabled,
                            onPlaceBet = viewModel::placeVirtualBet,
                            onSettleRound = viewModel::recordGameRound,
                            onBack = viewModel::closeGameToLobby
                        )

                        ActiveScreen.Lobby -> when (uiState.activeTab) {
                            NavTab.GAMES -> LobbyScreen(
                                uiState = uiState,
                                onOpenGame = viewModel::openGame,
                                onGoToArena = { viewModel.selectTab(NavTab.ARENA) },
                                onGoToRewards = { viewModel.selectTab(NavTab.REWARDS) },
                                onQuickDailyClaim = viewModel::claimDailyCheckIn
                            )

                            NavTab.ARENA -> TournamentsScreen(
                                uiState = uiState,
                                onJoinTournament = viewModel::joinTournament,
                                onPlayGame = viewModel::openGame
                            )

                            NavTab.REWARDS -> RewardsScreen(
                                uiState = uiState,
                                onClaimDailyCheckIn = viewModel::claimDailyCheckIn,
                                onClaimMission = viewModel::claimMission,
                                onRedeemCode = viewModel::redeemBonusCode,
                                onClaimFreeRefill = viewModel::claimFreeRefill
                            )

                            NavTab.PROFILE -> ProfileScreen(
                                uiState = uiState,
                                onUpdateProfile = viewModel::updateProfile,
                                onHapticsToggle = viewModel::setHapticsEnabled,
                                onSignOut = viewModel::signOut
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class NavItemSpec(
    val tab: NavTab,
    val filledIcon: ImageVector,
    val outlinedIcon: ImageVector
)

private val navItems = listOf(
    NavItemSpec(NavTab.GAMES, Icons.Filled.Casino, Icons.Outlined.Casino),
    NavItemSpec(NavTab.ARENA, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    NavItemSpec(NavTab.REWARDS, Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard),
    NavItemSpec(NavTab.PROFILE, Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
private fun RoyalBottomNavBar(
    activeTab: NavTab,
    onSelectTab: (NavTab) -> Unit
) {
    NavigationBar(
        containerColor = DeepNavySurface,
        tonalElevation = 0.dp
    ) {
        navItems.forEach { item ->
            val selected = activeTab == item.tab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(item.tab) },
                modifier = Modifier.testTag("nav_tab_${item.tab.name.lowercase()}"),
                icon = {
                    Icon(
                        imageVector = if (selected) item.filledIcon else item.outlinedIcon,
                        contentDescription = item.tab.label
                    )
                },
                label = { Text(item.tab.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ChampagneGold,
                    selectedTextColor = ChampagneGold,
                    indicatorColor = GoldHairline.copy(alpha = 0.65f),
                    unselectedIconColor = MutedSilver,
                    unselectedTextColor = MutedSilver
                )
            )
        }
    }
}

@Composable
private fun RoyalNavigationRail(
    activeTab: NavTab,
    onSelectTab: (NavTab) -> Unit
) {
    NavigationRail(
        containerColor = DeepNavySurface,
        contentColor = IvoryText,
        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        navItems.forEach { item ->
            val selected = activeTab == item.tab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(item.tab) },
                modifier = Modifier.testTag("rail_tab_${item.tab.name.lowercase()}"),
                icon = {
                    Icon(
                        imageVector = if (selected) item.filledIcon else item.outlinedIcon,
                        contentDescription = item.tab.label
                    )
                },
                label = { Text(item.tab.label) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = ChampagneGold,
                    selectedTextColor = ChampagneGold,
                    indicatorColor = GoldHairline.copy(alpha = 0.65f),
                    unselectedIconColor = MutedSilver,
                    unselectedTextColor = MutedSilver
                )
            )
        }
    }
}
