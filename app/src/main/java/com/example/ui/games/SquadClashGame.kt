package com.example.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.GameId
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GoldMedal
import com.example.ui.theme.NeonLime
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class SquadBot(
    val lane: Int, // 0, 1, 2
    var hp: Int = 100,
    var peeking: Boolean = true,
    var stateTimer: Float = 1.5f
)

@Composable
fun SquadClashGame(
    isBengali: Boolean,
    hapticsEnabled: Boolean,
    onMatchFinished: (score: Int, eliminations: Int, won: Boolean, durationSec: Int) -> Unit,
    onExitToHub: () -> Unit
) {
    val gameInfo = remember { GameCatalog.byId(GameId.SQUAD_CLASH) }

    var resetToken by remember { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    var resultSummary by remember { mutableStateOf<GameResultSummary?>(null) }

    var playerLane by remember { mutableIntStateOf(1) }
    var isPeeking by remember { mutableStateOf(false) }
    var playerHp by remember { mutableIntStateOf(100) }
    var round by remember { mutableIntStateOf(1) }
    var playerRoundsWon by remember { mutableIntStateOf(0) }
    var botRoundsWon by remember { mutableIntStateOf(0) }
    var kills by remember { mutableIntStateOf(0) }
    var grenades by remember { mutableIntStateOf(2) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var frameTick by remember { mutableLongStateOf(0L) }

    val squadBots = remember { mutableStateListOf<SquadBot>() }

    fun spawnRoundBots() {
        squadBots.clear()
        for (lane in 0..2) {
            squadBots.add(
                SquadBot(
                    lane = lane,
                    hp = 90 + round * 15,
                    peeking = lane == 1,
                    stateTimer = 1.0f + Random.nextFloat() * 1.5f
                )
            )
        }
    }

    LaunchedEffect(resetToken) {
        isPaused = false
        resultSummary = null
        playerLane = 1
        isPeeking = false
        playerHp = 100
        round = 1
        playerRoundsWon = 0
        botRoundsWon = 0
        kills = 0
        grenades = 2
        elapsedSec = 0
        spawnRoundBots()
    }

    fun finishClash(won: Boolean) {
        if (resultSummary != null) return
        val score = kills * 140 + playerRoundsWon * 350 + if (won) 500 else 0
        onMatchFinished(score, kills, won, elapsedSec)
        resultSummary = GameResultSummary(
            score = score,
            eliminations = kills,
            won = won,
            headlineBn = if (won) "স্কোয়াড বিজয়!" else "স্কোয়াড পরাজিত!",
            headlineEn = if (won) "SQUAD VICTORY!" else "DEFEATED",
            detailBn = "রাউন্ড স্কোর: $playerRoundsWon - $botRoundsWon",
            detailEn = "Rounds Score: $playerRoundsWon - $botRoundsWon"
        )
    }

    LaunchedEffect(resetToken, isPaused, resultSummary) {
        var secAcc = 0f
        val dt = 0.05f
        while (resultSummary == null) {
            delay(50L)
            if (isPaused) continue

            secAcc += dt
            if (secAcc >= 1f) {
                secAcc -= 1f
                elapsedSec++
            }

            for (bot in squadBots) {
                if (bot.hp <= 0) continue
                bot.stateTimer -= dt
                if (bot.stateTimer <= 0f) {
                    bot.peeking = !bot.peeking
                    bot.stateTimer = if (bot.peeking) 1.3f + Random.nextFloat() else 0.9f + Random.nextFloat()
                }
                if (bot.peeking && isPeeking && bot.lane == playerLane) {
                    // Exchange fire
                    if (Random.nextFloat() < 0.28f) {
                        playerHp -= 7
                    }
                }
            }

            if (playerHp <= 0) {
                botRoundsWon++
                if (botRoundsWon >= 3) {
                    finishClash(won = false)
                } else {
                    round++
                    playerHp = 100
                    grenades = (grenades + 1).coerceAtMost(3)
                    spawnRoundBots()
                }
            } else if (squadBots.all { it.hp <= 0 }) {
                playerRoundsWon++
                if (playerRoundsWon >= 3) {
                    finishClash(won = true)
                } else {
                    round++
                    playerHp = 100
                    grenades = (grenades + 1).coerceAtMost(3)
                    spawnRoundBots()
                }
            }
            frameTick++
        }
    }

    GameArenaScaffold(
        gameInfo = gameInfo,
        isBengali = isBengali,
        isPaused = isPaused,
        onTogglePause = { isPaused = !isPaused },
        resultSummary = resultSummary,
        onRestart = { resetToken++ },
        onExitToHub = onExitToHub,
        hudExtra = {
            Surface(color = NeonLime.copy(alpha = 0.2f), shape = RoundedCornerShape(10.dp)) {
                Text(
                    text = "$playerRoundsWon - $botRoundsWon",
                    color = NeonLime,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Arena Canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val unused = frameTick
                    drawRect(Color(0xFF101827))

                    val laneW = size.width / 3f
                    for (i in 1..2) {
                        drawLine(Color(0xFF1F2B42), Offset(i * laneW, 0f), Offset(i * laneW, size.height), 2f)
                    }

                    // Enemy bots & covers
                    for (bot in squadBots) {
                        val cx = bot.lane * laneW + laneW / 2f
                        val coverY = size.height * 0.26f
                        // Enemy cover wall
                        drawRect(
                            color = Color(0xFF334155),
                            topLeft = Offset(cx - 45f, coverY),
                            size = Size(90f, 22f)
                        )
                        if (bot.hp > 0) {
                            val botY = if (bot.peeking) coverY - 26f else coverY + 6f
                            drawCircle(
                                color = if (bot.peeking) CrimsonAlert else Color(0xFF64748B),
                                radius = 20f,
                                center = Offset(cx, botY)
                            )
                            drawRect(
                                color = NeonLime,
                                topLeft = Offset(cx - 26f, coverY - 58f),
                                size = Size(52f * (bot.hp / (90f + round * 15f)).coerceIn(0f, 1f), 6f)
                            )
                        }
                    }

                    // Player covers
                    for (lane in 0..2) {
                        val cx = lane * laneW + laneW / 2f
                        val pCoverY = size.height * 0.78f
                        drawRect(
                            color = if (lane == playerLane) CyberCyan.copy(alpha = 0.7f) else Color(0xFF334155),
                            topLeft = Offset(cx - 48f, pCoverY),
                            size = Size(96f, 26f)
                        )
                        if (lane == playerLane) {
                            val py = if (isPeeking) pCoverY - 24f else pCoverY + 18f
                            drawCircle(NeonLime, radius = 22f, center = Offset(cx, py))
                            if (isPeeking) {
                                drawLine(
                                    color = GoldMedal,
                                    start = Offset(cx, py - 22f),
                                    end = Offset(cx, size.height * 0.26f),
                                    strokeWidth = 4f
                                )
                            }
                        }
                    }
                    if (unused < 0L) Unit
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "HP: $playerHp",
                        color = if (playerHp > 35) NeonLime else CrimsonAlert,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = if (isBengali) "রাউন্ড $round • কিলস $kills" else "ROUND $round • KILLS $kills",
                        color = GoldMedal,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            // Bottom Tactical Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceCard)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0, 1, 2).forEach { lane ->
                        val label = when (lane) {
                            0 -> if (isBengali) "বাম কভার" else "LEFT"
                            1 -> if (isBengali) "মাঝ কভার" else "CENTER"
                            else -> if (isBengali) "ডান কভার" else "RIGHT"
                        }
                        Button(
                            onClick = {
                                playerLane = lane
                                isPeeking = false
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("squad_lane_$lane"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (playerLane == lane) CyberCyan else Color(0xFF1F2B42)
                            )
                        ) {
                            Text(
                                text = label,
                                color = if (playerLane == lane) ObsidianBg else TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (grenades > 0 && !isPaused) {
                                grenades--
                                squadBots.forEach { b ->
                                    if (b.hp > 0) {
                                        b.hp -= 55
                                        if (b.hp <= 0) kills++
                                    }
                                }
                            }
                        },
                        enabled = grenades > 0,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("squad_grenade_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber)
                    ) {
                        Text(
                            text = if (isBengali) "গ্রেনেড ($grenades)" else "EMP ($grenades)",
                            color = ObsidianBg,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = {
                            isPeeking = true
                            val target = squadBots.firstOrNull { it.lane == playerLane && it.hp > 0 }
                            if (target != null) {
                                val dmg = if (target.peeking) 38 else 16
                                target.hp -= dmg
                                if (target.hp <= 0) kills++
                            }
                        },
                        modifier = Modifier
                            .weight(1.6f)
                            .height(54.dp)
                            .testTag("squad_fire_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonLime)
                    ) {
                        Text(
                            text = if (isBengali) "পিক ও ফায়ার" else "PEEK & FIRE",
                            color = ObsidianBg,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = { isPeeking = false },
                        modifier = Modifier
                            .weight(0.9f)
                            .height(54.dp)
                            .testTag("squad_cover_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF283552))
                    ) {
                        Text(
                            text = if (isBengali) "কভার" else "DUCK",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
