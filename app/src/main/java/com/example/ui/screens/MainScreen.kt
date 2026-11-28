package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.GameId
import com.example.ui.ArenaViewModel
import com.example.ui.games.CyberSnakeGame
import com.example.ui.games.DropZoneRoyaleGame
import com.example.ui.games.Neon2048Game
import com.example.ui.games.SniperStrikeGame
import com.example.ui.games.SquadClashGame
import com.example.ui.games.TicTacToeAiGame
import com.example.ui.games.TurboDriftGame
import com.example.ui.theme.NeonLime
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextSecondary

private data class HubTab(
    val labelBn: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@Composable
fun MainScreen(viewModel: ArenaViewModel) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isBn = state.preferences.isBengali

    NavHost(navController = navController, startDestination = "hub") {
        composable("hub") {
            var selectedTab by rememberSaveable { mutableIntStateOf(0) }
            val tabs = listOf(
                HubTab("গেমস", "Games", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_games"),
                HubTab("স্কোরবোর্ড", "Stats", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_stats"),
                HubTab("সেটিংস", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
            )

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 700.dp
                Scaffold(
                    containerColor = ObsidianBg,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(containerColor = SurfaceCard) {
                                tabs.forEachIndexed { index, tab ->
                                    val selected = selectedTab == index
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { selectedTab = index },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.labelEn
                                            )
                                        },
                                        label = { Text(if (isBn) tab.labelBn else tab.labelEn) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = ObsidianBg,
                                            selectedTextColor = NeonLime,
                                            indicatorColor = NeonLime,
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        ),
                                        modifier = Modifier.testTag(tab.tag)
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
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                    ) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = SurfaceCard,
                                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start)
                            ) {
                                tabs.forEachIndexed { index, tab ->
                                    val selected = selectedTab == index
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { selectedTab = index },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.labelEn
                                            )
                                        },
                                        label = { Text(if (isBn) tab.labelBn else tab.labelEn) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = ObsidianBg,
                                            selectedTextColor = NeonLime,
                                            indicatorColor = NeonLime,
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        ),
                                        modifier = Modifier.testTag(tab.tag)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                        ) {
                            when (selectedTab) {
                                0 -> GameHubScreen(
                                    state = state,
                                    onSelectCategory = viewModel::selectCategory,
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onToggleFavoritesOnly = viewModel::toggleFavoritesFilter,
                                    onToggleFavoriteGame = viewModel::toggleFavorite,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onShowInfoDialog = viewModel::setShowOfflineInfoDialog,
                                    onLaunchGame = { gameId ->
                                        navController.navigate("game/${gameId.routeKey}")
                                    }
                                )
                                1 -> StatsScreen(
                                    state = state,
                                    onClearHistory = viewModel::clearHistory
                                )
                                else -> SettingsScreen(
                                    state = state,
                                    onSetLanguage = viewModel::setLanguage,
                                    onSetHaptics = viewModel::setHapticsEnabled,
                                    onSaveCallsign = viewModel::updateCallsign
                                )
                            }
                        }
                    }
                }
            }
        }

        composable(
            route = "game/{gameId}",
            arguments = listOf(navArgument("gameId") { type = NavType.StringType })
        ) { backStackEntry ->
            val gameId = GameId.fromKey(backStackEntry.arguments?.getString("gameId"))
            val haptics = state.preferences.hapticsEnabled
            val onFinish: (Int, Int, Boolean, Int) -> Unit = { score, kills, won, sec ->
                viewModel.recordMatch(gameId, score, kills, won, sec)
            }
            val onExit: () -> Unit = { navController.popBackStack() }

            when (gameId) {
                GameId.DROP_ZONE_ROYALE -> DropZoneRoyaleGame(isBn, haptics, onFinish, onExit)
                GameId.SNIPER_STRIKE -> SniperStrikeGame(isBn, haptics, onFinish, onExit)
                GameId.SQUAD_CLASH -> SquadClashGame(isBn, haptics, onFinish, onExit)
                GameId.TURBO_DRIFT -> TurboDriftGame(isBn, haptics, onFinish, onExit)
                GameId.CYBER_SNAKE -> CyberSnakeGame(isBn, haptics, onFinish, onExit)
                GameId.NEON_2048 -> Neon2048Game(isBn, haptics, onFinish, onExit)
                GameId.TICTACTOE_AI -> TicTacToeAiGame(isBn, haptics, onFinish, onExit)
            }
        }
    }
}
