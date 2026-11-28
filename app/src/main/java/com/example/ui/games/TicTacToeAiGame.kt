package com.example.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.random.Random

private enum class AiDifficulty(val labelBn: String, val labelEn: String) {
    CASUAL("সহজ AI", "Easy"),
    TACTICAL("মিডিয়াম AI", "Medium"),
    MINIMAX("বস AI", "Unbeatable")
}

@Composable
fun TicTacToeAiGame(
    isBengali: Boolean,
    hapticsEnabled: Boolean,
    onMatchFinished: (score: Int, eliminations: Int, won: Boolean, durationSec: Int) -> Unit,
    onExitToHub: () -> Unit
) {
    val gameInfo = remember { GameCatalog.byId(GameId.TICTACTOE_AI) }

    var isPaused by remember { mutableStateOf(false) }
    var resultSummary by remember { mutableStateOf<GameResultSummary?>(null) }
    var difficulty by remember { mutableStateOf(AiDifficulty.TACTICAL) }
    var board by remember { mutableStateOf(List(9) { "" }) }
    var wins by remember { mutableIntStateOf(0) }
    var draws by remember { mutableIntStateOf(0) }

    fun checkWinner(b: List<String>): String? {
        val lines = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        for (line in lines) {
            val a = b[line[0]]
            if (a.isNotEmpty() && a == b[line[1]] && a == b[line[2]]) return a
        }
        return null
    }

    fun minimax(b: MutableList<String>, isMax: Boolean): Int {
        val w = checkWinner(b)
        if (w == "O") return 10
        if (w == "X") return -10
        if (b.none { it.isEmpty() }) return 0

        var best = if (isMax) -100 else 100
        for (i in 0..8) {
            if (b[i].isEmpty()) {
                b[i] = if (isMax) "O" else "X"
                val score = minimax(b, !isMax)
                b[i] = ""
                best = if (isMax) maxOf(best, score) else minOf(best, score)
            }
        }
        return best
    }

    fun pickAiMove(b: List<String>): Int {
        val empties = b.indices.filter { b[it].isEmpty() }
        if (empties.isEmpty()) return -1
        val useSmart = when (difficulty) {
            AiDifficulty.CASUAL -> Random.nextFloat() < 0.25f
            AiDifficulty.TACTICAL -> Random.nextFloat() < 0.7f
            AiDifficulty.MINIMAX -> true
        }
        if (!useSmart) return empties.random()

        var bestScore = -1000
        var bestIdx = empties.first()
        val copy = b.toMutableList()
        for (idx in empties) {
            copy[idx] = "O"
            val score = minimax(copy, false)
            copy[idx] = ""
            if (score > bestScore) {
                bestScore = score
                bestIdx = idx
            }
        }
        return bestIdx
    }

    fun resetRound() {
        board = List(9) { "" }
        resultSummary = null
        isPaused = false
    }

    fun onCellTap(index: Int) {
        if (isPaused || resultSummary != null || board[index].isNotEmpty()) return
        val next = board.toMutableList()
        next[index] = "X"
        val playerWin = checkWinner(next)
        if (playerWin == "X") {
            board = next
            wins++
            val score = when (difficulty) {
                AiDifficulty.CASUAL -> 150
                AiDifficulty.TACTICAL -> 300
                AiDifficulty.MINIMAX -> 600
            }
            onMatchFinished(score, 1, true, 0)
            resultSummary = GameResultSummary(
                score = score,
                won = true,
                headlineBn = "আপনি জিতেছেন!",
                headlineEn = "YOU WIN!",
                detailBn = "AI বটকে পরাজিত করেছেন।",
                detailEn = "Outsmarted the AI opponent."
            )
            return
        }
        if (next.none { it.isEmpty() }) {
            board = next
            draws++
            onMatchFinished(100, 0, false, 0)
            resultSummary = GameResultSummary(
                score = 100,
                won = false,
                headlineBn = "ম্যাচ ড্র!",
                headlineEn = "DRAW MATCH",
                detailBn = "AI-এর সাথে সমান সমান লড়াই হয়েছে!",
                detailEn = "Stalemate against the AI."
            )
            return
        }

        val aiIdx = pickAiMove(next)
        if (aiIdx >= 0) next[aiIdx] = "O"
        board = next

        val aiWin = checkWinner(next)
        if (aiWin == "O") {
            onMatchFinished(50, 0, false, 0)
            resultSummary = GameResultSummary(
                score = 50,
                won = false,
                headlineBn = "AI জিতেছে!",
                headlineEn = "AI WINS",
                detailBn = "আবার চেষ্টা করে দেখো!",
                detailEn = "Try another opening move!"
            )
        } else if (next.none { it.isEmpty() }) {
            draws++
            onMatchFinished(100, 0, false, 0)
            resultSummary = GameResultSummary(
                score = 100,
                won = false,
                headlineBn = "ম্যাচ ড্র!",
                headlineEn = "DRAW MATCH",
                detailBn = "AI-এর সাথে সমান সমান লড়াই হয়েছে!",
                detailEn = "Stalemate against the AI."
            )
        }
    }

    GameArenaScaffold(
        gameInfo = gameInfo,
        isBengali = isBengali,
        isPaused = isPaused,
        onTogglePause = { isPaused = !isPaused },
        resultSummary = resultSummary,
        onRestart = { resetRound() },
        onExitToHub = onExitToHub,
        hudExtra = {
            Surface(color = GoldMedal.copy(alpha = 0.2f), shape = RoundedCornerShape(10.dp)) {
                Text(
                    text = "W:$wins D:$draws",
                    color = GoldMedal,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AiDifficulty.entries.forEach { mode ->
                    FilterChip(
                        selected = difficulty == mode,
                        onClick = {
                            difficulty = mode
                            resetRound()
                        },
                        label = {
                            Text(
                                text = if (isBengali) mode.labelBn else mode.labelEn,
                                fontSize = 12.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldMedal,
                            selectedLabelColor = ObsidianBg
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = if (isBengali) "আপনার চাল (X) • প্রতিপক্ষ AI (O)" else "Your Turn (X) • Opponent AI (O)",
                style = MaterialTheme.typography.titleMedium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(SurfaceCard)
                    .border(1.5.dp, GoldMedal.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (r in 0..2) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (c in 0..2) {
                            val idx = r * 3 + c
                            val mark = board[idx]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(SurfaceElevated)
                                    .clickable { onCellTap(idx) }
                                    .testTag("ttt_cell_$idx"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mark,
                                    fontSize = 46.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (mark) {
                                        "X" -> NeonLime
                                        "O" -> CrimsonAlert
                                        else -> TextPrimary
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
