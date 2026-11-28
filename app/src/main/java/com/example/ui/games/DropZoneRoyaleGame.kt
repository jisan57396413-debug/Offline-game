package com.example.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MyLocation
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class BrBot(
    val id: Int,
    var x: Float,
    var y: Float,
    var hp: Float = 100f,
    var angle: Float = 0f,
    var shootCooldown: Float = 0f,
    var wanderAngle: Float = 0f,
    var wanderTimer: Float = 0f
)

private data class BrBullet(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val fromPlayer: Boolean,
    val ownerId: Int,
    var life: Float = 1.2f
)

private data class BrLoot(
    val id: Int,
    val x: Float,
    val y: Float,
    val isMedkit: Boolean
)

private data class BrCover(
    val x: Float,
    val y: Float,
    val radius: Float
)

@Composable
fun DropZoneRoyaleGame(
    isBengali: Boolean,
    hapticsEnabled: Boolean,
    onMatchFinished: (score: Int, eliminations: Int, won: Boolean, durationSec: Int) -> Unit,
    onExitToHub: () -> Unit
) {
    val gameInfo = remember { GameCatalog.byId(GameId.DROP_ZONE_ROYALE) }
    val haptic = LocalHapticFeedback.current
    val worldSize = 1600f

    var resetToken by remember { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    var resultSummary by remember { mutableStateOf<GameResultSummary?>(null) }

    var playerX by remember { mutableFloatStateOf(worldSize / 2f) }
    var playerY by remember { mutableFloatStateOf(worldSize / 2f) }
    var playerHp by remember { mutableFloatStateOf(100f) }
    var playerAngle by remember { mutableFloatStateOf(0f) }
    var medkits by remember { mutableIntStateOf(2) }
    var ammo by remember { mutableIntStateOf(30) }
    var kills by remember { mutableIntStateOf(0) }
    var dashCooldown by remember { mutableFloatStateOf(0f) }
    var fireCooldown by remember { mutableFloatStateOf(0f) }
    var zoneRadius by remember { mutableFloatStateOf(780f) }
    val zoneCenterX = worldSize / 2f
    val zoneCenterY = worldSize / 2f
    var elapsedSec by remember { mutableIntStateOf(0) }
    var frameTick by remember { mutableLongStateOf(0L) }
    var outsideZoneWarning by remember { mutableStateOf(false) }

    var joyX by remember { mutableFloatStateOf(0f) }
    var joyY by remember { mutableFloatStateOf(0f) }

    val bots = remember { mutableStateListOf<BrBot>() }
    val bullets = remember { mutableStateListOf<BrBullet>() }
    val loots = remember { mutableStateListOf<BrLoot>() }
    val covers = remember { mutableStateListOf<BrCover>() }

    // Initialize match
    LaunchedEffect(resetToken) {
        isPaused = false
        resultSummary = null
        playerX = worldSize / 2f + Random.nextFloat() * 120f - 60f
        playerY = worldSize / 2f + Random.nextFloat() * 120f - 60f
        playerHp = 100f
        playerAngle = 0f
        medkits = 2
        ammo = 32
        kills = 0
        dashCooldown = 0f
        fireCooldown = 0f
        zoneRadius = 780f
        elapsedSec = 0
        outsideZoneWarning = false

        bots.clear()
        bullets.clear()
        loots.clear()
        covers.clear()

        repeat(16) {
            covers.add(
                BrCover(
                    x = 180f + Random.nextFloat() * (worldSize - 360f),
                    y = 180f + Random.nextFloat() * (worldSize - 360f),
                    radius = 28f + Random.nextFloat() * 18f
                )
            )
        }
        repeat(15) { idx ->
            val angle = (idx / 15f) * 2f * PI.toFloat()
            val dist = 340f + Random.nextFloat() * 380f
            bots.add(
                BrBot(
                    id = idx + 1,
                    x = (zoneCenterX + cos(angle) * dist).coerceIn(100f, worldSize - 100f),
                    y = (zoneCenterY + sin(angle) * dist).coerceIn(100f, worldSize - 100f),
                    hp = 90f,
                    wanderAngle = Random.nextFloat() * 6.28f
                )
            )
        }
        repeat(14) { idx ->
            loots.add(
                BrLoot(
                    id = idx,
                    x = 180f + Random.nextFloat() * (worldSize - 360f),
                    y = 180f + Random.nextFloat() * (worldSize - 360f),
                    isMedkit = idx % 2 == 0
                )
            )
        }
    }

    fun finishMatch(won: Boolean) {
        if (resultSummary != null) return
        val score = (kills * 180) + (elapsedSec * 4) + (if (won) 1000 else 0) + playerHp.toInt()
        onMatchFinished(score, kills, won, elapsedSec)
        resultSummary = GameResultSummary(
            score = score,
            eliminations = kills,
            won = won,
            headlineBn = if (won) "BOOYAH! আপনি বিজয়ী!" else "ম্যাচ শেষ!",
            headlineEn = if (won) "BOOYAH! #1 SURVIVOR!" else "ELIMINATED",
            detailBn = if (won) "শেষ পর্যন্ত টিকে থেকে সব বটকে পরাজিত করেছেন।" else "${bots.size + 1} জন জীবিত ছিল। আবার চেষ্টা করো!",
            detailEn = if (won) "You survived the storm and eliminated the competition." else "Placed #${bots.size + 1} of 16. Drop back in!",
        )
    }

    fun firePlayerWeapon() {
        if (isPaused || resultSummary != null || fireCooldown > 0f || ammo <= 0) return
        fireCooldown = 0.22f
        ammo--

        // Auto-aim to closest bot within 380 units if available, otherwise shoot along facing angle
        var targetAngle = playerAngle
        var bestDist = 380f
        for (bot in bots) {
            val d = hypot(bot.x - playerX, bot.y - playerY)
            if (d < bestDist) {
                bestDist = d
                targetAngle = atan2(bot.y - playerY, bot.x - playerX)
            }
        }
        playerAngle = targetAngle
        val speed = 780f
        bullets.add(
            BrBullet(
                x = playerX + cos(targetAngle) * 20f,
                y = playerY + sin(targetAngle) * 20f,
                vx = cos(targetAngle) * speed,
                vy = sin(targetAngle) * speed,
                fromPlayer = true,
                ownerId = 0
            )
        )
        if (hapticsEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    // 60fps simulation loop
    LaunchedEffect(resetToken, isPaused, resultSummary) {
        var secAccumulator = 0f
        val dt = 0.033f
        while (resultSummary == null) {
            delay(33L)
            if (isPaused) continue

            secAccumulator += dt
            if (secAccumulator >= 1f) {
                secAccumulator -= 1f
                elapsedSec++
                if (ammo < 4) ammo += 4 // Passive emergency ammo trickle
            }

            if (dashCooldown > 0f) dashCooldown = (dashCooldown - dt).coerceAtLeast(0f)
            if (fireCooldown > 0f) fireCooldown = (fireCooldown - dt).coerceAtLeast(0f)

            // Shrink storm zone gradually
            zoneRadius = (zoneRadius - 8.5f * dt).coerceAtLeast(150f)

            // Move player
            val moveSpeed = 210f
            if (joyX != 0f || joyY != 0f) {
                val nextX = (playerX + joyX * moveSpeed * dt).coerceIn(30f, worldSize - 30f)
                val nextY = (playerY + joyY * moveSpeed * dt).coerceIn(30f, worldSize - 30f)
                var blocked = false
                for (c in covers) {
                    if (hypot(nextX - c.x, nextY - c.y) < c.radius + 16f) {
                        blocked = true
                        break
                    }
                }
                if (!blocked) {
                    playerX = nextX
                    playerY = nextY
                }
                playerAngle = atan2(joyY, joyX)
            }

            // Storm damage to player
            val distToCenter = hypot(playerX - zoneCenterX, playerY - zoneCenterY)
            outsideZoneWarning = distToCenter > zoneRadius
            if (outsideZoneWarning) {
                playerHp -= 7.5f * dt
            }

            // Pick up loot
            val lootIter = loots.iterator()
            while (lootIter.hasNext()) {
                val item = lootIter.next()
                if (hypot(item.x - playerX, item.y - playerY) < 34f) {
                    if (item.isMedkit) {
                        medkits = (medkits + 1).coerceAtMost(5)
                    } else {
                        ammo = (ammo + 18).coerceAtMost(60)
                    }
                    loots.remove(item)
                    break
                }
            }

            // Update AI Bots
            val deadBotIds = mutableSetOf<Int>()
            for (i in bots.indices) {
                val bot = bots[i]
                bot.shootCooldown = (bot.shootCooldown - dt).coerceAtLeast(0f)
                bot.wanderTimer -= dt

                val distZone = hypot(bot.x - zoneCenterX, bot.y - zoneCenterY)
                if (distZone > zoneRadius) {
                    bot.hp -= 8f * dt
                    bot.wanderAngle = atan2(zoneCenterY - bot.y, zoneCenterX - bot.x)
                } else if (bot.wanderTimer <= 0f) {
                    bot.wanderTimer = 1.2f + Random.nextFloat() * 1.5f
                    bot.wanderAngle = Random.nextFloat() * 6.28f
                }

                // Find nearest target (player or another bot)
                var targetX = playerX
                var targetY = playerY
                var nearestDist = hypot(playerX - bot.x, playerY - bot.y)
                for (other in bots) {
                    if (other.id == bot.id) continue
                    val d = hypot(other.x - bot.x, other.y - bot.y)
                    if (d < nearestDist) {
                        nearestDist = d
                        targetX = other.x
                        targetY = other.y
                    }
                }

                if (nearestDist < 320f) {
                    val aim = atan2(targetY - bot.y, targetX - bot.x)
                    bot.angle = aim
                    if (bot.shootCooldown <= 0f) {
                        bot.shootCooldown = 0.85f + Random.nextFloat() * 0.55f
                        val spread = (Random.nextFloat() - 0.5f) * 0.18f
                        val shotAngle = aim + spread
                        bullets.add(
                            BrBullet(
                                x = bot.x + cos(shotAngle) * 20f,
                                y = bot.y + sin(shotAngle) * 20f,
                                vx = cos(shotAngle) * 620f,
                                vy = sin(shotAngle) * 620f,
                                fromPlayer = false,
                                ownerId = bot.id
                            )
                        )
                    }
                    // Strafe slightly
                    if (nearestDist > 160f) {
                        bot.x = (bot.x + cos(aim) * 105f * dt).coerceIn(40f, worldSize - 40f)
                        bot.y = (bot.y + sin(aim) * 105f * dt).coerceIn(40f, worldSize - 40f)
                    }
                } else {
                    bot.angle = bot.wanderAngle
                    bot.x = (bot.x + cos(bot.wanderAngle) * 115f * dt).coerceIn(40f, worldSize - 40f)
                    bot.y = (bot.y + sin(bot.wanderAngle) * 115f * dt).coerceIn(40f, worldSize - 40f)
                }

                if (bot.hp <= 0f) {
                    deadBotIds.add(bot.id)
                }
            }

            // Update Bullets
            val bulletsToRemove = mutableListOf<BrBullet>()
            for (b in bullets) {
                b.x += b.vx * dt
                b.y += b.vy * dt
                b.life -= dt
                if (b.life <= 0f || b.x < 0f || b.x > worldSize || b.y < 0f || b.y > worldSize) {
                    bulletsToRemove.add(b)
                    continue
                }
                var hitCover = false
                for (c in covers) {
                    if (hypot(b.x - c.x, b.y - c.y) < c.radius) {
                        hitCover = true
                        break
                    }
                }
                if (hitCover) {
                    bulletsToRemove.add(b)
                    continue
                }

                if (!b.fromPlayer && hypot(b.x - playerX, b.y - playerY) < 20f) {
                    playerHp -= 11f
                    bulletsToRemove.add(b)
                    continue
                }

                for (bot in bots) {
                    if (bot.id == b.ownerId) continue
                    if (hypot(b.x - bot.x, b.y - bot.y) < 20f) {
                        val dmg = if (b.fromPlayer) 36f else 22f
                        bot.hp -= dmg
                        if (bot.hp <= 0f && b.fromPlayer && !deadBotIds.contains(bot.id)) {
                            kills++
                            ammo = (ammo + 12).coerceAtMost(60)
                            loots.add(BrLoot(Random.nextInt(), bot.x, bot.y, isMedkit = true))
                            deadBotIds.add(bot.id)
                        } else if (bot.hp <= 0f) {
                            deadBotIds.add(bot.id)
                        }
                        bulletsToRemove.add(b)
                        break
                    }
                }
            }
            bullets.removeAll(bulletsToRemove)

            if (deadBotIds.isNotEmpty()) {
                bots.removeAll { deadBotIds.contains(it.id) }
            }

            if (playerHp <= 0f) {
                playerHp = 0f
                finishMatch(won = false)
            } else if (bots.isEmpty()) {
                finishMatch(won = true)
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
            Surface(
                color = TacticalAmber.copy(alpha = 0.2f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (isBengali) "জীবিত ${bots.size + 1}/১৬" else "ALIVE ${bots.size + 1}/16",
                    color = TacticalAmber,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    ) {
        // Arena Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0E1722))
        ) {
            val unusedTick = frameTick // force redraw each frame
            val camX = playerX - size.width / 2f
            val camY = playerY - size.height / 2f

            // Tactical grid
            val gridStep = 100f
            val startX = (-(camX % gridStep)).let { if (it > 0) it - gridStep else it }
            val startY = (-(camY % gridStep)).let { if (it > 0) it - gridStep else it }
            var gx = startX
            while (gx < size.width) {
                drawLine(Color(0xFF182538), Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                gx += gridStep
            }
            var gy = startY
            while (gy < size.height) {
                drawLine(Color(0xFF182538), Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                gy += gridStep
            }

            // World boundaries
            drawRect(
                color = CrimsonAlert.copy(alpha = 0.45f),
                topLeft = Offset(-camX, -camY),
                size = Size(worldSize, worldSize),
                style = Stroke(width = 6f)
            )

            // Safe Zone Circle
            drawCircle(
                color = CyberCyan.copy(alpha = 0.75f),
                radius = zoneRadius,
                center = Offset(zoneCenterX - camX, zoneCenterY - camY),
                style = Stroke(width = 5f)
            )

            // Covers / Crates
            for (c in covers) {
                val sx = c.x - camX
                val sy = c.y - camY
                drawCircle(Color(0xFF28374E), radius = c.radius, center = Offset(sx, sy))
                drawCircle(Color(0xFF42587B), radius = c.radius, center = Offset(sx, sy), style = Stroke(3f))
            }

            // Loots
            for (item in loots) {
                val sx = item.x - camX
                val sy = item.y - camY
                val col = if (item.isMedkit) NeonLime else GoldMedal
                drawCircle(col.copy(alpha = 0.25f), radius = 16f, center = Offset(sx, sy))
                drawCircle(col, radius = 8f, center = Offset(sx, sy))
            }

            // Bots
            for (bot in bots) {
                val sx = bot.x - camX
                val sy = bot.y - camY
                drawCircle(CrimsonAlert, radius = 16f, center = Offset(sx, sy))
                drawLine(
                    color = TacticalAmber,
                    start = Offset(sx, sy),
                    end = Offset(sx + cos(bot.angle) * 24f, sy + sin(bot.angle) * 24f),
                    strokeWidth = 4f
                )
                // Bot HP bar
                drawRect(
                    color = Color.Black.copy(alpha = 0.6f),
                    topLeft = Offset(sx - 18f, sy - 26f),
                    size = Size(36f, 5f)
                )
                drawRect(
                    color = CrimsonAlert,
                    topLeft = Offset(sx - 18f, sy - 26f),
                    size = Size(36f * (bot.hp / 90f).coerceIn(0f, 1f), 5f)
                )
            }

            // Bullets
            for (b in bullets) {
                val sx = b.x - camX
                val sy = b.y - camY
                drawCircle(
                    color = if (b.fromPlayer) GoldMedal else Color(0xFFFF7043),
                    radius = if (b.fromPlayer) 5f else 4f,
                    center = Offset(sx, sy)
                )
            }

            // Player in center
            val px = playerX - camX
            val py = playerY - camY
            drawCircle(NeonLime.copy(alpha = 0.22f), radius = 26f, center = Offset(px, py))
            drawCircle(NeonLime, radius = 16f, center = Offset(px, py))
            drawLine(
                color = TextPrimary,
                start = Offset(px, py),
                end = Offset(px + cos(playerAngle) * 26f, py + sin(playerAngle) * 26f),
                strokeWidth = 5f
            )

            // Mini-map Radar (top right)
            val mapSize = 110.dp.toPx()
            val mapLeft = size.width - mapSize - 12.dp.toPx()
            val mapTop = 12.dp.toPx()
            drawRect(
                color = ObsidianBg.copy(alpha = 0.78f),
                topLeft = Offset(mapLeft, mapTop),
                size = Size(mapSize, mapSize)
            )
            drawRect(
                color = CyberCyan.copy(alpha = 0.5f),
                topLeft = Offset(mapLeft, mapTop),
                size = Size(mapSize, mapSize),
                style = Stroke(2f)
            )
            val scale = mapSize / worldSize
            drawCircle(
                color = CyberCyan.copy(alpha = 0.7f),
                radius = zoneRadius * scale,
                center = Offset(mapLeft + zoneCenterX * scale, mapTop + zoneCenterY * scale),
                style = Stroke(2f)
            )
            for (bot in bots) {
                drawCircle(
                    color = CrimsonAlert,
                    radius = 2.5f,
                    center = Offset(mapLeft + bot.x * scale, mapTop + bot.y * scale)
                )
            }
            drawCircle(
                color = NeonLime,
                radius = 4f,
                center = Offset(mapLeft + playerX * scale, mapTop + playerY * scale)
            )
            if (unusedTick < 0L) Unit
        }

        // Top-Left Tactical Stats (HP, Kills, Ammo)
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(ObsidianBg.copy(alpha = 0.76f))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "HP ${playerHp.toInt()}",
                    color = if (playerHp > 35f) NeonLime else CrimsonAlert,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (isBengali) "কিলস: $kills" else "KILLS: $kills",
                    color = TacticalAmber,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (isBengali) "অ্যামো: $ammo" else "AMMO: $ammo",
                    color = GoldMedal,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (playerHp / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .width(170.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (playerHp > 35f) NeonLime else CrimsonAlert,
                trackColor = Color.White.copy(alpha = 0.15f)
            )
            if (outsideZoneWarning) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isBengali) "সতর্কতা: সেফ জোনের বাইরে!" else "WARNING: OUTSIDE SAFE ZONE!",
                    color = CrimsonAlert,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }

        // Bottom Controls: Left Virtual Joystick + Right Action Cluster
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            // Virtual Joystick Pad
            Box(
                modifier = Modifier
                    .size(132.dp)
                    .clip(CircleShape)
                    .background(SurfaceCard.copy(alpha = 0.65f))
                    .border(2.dp, CyberCyan.copy(alpha = 0.45f), CircleShape)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = {
                                joyX = 0f
                                joyY = 0f
                            },
                            onDragCancel = {
                                joyX = 0f
                                joyY = 0f
                            }
                        ) { change, dragAmount ->
                            change.consume()
                            val nx = (joyX + dragAmount.x / 55f)
                            val ny = (joyY + dragAmount.y / 55f)
                            val mag = hypot(nx, ny)
                            if (mag > 1f) {
                                joyX = nx / mag
                                joyY = ny / mag
                            } else {
                                joyX = nx
                                joyY = ny
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(CyberCyan.copy(alpha = 0.75f))
                )
                Text(
                    text = if (isBengali) "ড্র্যাগ" else "MOVE",
                    color = ObsidianBg,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Right Action Buttons: Medkit, Dash, FIRE
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Medkit button
                Button(
                    onClick = {
                        if (medkits > 0 && playerHp < 100f && !isPaused) {
                            medkits--
                            playerHp = (playerHp + 42f).coerceAtMost(100f)
                        }
                    },
                    enabled = medkits > 0 && playerHp < 100f,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonLime.copy(alpha = 0.9f),
                        disabledContainerColor = SurfaceCard.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .size(62.dp)
                        .testTag("royale_medkit_button")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.LocalHospital, contentDescription = "Medkit", tint = ObsidianBg, modifier = Modifier.size(20.dp))
                        Text("x$medkits", color = ObsidianBg, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Dash button
                Button(
                    onClick = {
                        if (dashCooldown <= 0f && !isPaused) {
                            dashCooldown = 2.5f
                            val dirX = if (joyX == 0f && joyY == 0f) cos(playerAngle) else joyX
                            val dirY = if (joyX == 0f && joyY == 0f) sin(playerAngle) else joyY
                            playerX = (playerX + dirX * 110f).coerceIn(40f, worldSize - 40f)
                            playerY = (playerY + dirY * 110f).coerceIn(40f, worldSize - 40f)
                        }
                    },
                    enabled = dashCooldown <= 0f,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberCyan,
                        disabledContainerColor = SurfaceCard.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .size(62.dp)
                        .testTag("royale_dash_button")
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = "Dash", tint = ObsidianBg)
                }

                // Primary FIRE button
                Button(
                    onClick = { firePlayerWeapon() },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber),
                    modifier = Modifier
                        .size(86.dp)
                        .testTag("royale_fire_button")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.MyLocation, contentDescription = "Fire", tint = TextPrimary, modifier = Modifier.size(26.dp))
                        Text(
                            text = if (isBengali) "ফায়ার" else "FIRE",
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
