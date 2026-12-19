package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.sin

private enum class CricketPhase { IDLE, FLYING, CASHED_OUT, CRASHED }

@Composable
fun AviatorCricketScreen(
    chipsBalance: Long,
    recentMultipliers: List<Double>,
    hapticsEnabled: Boolean,
    onPlaceBet: suspend (GameType, Long) -> Boolean,
    onSettleRound: (GameType, Long, Long, Double, String, Double?) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    var phase by remember { mutableStateOf(CricketPhase.IDLE) }
    var selectedBet by remember { mutableLongStateOf(100L) }
    var activeBet by remember { mutableLongStateOf(0L) }
    var autoCashout by remember { mutableStateOf<Double?>(null) }
    var crashPoint by remember { mutableDoubleStateOf(1.0) }
    var multiplier by remember { mutableDoubleStateOf(1.0) }
    var flightProgress by remember { mutableFloatStateOf(0f) }
    var ballSpin by remember { mutableFloatStateOf(0f) }
    var lastPayout by remember { mutableLongStateOf(0L) }
    var settledRound by remember { mutableStateOf(false) }

    fun cashOutAt(targetMult: Double) {
        if (phase != CricketPhase.FLYING || settledRound) return
        settledRound = true
        val payout = floor(activeBet * targetMult).toLong()
        lastPayout = payout
        multiplier = targetMult
        phase = CricketPhase.CASHED_OUT
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        onSettleRound(
            GameType.AVIATOR_CRICKET,
            activeBet,
            payout,
            targetMult,
            "Cricket Cashout ${String.format(Locale.US, "%.2fx", targetMult)}",
            crashPoint
        )
    }

    LaunchedEffect(phase) {
        if (phase == CricketPhase.FLYING) {
            val startNanos = withFrameNanos { it }
            while (phase == CricketPhase.FLYING) {
                val nowNanos = withFrameNanos { it }
                val elapsedSec = ((nowNanos - startNanos) / 1_000_000_000.0).coerceAtLeast(0.0)
                val currentMult = floor(exp(elapsedSec * 0.25) * 100.0) / 100.0
                ballSpin = (elapsedSec * 420.0).toFloat()
                flightProgress = (elapsedSec / 8.0).toFloat().coerceIn(0f, 1f)

                val autoTarget = autoCashout
                if (autoTarget != null && currentMult >= autoTarget && currentMult < crashPoint) {
                    cashOutAt(autoTarget)
                    break
                }

                if (currentMult >= crashPoint) {
                    if (!settledRound) {
                        settledRound = true
                        multiplier = crashPoint
                        lastPayout = 0L
                        phase = CricketPhase.CRASHED
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSettleRound(
                            GameType.AVIATOR_CRICKET,
                            activeBet,
                            0L,
                            crashPoint,
                            "Cricket Caught Out",
                            crashPoint
                        )
                    }
                    break
                } else {
                    multiplier = currentMult
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        GameTopBar(
            title = "Aviator Cricket",
            chipsBalance = chipsBalance,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Recent Fair Round History Pills
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                if (recentMultipliers.isEmpty()) {
                    item {
                        Text(
                            text = "Fair RNG round history appears here after each ball",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MutedSilver)
                        )
                    }
                } else {
                    items(recentMultipliers) { mult ->
                        val color = when {
                            mult >= 4.0 -> ChampagneGold
                            mult >= 2.0 -> EmeraldGlow
                            else -> CrimsonAccent
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = color.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.2fx", mult),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = color
                            )
                        }
                    }
                }
            }

            // Live Stadium Trajectory Canvas
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    width = 1.4.dp,
                    color = when (phase) {
                        CricketPhase.CRASHED -> CrimsonAccent
                        CricketPhase.CASHED_OUT -> EmeraldGlow
                        else -> GoldHairline
                    }
                ),
                color = Color(0xFF0A121D)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                    ) {
                        val w = size.width
                        val h = size.height

                        // Deep midnight stadium radial glow
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF142840),
                                    Color(0xFF090F18)
                                ),
                                center = Offset(w * 0.5f, h * 0.25f),
                                radius = w * 0.85f
                            )
                        )

                        // Subtle pitch boundary grid lines
                        val gridColor = Color(0xFF213247).copy(alpha = 0.55f)
                        for (i in 1..4) {
                            val y = h * i / 5f
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, y),
                                end = Offset(w, y),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                            )
                        }
                        for (i in 1..4) {
                            val x = w * i / 5f
                            drawLine(
                                color = gridColor,
                                start = Offset(x, 0f),
                                end = Offset(x, h),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                            )
                        }

                        // Turf floor strip
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF0E3A28).copy(alpha = 0.5f), Color(0xFF071A12))
                            ),
                            topLeft = Offset(0f, h - 22.dp.toPx()),
                            size = androidx.compose.ui.geometry.Size(w, 22.dp.toPx())
                        )

                        // Cricket Ball Flight Curve
                        val p = if (phase == CricketPhase.IDLE) 0.14f else flightProgress.coerceAtLeast(0.06f)
                        val startX = 28.dp.toPx()
                        val startY = h - 32.dp.toPx()
                        val endX = startX + (w - 76.dp.toPx()) * p
                        val sway = if (phase == CricketPhase.FLYING) sin(ballSpin * 0.04f) * 6f else 0f
                        val endY = (startY - (h - 90.dp.toPx()) * (p * 0.85f + (1f - (1f - p) * (1f - p)) * 0.25f) + sway)
                            .coerceIn(36.dp.toPx(), startY)

                        val ctrlX = startX + (endX - startX) * 0.55f
                        val ctrlY = startY + 12.dp.toPx()

                        val arcColor = when (phase) {
                            CricketPhase.CRASHED -> CrimsonAccent
                            CricketPhase.CASHED_OUT -> EmeraldGlow
                            else -> RoyalGold
                        }

                        val fillPath = Path().apply {
                            moveTo(startX, startY)
                            quadraticTo(ctrlX, ctrlY, endX, endY)
                            lineTo(endX, startY)
                            close()
                        }
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(arcColor.copy(alpha = 0.28f), Color.Transparent),
                                startY = endY,
                                endY = startY
                            )
                        )

                        val linePath = Path().apply {
                            moveTo(startX, startY)
                            quadraticTo(ctrlX, ctrlY, endX, endY)
                        }
                        drawPath(
                            path = linePath,
                            color = arcColor,
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Glowing aura around ball
                        val ballCenter = Offset(endX, endY)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(arcColor.copy(alpha = 0.55f), Color.Transparent),
                                center = ballCenter,
                                radius = 32.dp.toPx()
                            ),
                            radius = 32.dp.toPx(),
                            center = ballCenter
                        )

                        // Spinning crimson leather cricket ball with gold seam
                        rotate(degrees = ballSpin, pivot = ballCenter) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFFE63946), Color(0xFF7D111C)),
                                    center = Offset(ballCenter.x - 4.dp.toPx(), ballCenter.y - 4.dp.toPx()),
                                    radius = 18.dp.toPx()
                                ),
                                radius = 14.dp.toPx(),
                                center = ballCenter
                            )
                            drawLine(
                                color = ChampagneGold,
                                start = Offset(ballCenter.x - 10.dp.toPx(), ballCenter.y - 7.dp.toPx()),
                                end = Offset(ballCenter.x + 10.dp.toPx(), ballCenter.y + 7.dp.toPx()),
                                strokeWidth = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 3f))
                            )
                            drawLine(
                                color = IvoryText.copy(alpha = 0.8f),
                                start = Offset(ballCenter.x - 12.dp.toPx(), ballCenter.y - 4.dp.toPx()),
                                end = Offset(ballCenter.x + 8.dp.toPx(), ballCenter.y + 10.dp.toPx()),
                                strokeWidth = 1.2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))
                            )
                        }
                    }

                    // Central Multiplier Readout
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(bottom = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = when (phase) {
                                CricketPhase.IDLE -> "READY TO LAUNCH"
                                CricketPhase.FLYING -> "SOARING"
                                CricketPhase.CASHED_OUT -> "SIX! CASHED OUT"
                                CricketPhase.CRASHED -> "CAUGHT OUT!"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = when (phase) {
                                    CricketPhase.CRASHED -> CrimsonAccent
                                    CricketPhase.CASHED_OUT -> EmeraldGlow
                                    CricketPhase.FLYING -> ChampagneGold
                                    else -> MutedSilver
                                },
                                letterSpacing = 1.8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = String.format(Locale.US, "%.2fx", multiplier),
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 48.sp,
                            color = when (phase) {
                                CricketPhase.CRASHED -> CrimsonAccent
                                CricketPhase.CASHED_OUT -> EmeraldGlow
                                else -> IvoryText
                            }
                        )
                        if (phase == CricketPhase.CASHED_OUT) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = EmeraldGlow.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, EmeraldGlow)
                            ) {
                                Text(
                                    text = "+${formatChips(lastPayout)} chips",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = EmeraldGlow
                                )
                            }
                        } else if (phase == CricketPhase.CRASHED) {
                            Text(
                                text = "Ball dropped at ${String.format(Locale.US, "%.2fx", crashPoint)}",
                                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSilver)
                            )
                        }
                    }
                }
            }

            // Auto Cash-Out Selector
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SlateCardSurface,
                border = BorderStroke(1.dp, GoldHairline.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Auto Cash-Out Target",
                        style = MaterialTheme.typography.labelLarge.copy(color = MutedSilver)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val targets: List<Double?> = listOf(null, 1.5, 2.0, 3.0, 5.0)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        targets.forEach { target ->
                            val selected = autoCashout == target
                            Surface(
                                onClick = { if (phase != CricketPhase.FLYING) autoCashout = target },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("auto_cashout_${target?.toString() ?: "off"}"),
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) RoyalGold.copy(alpha = 0.22f) else SlateCardElevated,
                                border = BorderStroke(1.dp, if (selected) RoyalGold else HairlineOutline)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (target == null) "Off" else "${target}x",
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (selected) ChampagneGold else IvoryText
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bet Chip Selector
            BetChipSelector(
                selectedBet = selectedBet,
                enabled = phase != CricketPhase.FLYING,
                onSelect = { selectedBet = it }
            )

            // Primary Action Button
            if (phase == CricketPhase.FLYING) {
                val potential = floor(activeBet * multiplier).toLong()
                Button(
                    onClick = { cashOutAt(multiplier) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("cricket_cashout_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGlow,
                        contentColor = InkOnGold
                    )
                ) {
                    Text(
                        text = "CASH OUT  ${formatChips(potential)} CHIPS",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                }
            } else {
                GoldPrimaryButton(
                    text = "BOWL & PLAY  (${formatChips(selectedBet)} CHIPS)",
                    onClick = {
                        scope.launch {
                            val ok = onPlaceBet(GameType.AVIATOR_CRICKET, selectedBet)
                            if (ok) {
                                activeBet = selectedBet
                                crashPoint = GameEngine.generateCrashMultiplier()
                                multiplier = 1.0
                                flightProgress = 0f
                                lastPayout = 0L
                                settledRound = false
                                phase = CricketPhase.FLYING
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    testTag = "cricket_launch_button"
                )
            }

            PlayMoneyBanner()
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
