package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChickenDifficulty
import com.example.data.GameEngine
import com.example.data.GameType
import com.example.ui.components.BetChipSelector
import com.example.ui.components.GameTopBar
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.PlayMoneyBanner
import com.example.ui.components.formatChips
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.InkOnGold
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.SlateCardSurface
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.floor

private enum class ChickenPhase { IDLE, RUNNING, CASHED_OUT, HIT }

@Composable
fun ChickenRoadScreen(
    chipsBalance: Long,
    hapticsEnabled: Boolean,
    onPlaceBet: suspend (GameType, Long) -> Boolean,
    onSettleRound: (GameType, Long, Long, Double, String, Double?) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    var phase by remember { mutableStateOf(ChickenPhase.IDLE) }
    var difficulty by remember { mutableStateOf(ChickenDifficulty.EASY) }
    var selectedBet by remember { mutableLongStateOf(100L) }
    var activeBet by remember { mutableLongStateOf(0L) }
    var currentLane by remember { mutableIntStateOf(0) } // 0 = safe curb, 1..8 = traffic lanes
    var hazards by remember { mutableStateOf<List<Boolean>>(emptyList()) }
    var statusMessage by remember { mutableStateOf("Pick your difficulty and start hopping!") }
    var lastPayout by remember { mutableLongStateOf(0L) }

    val laneProgress by animateFloatAsState(
        targetValue = currentLane.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "chickenLane"
    )

    val trafficAnim = rememberInfiniteTransition(label = "traffic")
    val trafficTick by trafficAnim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "trafficTick"
    )

    val totalLanes = difficulty.multipliers.size
    val currentMultiplier = if (currentLane in 1..totalLanes) {
        difficulty.multipliers[currentLane - 1]
    } else 1.0
    val nextMultiplier = if (currentLane < totalLanes) {
        difficulty.multipliers[currentLane]
    } else currentMultiplier

    fun cashOut() {
        if (phase != ChickenPhase.RUNNING || currentLane == 0) return
        val payout = floor(activeBet * currentMultiplier).toLong()
        lastPayout = payout
        phase = ChickenPhase.CASHED_OUT
        statusMessage = "Crossed $currentLane lane(s)! Won +${formatChips(payout)} chips."
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        onSettleRound(
            GameType.CHICKEN_ROAD,
            activeBet,
            payout,
            currentMultiplier,
            "Chicken Road ${String.format(Locale.US, "%.2fx", currentMultiplier)}",
            null
        )
    }

    fun hopNextLane() {
        if (phase != ChickenPhase.RUNNING) return
        val nextIdx = currentLane // 0-based index into hazards
        if (nextIdx >= totalLanes) {
            cashOut()
            return
        }
        val hitHazard = hazards.getOrNull(nextIdx) == true
        currentLane = nextIdx + 1
        if (hitHazard) {
            lastPayout = 0L
            phase = ChickenPhase.HIT
            statusMessage = "Traffic got the chicken at lane $currentLane!"
            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onSettleRound(
                GameType.CHICKEN_ROAD,
                activeBet,
                0L,
                1.0,
                "Chicken Road Wipeout",
                null
            )
        } else {
            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            if (currentLane == totalLanes) {
                val maxMult = difficulty.multipliers.last()
                val payout = floor(activeBet * maxMult).toLong()
                lastPayout = payout
                phase = ChickenPhase.CASHED_OUT
                statusMessage = "FULL CROSSING! Jackpot ${String.format(Locale.US, "%.2fx", maxMult)} (+${formatChips(payout)} chips)"
                onSettleRound(
                    GameType.CHICKEN_ROAD,
                    activeBet,
                    payout,
                    maxMult,
                    "Chicken Road Full Clear",
                    null
                )
            } else {
                statusMessage = "Safe! Lane $currentLane cleared (${String.format(Locale.US, "%.2fx", difficulty.multipliers[currentLane - 1])})"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        GameTopBar(
            title = "Chicken Road",
            chipsBalance = chipsBalance,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Difficulty Toggle Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChickenDifficulty.entries.forEach { diff ->
                    val selected = diff == difficulty
                    Surface(
                        onClick = {
                            if (phase != ChickenPhase.RUNNING) {
                                difficulty = diff
                                currentLane = 0
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("chicken_diff_${diff.name.lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) RoyalGold.copy(alpha = 0.2f) else SlateCardSurface,
                        border = BorderStroke(1.dp, if (selected) RoyalGold else HairlineOutline)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = diff.label,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (selected) ChampagneGold else IvoryText
                            )
                        }
                    }
                }
            }

            // Road Canvas Arena
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    1.4.dp,
                    when (phase) {
                        ChickenPhase.HIT -> CrimsonAccent
                        ChickenPhase.CASHED_OUT -> EmeraldGlow
                        else -> GoldHairline
                    }
                ),
                color = Color(0xFF0C141E)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Lane Multiplier Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF101B29))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LANE $currentLane / $totalLanes",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MutedSilver
                        )
                        Text(
                            text = String.format(Locale.US, "%.2fx", currentMultiplier),
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = when (phase) {
                                ChickenPhase.HIT -> CrimsonAccent
                                ChickenPhase.CASHED_OUT -> EmeraldGlow
                                else -> ChampagneGold
                            }
                        )
                    }

                    // Animated Highway Lanes Canvas
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
                        ) {
                            val w = size.width
                            val h = size.height
                            val columns = totalLanes + 1 // col 0 = curb, col 1..8 = road lanes
                            val laneW = w / columns

                            // Safe green curb on left
                            drawRect(
                                color = Color(0xFF113827),
                                topLeft = Offset(0f, 0f),
                                size = Size(laneW, h)
                            )

                            // Road asphalt lanes
                            for (i in 1..totalLanes) {
                                val x = laneW * i
                                val cleared = i <= currentLane && !(phase == ChickenPhase.HIT && i == currentLane)
                                val hitLane = phase == ChickenPhase.HIT && i == currentLane
                                val laneColor = when {
                                    hitLane -> Color(0xFF42141B)
                                    cleared -> Color(0xFF103025)
                                    i % 2 == 0 -> Color(0xFF141C28)
                                    else -> Color(0xFF192231)
                                }
                                drawRect(
                                    color = laneColor,
                                    topLeft = Offset(x, 0f),
                                    size = Size(laneW, h)
                                )

                                // Dashed divider
                                drawLine(
                                    color = if (cleared) EmeraldGlow.copy(alpha = 0.55f) else Color(0xFF34435A),
                                    start = Offset(x, 0f),
                                    end = Offset(x, h),
                                    strokeWidth = 1.5.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f))
                                )

                                // Safe lane neon checkmark dot
                                if (cleared) {
                                    drawCircle(
                                        color = EmeraldGlow.copy(alpha = 0.45f),
                                        radius = 6.dp.toPx(),
                                        center = Offset(x + laneW / 2f, h - 18.dp.toPx())
                                    )
                                }

                                // Moving ambient cars on unreached lanes (or crashing car on hit lane)
                                if (hitLane) {
                                    // Stopping crimson car right at chicken
                                    val carW = laneW * 0.68f
                                    val carH = 44.dp.toPx()
                                    drawRoundRect(
                                        color = CrimsonAccent,
                                        topLeft = Offset(x + (laneW - carW) / 2f, h * 0.5f - carH / 2f - 4.dp.toPx()),
                                        size = Size(carW, carH),
                                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                                    )
                                    // Headlights glow
                                    drawCircle(
                                        color = ChampagneGold,
                                        radius = 3.5.dp.toPx(),
                                        center = Offset(x + laneW * 0.32f, h * 0.5f + carH / 2f - 8.dp.toPx())
                                    )
                                    drawCircle(
                                        color = ChampagneGold,
                                        radius = 3.5.dp.toPx(),
                                        center = Offset(x + laneW * 0.68f, h * 0.5f + carH / 2f - 8.dp.toPx())
                                    )
                                } else if (!cleared) {
                                    val speedFactor = if (i % 2 == 0) 1f else -1f
                                    val phaseOffset = (i * 0.27f) % 1f
                                    val travel = ((trafficTick + phaseOffset) % 1f)
                                    val carY = if (speedFactor > 0) -60f + travel * (h + 120f) else h + 60f - travel * (h + 120f)
                                    val carW = laneW * 0.60f
                                    val carH = 38.dp.toPx()
                                    drawRoundRect(
                                        color = if (i % 3 == 0) Color(0xFF4B90FF).copy(alpha = 0.72f) else Color(0xFFE6B64B).copy(alpha = 0.65f),
                                        topLeft = Offset(x + (laneW - carW) / 2f, carY),
                                        size = Size(carW, carH),
                                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                                    )
                                }
                            }

                            // Draw the Hero Royal Chicken hopping across lanes
                            val chickenX = laneW * (laneProgress + 0.5f)
                            val hopArc = kotlin.math.abs(kotlin.math.sin(laneProgress * Math.PI)).toFloat() * 18.dp.toPx()
                            val chickenY = h * 0.52f - hopArc

                            // Ground shadow
                            drawOval(
                                color = Color.Black.copy(alpha = 0.35f),
                                topLeft = Offset(chickenX - 13.dp.toPx(), h * 0.52f + 12.dp.toPx()),
                                size = Size(26.dp.toPx(), 9.dp.toPx())
                            )

                            val bodyRadius = 13.dp.toPx()
                            // Body glow when winning
                            if (phase == ChickenPhase.CASHED_OUT) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        listOf(EmeraldGlow.copy(alpha = 0.55f), Color.Transparent),
                                        center = Offset(chickenX, chickenY),
                                        radius = 30.dp.toPx()
                                    ),
                                    radius = 30.dp.toPx(),
                                    center = Offset(chickenX, chickenY)
                                )
                            }

                            // Feathered white body
                            drawCircle(
                                color = if (phase == ChickenPhase.HIT) Color(0xFFFFB4B4) else Color(0xFFFAF6EB),
                                radius = bodyRadius,
                                center = Offset(chickenX, chickenY)
                            )
                            // Gold wing accent
                            drawOval(
                                color = RoyalGold,
                                topLeft = Offset(chickenX - 10.dp.toPx(), chickenY - 2.dp.toPx()),
                                size = Size(12.dp.toPx(), 9.dp.toPx())
                            )
                            // Beak
                            val beak = Path().apply {
                                moveTo(chickenX + bodyRadius - 2.dp.toPx(), chickenY - 3.dp.toPx())
                                lineTo(chickenX + bodyRadius + 7.dp.toPx(), chickenY + 1.dp.toPx())
                                lineTo(chickenX + bodyRadius - 2.dp.toPx(), chickenY + 4.dp.toPx())
                                close()
                            }
                            drawPath(path = beak, color = Color(0xFFFF9800))
                            // Eye
                            drawCircle(
                                color = Color(0xFF141821),
                                radius = 2.dp.toPx(),
                                center = Offset(chickenX + 5.dp.toPx(), chickenY - 4.dp.toPx())
                            )
                            // Tiny royal crown
                            val crown = Path().apply {
                                moveTo(chickenX - 6.dp.toPx(), chickenY - bodyRadius + 2.dp.toPx())
                                lineTo(chickenX - 4.dp.toPx(), chickenY - bodyRadius - 7.dp.toPx())
                                lineTo(chickenX, chickenY - bodyRadius - 2.dp.toPx())
                                lineTo(chickenX + 4.dp.toPx(), chickenY - bodyRadius - 7.dp.toPx())
                                lineTo(chickenX + 6.dp.toPx(), chickenY - bodyRadius + 2.dp.toPx())
                                close()
                            }
                            drawPath(path = crown, color = ChampagneGold)
                        }
                    }
                }
            }

            // Lane Multiplier Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                difficulty.multipliers.forEachIndexed { idx, mult ->
                    val laneNo = idx + 1
                    val passed = laneNo <= currentLane && !(phase == ChickenPhase.HIT && laneNo == currentLane)
                    val isHit = phase == ChickenPhase.HIT && laneNo == currentLane
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        color = when {
                            isHit -> CrimsonAccent.copy(alpha = 0.25f)
                            passed -> EmeraldGlow.copy(alpha = 0.22f)
                            else -> SlateCardSurface
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                isHit -> CrimsonAccent
                                passed -> EmeraldGlow
                                else -> HairlineOutline
                            }
                        )
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.1fx", mult),
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = when {
                                    isHit -> CrimsonAccent
                                    passed -> EmeraldGlow
                                    else -> MutedSilver
                                }
                            )
                        }
                    }
                }
            }

            Text(
                text = statusMessage,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = when (phase) {
                        ChickenPhase.HIT -> CrimsonAccent
                        ChickenPhase.CASHED_OUT -> EmeraldGlow
                        else -> IvoryText
                    }
                )
            )

            BetChipSelector(
                selectedBet = selectedBet,
                enabled = phase != ChickenPhase.RUNNING,
                onSelect = { selectedBet = it }
            )

            // Controls
            if (phase == ChickenPhase.RUNNING) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (currentLane > 0) {
                        val cashAmount = floor(activeBet * currentMultiplier).toLong()
                        Button(
                            onClick = { cashOut() },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .testTag("chicken_cashout_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldGlow,
                                contentColor = InkOnGold
                            )
                        ) {
                            Text(
                                text = "CASH ${formatChips(cashAmount)}",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                    }
                    GoldPrimaryButton(
                        text = "HOP (${String.format(Locale.US, "%.2fx", nextMultiplier)})",
                        onClick = { hopNextLane() },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        testTag = "chicken_hop_button"
                    )
                }
            } else {
                GoldPrimaryButton(
                    text = "START RUN  (${formatChips(selectedBet)} CHIPS)",
                    onClick = {
                        scope.launch {
                            val ok = onPlaceBet(GameType.CHICKEN_ROAD, selectedBet)
                            if (ok) {
                                activeBet = selectedBet
                                currentLane = 0
                                lastPayout = 0L
                                hazards = GameEngine.generateChickenLaneHazards(difficulty)
                                phase = ChickenPhase.RUNNING
                                statusMessage = "Tap HOP to cross Lane 1!"
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    testTag = "chicken_start_button"
                )
            }

            PlayMoneyBanner()
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
