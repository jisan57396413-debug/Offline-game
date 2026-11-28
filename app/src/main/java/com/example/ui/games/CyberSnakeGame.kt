package com.example.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.data.GameId
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GoldMedal
import com.example.ui.theme.NeonLime
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TacticalAmber
import kotlinx.coroutines.delay
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class EnergyOrb(
    var x: Float,
    var y: Float,
    val value: Int,
    val color: Color
)

private class SnakeEntity(
    val id: Int,
    val color: Color,
    var angle: Float,
    var targetLength: Int,
    val segments: MutableList<Offset>
)

@Composable
fun CyberSnakeGame(
    isBengali: Boolean,
    hapticsEnabled: Boolean,
    onMatchFinished: (score: Int, eliminations: Int, won: Boolean, durationSec: Int) -> Unit,
    onExitToHub: () -> Unit
) {
    val gameInfo = remember { GameCatalog.byId(GameId.CYBER_SNAKE) }
    val arenaSize = 1500f

    var resetToken by remember { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    var resultSummary by remember { mutableStateOf<GameResultSummary?>(null) }

    var playerAngle by remember { mutableFloatStateOf(0f) }
    var isBoosting by remember { mutableStateOf(false) }
    var eliminations by remember { mutableIntStateOf(0) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var frameTick by remember { mutableLongStateOf(0L) }

    val playerSegments = remember { mutableStateListOf<Offset>() }
    var playerTargetLength by remember { mutableIntStateOf(16) }
    val aiSnakes = remember { mutableStateListOf<SnakeEntity>() }
    val orbs = remember { mutableStateListOf<EnergyOrb>() }

    fun spawnAiSnake(id: Int): SnakeEntity {
        val sx = 200f + Random.nextFloat() * (arenaSize - 400f)
        val sy = 200f + Random.nextFloat() * (arenaSize - 400f)
        val palette = listOf(CrimsonAlert, TacticalAmber, CyberCyan, ElectricViolet, GoldMedal)
        val segs = MutableList(14) { Offset(sx, sy) }
        return SnakeEntity(
            id = id,
            color = palette[id % palette.size],
            angle = Random.nextFloat() * 6.28f,
            targetLength = 14 + Random.nextInt(12),
            segments = segs
        )
    }

    LaunchedEffect(resetToken) {
        isPaused = false
        resultSummary = null
        playerAngle = 0f
        isBoosting = false
        eliminations = 0
        elapsedSec = 0
        playerTargetLength = 16
        playerSegments.clear()
        val start = Offset(arenaSize / 2f, arenaSize / 2f)
        repeat(16) { playerSegments.add(start) }

        aiSnakes.clear()
        repeat(6) { idx -> aiSnakes.add(spawnAiSnake(idx + 1)) }

        orbs.clear()
        repeat(55) {
            orbs.add(
                EnergyOrb(
                    x = 80f + Random.nextFloat() * (arenaSize - 160f),
                    y = 80f + Random.nextFloat() * (arenaSize - 160f),
                    value = 1,
                    color = listOf(NeonLime, CyberCyan, GoldMedal, TacticalAmber).random()
                )
            )
        }
    }

    fun endSnakeGame(won: Boolean) {
        if (resultSummary != null) return
        val score = playerSegments.size * 15 + eliminations * 150
        onMatchFinished(score, eliminations, won, elapsedSec)
        resultSummary = GameResultSummary(
            score = score,
            eliminations = eliminations,
            won = won,
            headlineBn = if (won) "অ্যারেনা কিং!" else "স্নেক ক্র্যাশ!",
            headlineEn = if (won) "ARENA CHAMPION!" else "CRASHED!",
            detailBn = "দৈর্ঘ্য: ${playerSegments.size} • AI স্নেক ধ্বংস: $eliminations",
            detailEn = "Length: ${playerSegments.size} • AI snakes eliminated: $eliminations"
        )
    }

    LaunchedEffect(resetToken, isPaused, resultSummary) {
        var secAcc = 0f
        val dt = 0.033f
        while (resultSummary == null) {
            delay(33L)
            if (isPaused || playerSegments.isEmpty()) continue

            secAcc += dt
            if (secAcc >= 1f) {
                secAcc -= 1f
                elapsedSec++
            }

            // Maintain orb count
            while (orbs.size < 55) {
                orbs.add(
                    EnergyOrb(
                        x = 80f + Random.nextFloat() * (arenaSize - 160f),
                        y = 80f + Random.nextFloat() * (arenaSize - 160f),
                        value = 1,
                        color = listOf(NeonLime, CyberCyan, GoldMedal, TacticalAmber).random()
                    )
                )
            }

            // Move player head
            val speed = if (isBoosting && playerTargetLength > 10) 270f else 175f
            if (isBoosting && frameTick % 12L == 0L && playerTargetLength > 10) {
                playerTargetLength--
            }
            val head = playerSegments.first()
            val newHead = Offset(head.x + cos(playerAngle) * speed * dt, head.y + sin(playerAngle) * speed * dt)
            if (newHead.x < 20f || newHead.x > arenaSize - 20f || newHead.y < 20f || newHead.y > arenaSize - 20f) {
                endSnakeGame(won = false)
                break
            }
            playerSegments.add(0, newHead)
            while (playerSegments.size > playerTargetLength) {
                playerSegments.removeAt(playerSegments.lastIndex)
            }

            // Player eat orbs
            val orbIter = orbs.iterator()
            while (orbIter.hasNext()) {
                val orb = orbIter.next()
                if (hypot(newHead.x - orb.x, newHead.y - orb.y) < 26f) {
                    playerTargetLength += orb.value
                    orbs.remove(orb)
                    break
                }
            }

            // Move AI snakes & collisions
            val deadSnakes = mutableListOf<SnakeEntity>()
            for (snake in aiSnakes) {
                val sHead = snake.segments.first()
                // Steer away from walls or toward nearest orb
                if (sHead.x < 120f || sHead.x > arenaSize - 120f || sHead.y < 120f || sHead.y > arenaSize - 120f) {
                    snake.angle = atan2(arenaSize / 2f - sHead.y, arenaSize / 2f - sHead.x)
                } else if (frameTick % 10L == 0L) {
                    val nearestOrb = orbs.minByOrNull { hypot(it.x - sHead.x, it.y - sHead.y) }
                    if (nearestOrb != null) {
                        snake.angle = atan2(nearestOrb.y - sHead.y, nearestOrb.x - sHead.x)
                    }
                }
                val sNew = Offset(
                    sHead.x + cos(snake.angle) * 155f * dt,
                    sHead.y + sin(snake.angle) * 155f * dt
                )
                snake.segments.add(0, sNew)
                while (snake.segments.size > snake.targetLength) {
                    snake.segments.removeAt(snake.segments.lastIndex)
                }

                // Check if AI head hits player body
                var aiCrashed = false
                for (i in 2 until playerSegments.size) {
                    if (hypot(sNew.x - playerSegments[i].x, sNew.y - playerSegments[i].y) < 22f) {
                        aiCrashed = true
                        break
                    }
                }
                if (aiCrashed) {
                    eliminations++
                    snake.segments.forEachIndexed { idx, pos ->
                        if (idx % 2 == 0) orbs.add(EnergyOrb(pos.x, pos.y, 2, snake.color))
                    }
                    deadSnakes.add(snake)
                    continue
                }

                // Check if player head hits AI body
                for (seg in snake.segments) {
                    if (hypot(newHead.x - seg.x, newHead.y - seg.y) < 20f) {
                        endSnakeGame(won = false)
                        break
                    }
                }
            }

            if (deadSnakes.isNotEmpty()) {
                aiSnakes.removeAll(deadSnakes)
                deadSnakes.forEach { old -> aiSnakes.add(spawnAiSnake(old.id + 10)) }
            }

            if (playerTargetLength >= 85) {
                endSnakeGame(won = true)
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
                    text = if (isBengali) "দৈর্ঘ্য ${playerSegments.size}" else "LEN ${playerSegments.size}",
                    color = NeonLime,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        if (hypot(dragAmount.x, dragAmount.y) > 2f) {
                            playerAngle = atan2(dragAmount.y, dragAmount.x)
                        }
                    }
                }
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF090E18))
            ) {
                val unused = frameTick
                val head = playerSegments.firstOrNull() ?: Offset(arenaSize / 2f, arenaSize / 2f)
                val camX = head.x - size.width / 2f
                val camY = head.y - size.height / 2f

                drawRect(
                    color = CrimsonAlert.copy(alpha = 0.6f),
                    topLeft = Offset(-camX, -camY),
                    size = Size(arenaSize, arenaSize),
                    style = Stroke(6f)
                )

                for (orb in orbs) {
                    drawCircle(orb.color.copy(alpha = 0.28f), radius = 12f, center = Offset(orb.x - camX, orb.y - camY))
                    drawCircle(orb.color, radius = 6f, center = Offset(orb.x - camX, orb.y - camY))
                }

                for (snake in aiSnakes) {
                    for (i in snake.segments.indices.reversed()) {
                        val s = snake.segments[i]
                        drawCircle(
                            color = if (i == 0) Color.White else snake.color,
                            radius = if (i == 0) 14f else 11f,
                            center = Offset(s.x - camX, s.y - camY)
                        )
                    }
                }

                for (i in playerSegments.indices.reversed()) {
                    val s = playerSegments[i]
                    drawCircle(
                        color = if (i == 0) Color.White else NeonLime,
                        radius = if (i == 0) 16f else 13f,
                        center = Offset(s.x - camX, s.y - camY)
                    )
                }
                if (unused < 0L) Unit
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { isBoosting = !isBoosting },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isBoosting) TacticalAmber else CyberCyan
                    ),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("snake_boost_button")
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = "Boost", tint = ObsidianBg)
                    Text(
                        text = if (isBoosting) (if (isBengali) "বুস্ট চালু" else "BOOST ON") else (if (isBengali) "বুস্ট" else "BOOST"),
                        color = ObsidianBg,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
