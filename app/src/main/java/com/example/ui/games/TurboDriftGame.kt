package com.example.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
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
import kotlin.math.abs
import kotlin.random.Random

private data class RoadEntity(
    val id: Int,
    val lane: Int, // 0..3
    var yNorm: Float, // -0.15f..1.2f
    val isOrb: Boolean,
    val color: Color,
    val speedFactor: Float
)

@Composable
fun TurboDriftGame(
    isBengali: Boolean,
    hapticsEnabled: Boolean,
    onMatchFinished: (score: Int, eliminations: Int, won: Boolean, durationSec: Int) -> Unit,
    onExitToHub: () -> Unit
) {
    val gameInfo = remember { GameCatalog.byId(GameId.TURBO_DRIFT) }
    val haptic = LocalHapticFeedback.current

    var resetToken by remember { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    var resultSummary by remember { mutableStateOf<GameResultSummary?>(null) }

    var playerLane by remember { mutableIntStateOf(1) }
    var playerVisualLane by remember { mutableFloatStateOf(1f) }
    var shields by remember { mutableIntStateOf(3) }
    var nitro by remember { mutableFloatStateOf(50f) }
    var nitroActiveTimer by remember { mutableFloatStateOf(0f) }
    var distanceScore by remember { mutableIntStateOf(0) }
    var overtakes by remember { mutableIntStateOf(0) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var roadScroll by remember { mutableFloatStateOf(0f) }
    var frameTick by remember { mutableLongStateOf(0L) }
    var dragAccum by remember { mutableFloatStateOf(0f) }

    val entities = remember { mutableStateListOf<RoadEntity>() }

    LaunchedEffect(resetToken) {
        isPaused = false
        resultSummary = null
        playerLane = 1
        playerVisualLane = 1f
        shields = 3
        nitro = 50f
        nitroActiveTimer = 0f
        distanceScore = 0
        overtakes = 0
        elapsedSec = 0
        roadScroll = 0f
        entities.clear()
    }

    fun finishRace() {
        if (resultSummary != null) return
        val won = distanceScore >= 1200
        onMatchFinished(distanceScore, overtakes, won, elapsedSec)
        resultSummary = GameResultSummary(
            score = distanceScore,
            eliminations = overtakes,
            won = won,
            headlineBn = if (won) "টার্বো চ্যাম্পিয়ন!" else "রেস শেষ!",
            headlineEn = if (won) "TURBO CHAMPION!" else "CRASHED OUT",
            detailBn = "ওভারটেক করা গাড়ি: $overtakes • সময়: ${elapsedSec}s",
            detailEn = "Rivals overtaken: $overtakes • Time: ${elapsedSec}s"
        )
    }

    LaunchedEffect(resetToken, isPaused, resultSummary) {
        var spawnTimer = 0f
        var secAcc = 0f
        val dt = 0.033f
        while (resultSummary == null) {
            delay(33L)
            if (isPaused) continue

            secAcc += dt
            if (secAcc >= 1f) {
                secAcc -= 1f
                elapsedSec++
            }

            if (nitroActiveTimer > 0f) {
                nitroActiveTimer = (nitroActiveTimer - dt).coerceAtLeast(0f)
            }

            val boostMult = if (nitroActiveTimer > 0f) 1.75f else 1f
            val baseSpeed = (0.48f + (elapsedSec * 0.01f).coerceAtMost(0.45f)) * boostMult
            roadScroll = (roadScroll + baseSpeed * 3.5f * dt) % 1f
            distanceScore += (baseSpeed * 18f).toInt()

            // Smooth lane interpolation
            playerVisualLane += (playerLane - playerVisualLane) * 0.28f

            spawnTimer -= dt * boostMult
            if (spawnTimer <= 0f) {
                spawnTimer = (0.62f - elapsedSec * 0.004f).coerceAtLeast(0.28f)
                val lane = Random.nextInt(4)
                val isOrb = Random.nextFloat() < 0.30f
                entities.add(
                    RoadEntity(
                        id = Random.nextInt(),
                        lane = lane,
                        yNorm = -0.12f,
                        isOrb = isOrb,
                        color = if (isOrb) CyberCyan else listOf(CrimsonAlert, TacticalAmber, GoldMedal).random(),
                        speedFactor = if (isOrb) 1f else 0.72f + Random.nextFloat() * 0.28f
                    )
                )
            }

            val toRemove = mutableListOf<RoadEntity>()
            for (e in entities) {
                e.yNorm += baseSpeed * e.speedFactor * dt
                val closeY = abs(e.yNorm - 0.80f) < 0.085f
                val closeLane = abs(e.lane - playerVisualLane) < 0.48f
                if (closeY && closeLane) {
                    if (e.isOrb) {
                        nitro = (nitro + 25f).coerceAtMost(100f)
                        distanceScore += 80
                    } else if (nitroActiveTimer <= 0f) {
                        shields--
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    } else {
                        // Smash rival during nitro!
                        overtakes++
                        distanceScore += 120
                    }
                    toRemove.add(e)
                } else if (e.yNorm > 1.15f) {
                    if (!e.isOrb) overtakes++
                    toRemove.add(e)
                }
            }
            entities.removeAll(toRemove)

            if (shields <= 0) {
                finishRace()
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
            Surface(color = GoldMedal.copy(alpha = 0.2f), shape = RoundedCornerShape(10.dp)) {
                Text(
                    text = "$distanceScore m",
                    color = GoldMedal,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragEnd = { dragAccum = 0f },
                            onDragCancel = { dragAccum = 0f }
                        ) { change, dragAmount ->
                            change.consume()
                            dragAccum += dragAmount
                            if (dragAccum > 65f) {
                                playerLane = (playerLane + 1).coerceAtMost(3)
                                dragAccum = 0f
                            } else if (dragAccum < -65f) {
                                playerLane = (playerLane - 1).coerceAtLeast(0)
                                dragAccum = 0f
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val unused = frameTick
                    drawRect(Color(0xFF0A0F1A))

                    val roadMargin = size.width * 0.08f
                    val roadW = size.width - roadMargin * 2
                    val laneW = roadW / 4f

                    // Asphalt road
                    drawRect(Color(0xFF151E30), Offset(roadMargin, 0f), Size(roadW, size.height))
                    // Neon shoulder lines
                    drawRect(CyberCyan, Offset(roadMargin - 4f, 0f), Size(4f, size.height))
                    drawRect(TacticalAmber, Offset(roadMargin + roadW, 0f), Size(4f, size.height))

                    // Scrolling lane dividers
                    val dashH = 55f
                    val gap = 45f
                    val step = dashH + gap
                    for (lane in 1..3) {
                        val lx = roadMargin + lane * laneW
                        var y = (roadScroll * step) - step
                        while (y < size.height) {
                            drawLine(Color(0xFF334155), Offset(lx, y), Offset(lx, y + dashH), 4f)
                            y += step
                        }
                    }

                    // Rival cars & nitro orbs
                    for (e in entities) {
                        val cx = roadMargin + e.lane * laneW + laneW / 2f
                        val cy = e.yNorm * size.height
                        if (e.isOrb) {
                            drawCircle(CyberCyan.copy(alpha = 0.25f), radius = 24f, center = Offset(cx, cy))
                            drawCircle(CyberCyan, radius = 12f, center = Offset(cx, cy))
                        } else {
                            val cw = laneW * 0.54f
                            val ch = 76f
                            drawRoundRect(
                                color = e.color,
                                topLeft = Offset(cx - cw / 2f, cy - ch / 2f),
                                size = Size(cw, ch),
                                cornerRadius = CornerRadius(14f, 14f)
                            )
                            drawRoundRect(
                                color = Color(0xFF0B0F19),
                                topLeft = Offset(cx - cw * 0.34f, cy - ch * 0.1f),
                                size = Size(cw * 0.68f, ch * 0.35f),
                                cornerRadius = CornerRadius(8f, 8f)
                            )
                        }
                    }

                    // Player Supercar
                    val px = roadMargin + playerVisualLane * laneW + laneW / 2f
                    val py = size.height * 0.80f
                    val carW = laneW * 0.56f
                    val carH = 82f
                    if (nitroActiveTimer > 0f) {
                        drawCircle(CyberCyan.copy(alpha = 0.32f), radius = 56f, center = Offset(px, py + 14f))
                    }
                    drawRoundRect(
                        color = if (nitroActiveTimer > 0f) CyberCyan else NeonLime,
                        topLeft = Offset(px - carW / 2f, py - carH / 2f),
                        size = Size(carW, carH),
                        cornerRadius = CornerRadius(16f, 16f)
                    )
                    drawRoundRect(
                        color = ObsidianBg,
                        topLeft = Offset(px - carW * 0.34f, py - carH * 0.25f),
                        size = Size(carW * 0.68f, carH * 0.35f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    if (unused < 0L) Unit
                }

                // HUD: Shields + Nitro
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(color = ObsidianBg.copy(alpha = 0.78f), shape = RoundedCornerShape(12.dp)) {
                        Text(
                            text = if (isBengali) "শিল্ড: $shields/৩" else "SHIELD: $shields/3",
                            color = if (shields > 1) NeonLime else CrimsonAlert,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianBg.copy(alpha = 0.78f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text("NITRO ${nitro.toInt()}%", color = CyberCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (nitro / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .width(110.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = CyberCyan,
                            trackColor = Color.White.copy(alpha = 0.15f)
                        )
                    }
                }
            }

            // Bottom Steering + Nitro
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceCard)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { playerLane = (playerLane - 1).coerceAtLeast(0) },
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .testTag("drift_left_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F2B42))
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Left", tint = TextPrimary)
                }

                Button(
                    onClick = {
                        if (nitro >= 40f && nitroActiveTimer <= 0f) {
                            nitro -= 40f
                            nitroActiveTimer = 2.8f
                        }
                    },
                    enabled = nitro >= 40f,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(58.dp)
                        .testTag("drift_nitro_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberCyan,
                        disabledContainerColor = Color(0xFF1F2B42)
                    )
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = "Nitro", tint = ObsidianBg)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("NITRO", color = ObsidianBg, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { playerLane = (playerLane + 1).coerceAtMost(3) },
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .testTag("drift_right_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F2B42))
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Right", tint = TextPrimary)
                }
            }
        }
    }
}
