package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OfflineGameInfo
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.GoldMedal
import com.example.ui.theme.NeonLime
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

data class GameResultSummary(
    val score: Int,
    val eliminations: Int = 0,
    val won: Boolean = false,
    val headlineBn: String,
    val headlineEn: String,
    val detailBn: String,
    val detailEn: String
)

@Composable
fun GameArenaScaffold(
    gameInfo: OfflineGameInfo,
    isBengali: Boolean,
    isPaused: Boolean,
    onTogglePause: () -> Unit,
    resultSummary: GameResultSummary?,
    onRestart: () -> Unit,
    onExitToHub: () -> Unit,
    hudExtra: @Composable () -> Unit = {},
    content: @Composable BoxScope.() -> Unit
) {
    var showHelp by remember { mutableStateOf(false) }

    BackHandler {
        if (resultSummary != null) {
            onExitToHub()
        } else if (showHelp) {
            showHelp = false
        } else {
            onTogglePause()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Compact Top Game HUD Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceCard.copy(alpha = 0.92f))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onExitToHub,
                    modifier = Modifier.testTag("game_exit_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Hub",
                        tint = TextPrimary
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isBengali) gameInfo.titleBn else gameInfo.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isBengali) "অফলাইন মোড • ${gameInfo.botCountLabelBn}" else "OFFLINE • ${gameInfo.botCountLabelEn}",
                        style = MaterialTheme.typography.labelSmall,
                        color = gameInfo.accentColor,
                        maxLines = 1
                    )
                }

                hudExtra()

                IconButton(
                    onClick = { showHelp = !showHelp },
                    modifier = Modifier.testTag("game_help_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.HelpOutline,
                        contentDescription = "How to Play",
                        tint = TextSecondary
                    )
                }

                IconButton(
                    onClick = onTogglePause,
                    modifier = Modifier.testTag("game_pause_button")
                ) {
                    Icon(
                        imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        contentDescription = if (isPaused) "Resume" else "Pause",
                        tint = NeonLime
                    )
                }
            }

            // Playable Game Viewport
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                content()
            }
        }

        // How to play banner
        AnimatedVisibility(
            visible = showHelp && resultSummary == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = SurfaceElevated,
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .border(1.dp, gameInfo.accentColor.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = null,
                        tint = gameInfo.accentColor,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isBengali) "খেলার নিয়ম" else "How to Play",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isBengali) gameInfo.howToPlayBn else gameInfo.howToPlayEn,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showHelp = false },
                        colors = ButtonDefaults.buttonColors(containerColor = gameInfo.accentColor)
                    ) {
                        Text(
                            text = if (isBengali) "বুঝেছি" else "Got It",
                            color = ObsidianBg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Pause Overlay
        AnimatedVisibility(
            visible = isPaused && resultSummary == null,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBg.copy(alpha = 0.82f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .padding(28.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceCard
                ) {
                    Column(
                        modifier = Modifier
                            .border(1.dp, NeonLime.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isBengali) "গেম পজ করা হয়েছে" else "GAME PAUSED",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isBengali) gameInfo.howToPlayBn else gameInfo.howToPlayEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        Button(
                            onClick = onTogglePause,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("resume_game_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonLime)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = ObsidianBg)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBengali) "খেলা চালিয়ে যাও" else "Resume Match",
                                color = ObsidianBg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onRestart,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("restart_game_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = TextPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBengali) "আবার শুরু করো" else "Restart",
                                color = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onExitToHub,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = if (isBengali) "হোমে ফিরে যাও" else "Exit to Hub",
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Result / Victory / Game Over Overlay
        AnimatedVisibility(
            visible = resultSummary != null,
            enter = fadeIn() + scaleIn(initialScale = 0.9f),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            resultSummary?.let { result ->
                val accent = if (result.won) GoldMedal else CrimsonAlert
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianBg.copy(alpha = 0.86f)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        color = SurfaceCard
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.verticalGradient(
                                        listOf(accent.copy(alpha = 0.16f), SurfaceCard)
                                    )
                                )
                                .border(1.5.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(26.dp))
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (result.won) Icons.Default.EmojiEvents else Icons.Default.SportsEsports,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (isBengali) result.headlineBn else result.headlineEn,
                                style = MaterialTheme.typography.headlineMedium,
                                color = accent,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isBengali) result.detailBn else result.detailEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(SurfaceElevated)
                                    .padding(vertical = 14.dp, horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = if (isBengali) "স্কোর" else "SCORE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "${result.score}",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NeonLime
                                    )
                                }
                                if (result.eliminations > 0) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = if (isBengali) "কিলস" else "KILLS",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = "${result.eliminations}",
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFFF6D00)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = onRestart,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("play_again_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonLime)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = ObsidianBg)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isBengali) "আবার খেলো" else "Play Again",
                                    color = ObsidianBg,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = onExitToHub,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("back_to_hub_button")
                            ) {
                                Text(
                                    text = if (isBengali) "গেম হাব-এ ফিরুন" else "Back to Hub",
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
