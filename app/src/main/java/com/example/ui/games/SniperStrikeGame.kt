package com.example.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ZoomIn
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class SniperTarget(
    val id: Int,
    var normX: Float, // 0f..1f
    var normY: Float, // 0.25f..0.75f
    var vx: Float,
    var timerToShoot: Float,
    val maxTimer: Float
)

@Composable
fun SniperStrikeGame(
    isBengali: Boolean,
    hapticsEnabled: Boolean,
    onMatchFinished: (score: Int, eliminations: Int, won: Boolean, durationSec: Int) -> Unit,
    onExitToHub: () -> Unit
) {
    val gameInfo = remember { GameCatalog.byId(GameId.SNIPER_STRIKE) }
    val haptic = LocalHapticFeedback.current

    var resetToken by remember { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    var resultSummary by remember { mutableStateOf<GameResultSummary?>(null) }

    var aimX by remember { mutableFloatStateOf(0.5f) }
    var aimY by remember { mutableFloatStateOf(0.5f) }
    var zoomLevel by remember { mutableIntStateOf(1) } // 1x, 2x, 4x
    var hp by remember { mutableIntStateOf(100) }
    var ammo by remember { mutableIntStateOf(8) }
    var score by remember { mutableIntStateOf(0) }
    var kills by remember { mutableIntStateOf(0) }
    var headshots by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(60) }
    var feedbackBanner by remember { mutableStateOf("") }
    var frameTick by remember { mutableLongStateOf(0L) }

    val targets = remember { mutableStateListOf<SniperTarget>() }

    LaunchedEffect(resetToken) {
        isPaused = false
        resultSummary = null
        aimX = 0.5f
        aimY = 0.5f
        zoomLevel = 1
        hp = 100
        ammo = 8
        score = 0
        kills = 0
        headshots = 0
        timeLeft = 60
        feedbackBanner = ""
        targets.clear()
        repeat(3) { i ->
            targets.add(
                SniperTarget(
                    id = i + 1,
                    normX = 0.15f + Random.nextFloat() * 0.7f,
                    normY = 0.34f + Random.nextFloat() * 0.35f,
                    vx = (Random.nextFloat() - 0.5f) * 0.18f,
                    timerToShoot = 3.6f + Random.nextFloat() * 2f,
                    maxTimer = 5f
                )
            )
        }
    }

    fun finishMission(won: Boolean) {
        if (resultSummary != null) return
        val duration = 60 - timeLeft
        onMatchFinished(score, kills, won, duration)
        resultSummary = GameResultSummary(
            score = score,
            eliminations = kills,
            won = won,
            headlineBn = if (won) "মিশন সম্পন্ন!" else "অভিযান ব্যর্থ!",
            headlineEn = if (won) "MISSION ACCOMPLISHED" else "AGENT DOWN",
            detailBn = "হেডশট: $headshots • মোট শত্রু ঘায়েল: $kills",
            detailEn = "Headshots: $headshots • Hostiles neutralized: $kills"
        )
    }

    fun fireShot() {
        if (isPaused || resultSummary != null) return
        if (ammo <= 0) {
            feedbackBanner = if (isBengali) "রিলোড করো!" else "RELOAD!"
            return
        }
        ammo--
        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)

        val swayOffsetX = if (zoomLevel > 1) sin(frameTick * 0.1f) * 0.008f else 0f
        val swayOffsetY = if (zoomLevel > 1) sin(frameTick * 0.13f) * 0.008f else 0f
        val shotX = aimX + swayOffsetX
        val shotY = aimY + swayOffsetY

        val hitRadius = when (zoomLevel) {
            4 -> 0.048f
            2 -> 0.042f
            else -> 0.036f
        }
        var hitTarget: SniperTarget? = null
        var isHeadshot = false

        for (t in targets) {
            val headDist = hypot(shotX - t.normX, shotY - (t.normY - 0.025f))
            val bodyDist = hypot(shotX - t.normX, shotY - t.normY)
            if (headDist < hitRadius * 0.65f) {
                hitTarget = t
                isHeadshot = true
                break
            } else if (bodyDist < hitRadius) {
                hitTarget = t
                break
            }
        }

        if (hitTarget != null) {
            targets.remove(hitTarget)
            kills++
            if (isHeadshot) {
                headshots++
                score += 250
                feedbackBanner = if (isBengali) "হেডশট! +২৫০" else "HEADSHOT! +250"
            } else {
                score += 120
                feedbackBanner = if (isBengali) "টার্গেট ডাউন +১২০" else "ELIMINATED +120"
            }
            // Spawn replacement target
            targets.add(
                SniperTarget(
                    id = Random.nextInt(1000, 99999),
                    normX = 0.12f + Random.nextFloat() * 0.76f,
                    normY = 0.30f + Random.nextFloat() * 0.38f,
                    vx = (Random.nextFloat() - 0.5f) * 0.24f,
                    timerToShoot = 3.2f + Random.nextFloat() * 2.2f,
                    maxTimer = 5f
                )
            )
        } else {
            feedbackBanner = if (isBengali) "মিস!" else "MISS"
        }
    }

    LaunchedEffect(resetToken, isPaused, resultSummary) {
        var secAcc = 0f
        val dt = 0.033f
        while (resultSummary == null) {
            delay(33L)
            if (isPaused) continue

            secAcc += dt
            if (secAcc >= 1f) {
                secAcc -= 1f
                timeLeft--
                if (timeLeft <= 0) {
                    finishMission(won = true)
                    break
                }
            }

            for (t in targets) {
                t.normX += t.vx * dt
                if (t.normX < 0.1f || t.normX > 0.9f) t.vx = -t.vx
                t.timerToShoot -= dt
                if (t.timerToShoot <= 0f) {
                    hp -= 18
                    t.timerToShoot = 3.8f + Random.nextFloat() * 1.6f
                    feedbackBanner = if (isBengali) "শত্রু গুলি করেছে! -১৮ HP" else "TAKING FIRE! -18 HP"
                }
            }

            if (hp <= 0) {
                hp = 0
                finishMission(won = false)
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
            Surface(color = CyberCyan.copy(alpha = 0.18f), shape = RoundedCornerShape(10.dp)) {
                Text(
                    text = "${timeLeft}s",
                    color = CyberCyan,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(zoomLevel) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val sensitivity = when (zoomLevel) {
                            4 -> 0.4f
                            2 -> 0.65f
                            else -> 1f
                        }
                        aimX = (aimX + (dragAmount.x / size.width) * sensitivity).coerceIn(0.05f, 0.95f)
                        aimY = (aimY + (dragAmount.y / size.height) * sensitivity).coerceIn(0.15f, 0.85f)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val unused = frameTick
                // Night outpost sky & ridge
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF070C17), Color(0xFF132038), Color(0xFF1A1E2B))
                    )
                )

                val zoomScale = zoomLevel.toFloat()
                val center = Offset(size.width / 2f, size.height / 2f)
                fun project(nx: Float, ny: Float): Offset {
                    val dx = (nx - aimX) * size.width * zoomScale
                    val dy = (ny - aimY) * size.height * zoomScale
                    return Offset(center.x + dx, center.y + dy)
                }

                // Horizon bunkers
                val bunkers = listOf(0.2f, 0.5f, 0.8f)
                for (bx in bunkers) {
                    val p = project(bx, 0.52f)
                    drawRect(
                        color = Color(0xFF24324A),
                        topLeft = Offset(p.x - 55f * zoomScale, p.y),
                        size = Size(110f * zoomScale, 75f * zoomScale)
                    )
                }

                // Enemy targets
                for (t in targets) {
                    val pos = project(t.normX, t.normY)
                    val radius = 16f * zoomScale
                    // Enemy body & head
                    drawRect(
                        color = CrimsonAlert,
                        topLeft = Offset(pos.x - radius * 0.7f, pos.y - radius * 0.3f),
                        size = Size(radius * 1.4f, radius * 2.0f)
                    )
                    drawCircle(
                        color = TacticalAmber,
                        radius = radius * 0.55f,
                        center = Offset(pos.x, pos.y - radius * 0.9f)
                    )
                    // Danger timer ring
                    val dangerRatio = (t.timerToShoot / t.maxTimer).coerceIn(0f, 1f)
                    drawArc(
                        color = if (t.timerToShoot < 1.3f) CrimsonAlert else GoldMedal,
                        startAngle = -90f,
                        sweepAngle = 360f * dangerRatio,
                        useCenter = false,
                        topLeft = Offset(pos.x - radius * 1.6f, pos.y - radius * 1.9f),
                        size = Size(radius * 3.2f, radius * 3.2f),
                        style = Stroke(3f)
                    )
                }

                // Scope Crosshair
                val swayX = if (zoomLevel > 1) sin(frameTick * 0.1f) * 6f else 0f
                val swayY = if (zoomLevel > 1) sin(frameTick * 0.13f) * 6f else 0f
                val scopeCenter = Offset(center.x + swayX, center.y + swayY)
                val scopeRadius = if (zoomLevel > 1) size.minDimension * 0.36f else 48f

                if (zoomLevel > 1) {
                    drawCircle(
                        color = CyberCyan,
                        radius = scopeRadius,
                        center = scopeCenter,
                        style = Stroke(4f)
                    )
                }
                drawLine(CyberCyan, Offset(scopeCenter.x - scopeRadius, scopeCenter.y), Offset(scopeCenter.x + scopeRadius, scopeCenter.y), 2f)
                drawLine(CyberCyan, Offset(scopeCenter.x, scopeCenter.y - scopeRadius), Offset(scopeCenter.x, scopeCenter.y + scopeRadius), 2f)
                drawCircle(CrimsonAlert, radius = 5f, center = scopeCenter)
                if (unused < 0L) Unit
            }

            // Top stats overlay
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(color = ObsidianBg.copy(alpha = 0.78f), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text("HP: $hp", color = if (hp > 35) NeonLime else CrimsonAlert, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            text = if (isBengali) "স্কোর: $score • কিলস: $kills" else "SCORE: $score • KILLS: $kills",
                            color = TextPrimary,
                            fontSize = 12.sp
                        )
                    }
                }

                if (feedbackBanner.isNotEmpty()) {
                    Surface(color = TacticalAmber.copy(alpha = 0.9f), shape = RoundedCornerShape(12.dp)) {
                        Text(
                            text = feedbackBanner,
                            color = ObsidianBg,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Bottom Controls: Zoom, Reload, Fire
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            zoomLevel = when (zoomLevel) {
                                1 -> 2
                                2 -> 4
                                else -> 1
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceCard),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("sniper_zoom_button")
                    ) {
                        Icon(Icons.Default.ZoomIn, contentDescription = "Zoom", tint = CyberCyan)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("${zoomLevel}x", color = CyberCyan, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            ammo = 8
                            feedbackBanner = if (isBengali) "রিলোড সম্পন্ন" else "RELOADED"
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceCard),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("sniper_reload_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reload", tint = GoldMedal)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("$ammo/8", color = GoldMedal, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = { fireShot() },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert),
                    modifier = Modifier
                        .size(84.dp)
                        .testTag("sniper_fire_button")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CenterFocusStrong, contentDescription = "Fire", tint = TextPrimary)
                        Text(
                            text = if (isBengali) "শট" else "FIRE",
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
