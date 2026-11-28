package com.example.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.GameId
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GoldMedal
import com.example.ui.theme.NeonLime
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.random.Random

private enum class SwipeDir { UP, DOWN, LEFT, RIGHT }

@Composable
fun Neon2048Game(
    isBengali: Boolean,
    hapticsEnabled: Boolean,
    onMatchFinished: (score: Int, eliminations: Int, won: Boolean, durationSec: Int) -> Unit,
    onExitToHub: () -> Unit
) {
    val gameInfo = remember { GameCatalog.byId(GameId.NEON_2048) }

    var resetToken by remember { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    var resultSummary by remember { mutableStateOf<GameResultSummary?>(null) }

    var board by remember { mutableStateOf(List(4) { List(4) { 0 } }) }
    var previousBoard by remember { mutableStateOf<List<List<Int>>?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var previousScore by remember { mutableIntStateOf(0) }
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }

    fun spawnTile(grid: List<List<Int>>): List<List<Int>> {
        val empties = mutableListOf<Pair<Int, Int>>()
        for (r in 0..3) for (c in 0..3) if (grid[r][c] == 0) empties.add(r to c)
        if (empties.isEmpty()) return grid
        val (r, c) = empties.random()
        val next = grid.map { it.toMutableList() }
        next[r][c] = if (Random.nextFloat() < 0.9f) 2 else 4
        return next
    }

    fun hasMoves(grid: List<List<Int>>): Boolean {
        for (r in 0..3) {
            for (c in 0..3) {
                if (grid[r][c] == 0) return true
                if (r < 3 && grid[r][c] == grid[r + 1][c]) return true
                if (c < 3 && grid[r][c] == grid[r][c + 1]) return true
            }
        }
        return false
    }

    fun slideLine(line: List<Int>): Pair<List<Int>, Int> {
        val nonZero = line.filter { it != 0 }.toMutableList()
        val merged = mutableListOf<Int>()
        var gained = 0
        var i = 0
        while (i < nonZero.size) {
            if (i + 1 < nonZero.size && nonZero[i] == nonZero[i + 1]) {
                val sum = nonZero[i] * 2
                merged.add(sum)
                gained += sum
                i += 2
            } else {
                merged.add(nonZero[i])
                i++
            }
        }
        while (merged.size < 4) merged.add(0)
        return merged to gained
    }

    fun makeMove(dir: SwipeDir) {
        if (isPaused || resultSummary != null) return
        val working = board.map { it.toMutableList() }.toMutableList()
        var totalGain = 0

        when (dir) {
            SwipeDir.LEFT -> {
                for (r in 0..3) {
                    val (nl, g) = slideLine(working[r])
                    working[r] = nl.toMutableList()
                    totalGain += g
                }
            }
            SwipeDir.RIGHT -> {
                for (r in 0..3) {
                    val (nl, g) = slideLine(working[r].reversed())
                    working[r] = nl.reversed().toMutableList()
                    totalGain += g
                }
            }
            SwipeDir.UP -> {
                for (c in 0..3) {
                    val col = (0..3).map { r -> working[r][c] }
                    val (nl, g) = slideLine(col)
                    for (r in 0..3) working[r][c] = nl[r]
                    totalGain += g
                }
            }
            SwipeDir.DOWN -> {
                for (c in 0..3) {
                    val col = (0..3).map { r -> working[r][c] }.reversed()
                    val (nl, g) = slideLine(col)
                    val rev = nl.reversed()
                    for (r in 0..3) working[r][c] = rev[r]
                    totalGain += g
                }
            }
        }

        if (working != board) {
            previousBoard = board
            previousScore = score
            val updated = spawnTile(working)
            board = updated
            score += totalGain

            val maxTile = updated.flatten().maxOrNull() ?: 0
            if (maxTile >= 2048) {
                onMatchFinished(score, 0, true, 0)
                resultSummary = GameResultSummary(
                    score = score,
                    won = true,
                    headlineBn = "২০৪৮ সম্পূর্ণ!",
                    headlineEn = "2048 ACHIEVED!",
                    detailBn = "অসাধারণ লজিক! সর্বোচ্চ টাইল: $maxTile",
                    detailEn = "Master strategist! Highest tile: $maxTile"
                )
            } else if (!hasMoves(updated)) {
                onMatchFinished(score, 0, false, 0)
                resultSummary = GameResultSummary(
                    score = score,
                    won = false,
                    headlineBn = "গেম ওভার",
                    headlineEn = "NO MOVES LEFT",
                    detailBn = "সর্বোচ্চ টাইল: $maxTile",
                    detailEn = "Highest tile reached: $maxTile"
                )
            }
        }
    }

    LaunchedEffect(resetToken) {
        isPaused = false
        resultSummary = null
        score = 0
        previousBoard = null
        var grid = List(4) { List(4) { 0 } }
        grid = spawnTile(grid)
        grid = spawnTile(grid)
        board = grid
    }

    fun tileColor(value: Int): Color = when (value) {
        0 -> SurfaceElevated
        2 -> Color(0xFF1E293B)
        4 -> Color(0xFF27374D)
        8 -> TacticalAmber.copy(alpha = 0.85f)
        16 -> Color(0xFFFF5252)
        32 -> ElectricViolet
        64 -> CyberCyan.copy(alpha = 0.85f)
        128 -> NeonLime.copy(alpha = 0.85f)
        256 -> GoldMedal.copy(alpha = 0.9f)
        else -> NeonLime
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
            Surface(color = ElectricViolet.copy(alpha = 0.25f), shape = RoundedCornerShape(10.dp)) {
                Text(
                    text = "$score",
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
                .padding(16.dp)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = {
                            if (abs(dragX) > abs(dragY)) {
                                if (dragX > 40f) makeMove(SwipeDir.RIGHT) else if (dragX < -40f) makeMove(SwipeDir.LEFT)
                            } else {
                                if (dragY > 40f) makeMove(SwipeDir.DOWN) else if (dragY < -40f) makeMove(SwipeDir.UP)
                            }
                            dragX = 0f
                            dragY = 0f
                        }
                    ) { change, dragAmount ->
                        change.consume()
                        dragX += dragAmount.x
                        dragY += dragAmount.y
                    }
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isBengali) "স্কোর: $score" else "SCORE: $score",
                        style = MaterialTheme.typography.headlineSmall,
                        color = NeonLime
                    )
                    Text(
                        text = if (isBengali) "বোর্ডে সোয়াইপ করো" else "Swipe board to merge tiles",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                Button(
                    onClick = {
                        previousBoard?.let {
                            board = it
                            score = previousScore
                            previousBoard = null
                        }
                    },
                    enabled = previousBoard != null,
                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceElevated),
                    modifier = Modifier.testTag("2048_undo_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo", tint = CyberCyan)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isBengali) "আনডু" else "Undo", color = CyberCyan)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 4x4 Grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(SurfaceCard)
                    .border(1.5.dp, ElectricViolet.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (r in 0..3) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (c in 0..3) {
                            val value = board[r][c]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(tileColor(value)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (value > 0) {
                                    Text(
                                        text = "$value",
                                        fontSize = if (value >= 1024) 20.sp else 26.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (value >= 64) ObsidianBg else TextPrimary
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
