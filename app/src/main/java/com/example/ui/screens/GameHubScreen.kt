package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCategory
import com.example.data.GameId
import com.example.data.OfflineGameInfo
import com.example.ui.ArenaUiState
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GoldMedal
import com.example.ui.theme.NeonLime
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GameHubScreen(
    state: ArenaUiState,
    onSelectCategory: (GameCategory) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onToggleFavoriteGame: (GameId) -> Unit,
    onToggleLanguage: () -> Unit,
    onShowInfoDialog: (Boolean) -> Unit,
    onLaunchGame: (GameId) -> Unit
) {
    val isBn = state.preferences.isBengali

    if (state.showOfflineInfoDialog) {
        AlertDialog(
            onDismissRequest = { onShowInfoDialog(false) },
            containerColor = SurfaceCard,
            title = {
                Text(
                    text = if (isBn) "অফলাইন AI গেম হাব সম্পর্কে" else "About Offline AI Arena",
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = if (isBn) {
                        "ফ্রী ফায়ার বা পাবজি মোবাইলের মতো অনলাইন গেমগুলো তাদের নিজস্ব অফিশিয়াল সার্ভার ও অ্যাপের মাধ্যমে চলে। তবে ইন্টারনেট ছাড়াই সেই একই ধরনের উত্তেজনা পেতে Offline Arena-তে থাকছে সম্পূর্ণ অফলাইন ব্যাটল রয়্যাল, ট্যাকটিক্যাল স্নাইপার, স্কোয়াড ক্ল্যাশ, হাইওয়ে রেসিং ও আর্কেড গেম — যেগুলো স্মার্ট AI বটের বিরুদ্ধে ১০০% অফলাইনে চলে!"
                    } else {
                        "Proprietary online games like Free Fire or PUBG Mobile require their own official apps and servers. Offline Arena brings you complete offline Battle Royale, Tactical Sniper, Squad Clash, Highway Drift, and Arcade games powered by local AI bots — playable anywhere with zero internet!"
                    },
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { onShowInfoDialog(false) }) {
                    Text(if (isBn) "দারুণ, বুঝতে পেরেছি" else "Got It", color = NeonLime)
                }
            }
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val columns = if (maxWidth >= 680.dp) 2 else 1
        val featuredGame = state.filteredGames.firstOrNull { it.isFeatured }
        val gridGames = if (featuredGame != null && state.searchQuery.isEmpty() && !state.showOnlyFavorites && state.selectedCategory == GameCategory.ALL) {
            state.filteredGames.filterNot { it.id == featuredGame.id }
        } else {
            state.filteredGames
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Brand Header
            item(span = { GridItemSpan(columns) }) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "OFFLINE ARENA",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WifiOff,
                                    contentDescription = null,
                                    tint = NeonLime,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isBn) "ইন্টারনেট ছাড়াই খেলুন • AI বট অ্যারেনা" else "100% OFFLINE • AI BOT ARENA",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonLime
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = SurfaceElevated,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onToggleLanguage)
                                    .border(1.dp, CyberCyan.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                    .testTag("language_toggle_chip")
                            ) {
                                Text(
                                    text = if (isBn) "বাংলা / EN" else "EN / বাংলা",
                                    color = CyberCyan,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }

                            IconButton(
                                onClick = { onShowInfoDialog(true) },
                                modifier = Modifier.testTag("offline_info_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Offline Info",
                                    tint = TextSecondary
                                )
                            }
                        }
                    }

                    // Search + Favorites row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = {
                                Text(
                                    text = if (isBn) "গেম খুঁজুন (ব্যাটল রয়্যাল, স্নাইপার...)" else "Search offline games...",
                                    color = TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SurfaceCard,
                                unfocusedContainerColor = SurfaceCard,
                                focusedBorderColor = NeonLime,
                                unfocusedBorderColor = SurfaceBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("search_games_input")
                        )

                        Surface(
                            color = if (state.showOnlyFavorites) CrimsonAlert.copy(alpha = 0.2f) else SurfaceCard,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    1.dp,
                                    if (state.showOnlyFavorites) CrimsonAlert else SurfaceBorder,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable(onClick = onToggleFavoritesOnly)
                                .testTag("favorites_filter_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (state.showOnlyFavorites) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorites Filter",
                                    tint = if (state.showOnlyFavorites) CrimsonAlert else TextSecondary
                                )
                            }
                        }
                    }

                    // Category Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GameCategory.entries.forEach { category ->
                            val selected = state.selectedCategory == category
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCategory(category) },
                                label = {
                                    Text(
                                        text = if (isBn) category.labelBn else category.labelEn,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonLime,
                                    selectedLabelColor = ObsidianBg,
                                    containerColor = SurfaceCard,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = SurfaceBorder
                                ),
                                modifier = Modifier.testTag("category_chip_${category.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Featured Hero Card (Battle Royale)
            if (featuredGame != null && state.searchQuery.isEmpty() && !state.showOnlyFavorites && state.selectedCategory == GameCategory.ALL) {
                item(span = { GridItemSpan(columns) }) {
                    FeaturedHeroCard(
                        game = featuredGame,
                        isBn = isBn,
                        highScore = state.highScores[featuredGame.id] ?: 0,
                        isFavorite = state.favoriteIds.contains(featuredGame.id),
                        onToggleFavorite = { onToggleFavoriteGame(featuredGame.id) },
                        onPlay = { onLaunchGame(featuredGame.id) }
                    )
                }
            }

            // Empty State
            if (gridGames.isEmpty() && (featuredGame == null || state.searchQuery.isNotEmpty() || state.showOnlyFavorites || state.selectedCategory != GameCategory.ALL)) {
                item(span = { GridItemSpan(columns) }) {
                    Surface(
                        color = SurfaceCard,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (isBn) "কোনো গেম পাওয়া যায়নি" else "No matching games found",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = if (isBn) "সার্চ বা ফিল্টার পরিবর্তন করে দেখুন" else "Try clearing your search or category filter",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                items(gridGames, key = { it.id.routeKey }) { game ->
                    GameCardItem(
                        game = game,
                        isBn = isBn,
                        highScore = state.highScores[game.id] ?: 0,
                        isFavorite = state.favoriteIds.contains(game.id),
                        onToggleFavorite = { onToggleFavoriteGame(game.id) },
                        onPlay = { onLaunchGame(game.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedHeroCard(
    game: OfflineGameInfo,
    isBn: Boolean,
    highScore: Int,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onPlay: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SurfaceCard,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, game.accentColor.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onPlay)
            .testTag("featured_game_card")
    ) {
        Box(modifier = Modifier.height(236.dp)) {
            Image(
                painter = painterResource(id = game.bannerRes),
                contentDescription = game.titleEn,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                ObsidianBg.copy(alpha = 0.25f),
                                ObsidianBg.copy(alpha = 0.65f),
                                ObsidianBg.copy(alpha = 0.96f)
                            )
                        )
                    )
            )

            // Top badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = TacticalAmber,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (isBn) "★ ${game.styleBadgeBn}" else "★ ${game.styleBadgeEn}",
                        color = ObsidianBg,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.65f))
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) CrimsonAlert else TextPrimary
                    )
                }
            }

            // Bottom content
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = if (isBn) game.titleBn else game.titleEn,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isBn) game.subtitleBn else game.subtitleEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatChip(
                            icon = Icons.Default.SmartToy,
                            label = if (isBn) game.botCountLabelBn else game.botCountLabelEn,
                            tint = CyberCyan
                        )
                        if (highScore > 0) {
                            StatChip(
                                icon = Icons.Default.EmojiEvents,
                                label = "$highScore",
                                tint = GoldMedal
                            )
                        }
                    }

                    Button(
                        onClick = onPlay,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonLime),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("play_featured_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = ObsidianBg)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isBn) "খেলুন" else "PLAY",
                            color = ObsidianBg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GameCardItem(
    game: OfflineGameInfo,
    isBn: Boolean,
    highScore: Int,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onPlay: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SurfaceCard,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SurfaceBorder, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onPlay)
            .testTag("game_card_${game.id.routeKey}")
    ) {
        Column {
            Box(modifier = Modifier.height(124.dp)) {
                Image(
                    painter = painterResource(id = game.bannerRes),
                    contentDescription = game.titleEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.88f))
                            )
                        )
                )

                Surface(
                    color = ObsidianBg.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .border(1.dp, game.accentColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                ) {
                    Text(
                        text = if (isBn) game.styleBadgeBn else game.styleBadgeEn,
                        color = game.accentColor,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.65f))
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) CrimsonAlert else TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = if (isBn) game.titleBn else game.titleEn,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isBn) game.subtitleBn else game.subtitleEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatChip(
                            icon = Icons.Default.SmartToy,
                            label = if (isBn) game.botCountLabelBn else game.botCountLabelEn,
                            tint = game.accentColor
                        )
                        if (highScore > 0) {
                            StatChip(
                                icon = Icons.Default.EmojiEvents,
                                label = "$highScore",
                                tint = GoldMedal
                            )
                        }
                    }

                    Button(
                        onClick = onPlay,
                        colors = ButtonDefaults.buttonColors(containerColor = game.accentColor),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("play_button_${game.id.routeKey}")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = ObsidianBg, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isBn) "খেলো" else "PLAY",
                            color = ObsidianBg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color
) {
    Surface(
        color = SurfaceElevated,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
            Text(text = label, color = TextPrimary, style = MaterialTheme.typography.labelSmall)
        }
    }
}
