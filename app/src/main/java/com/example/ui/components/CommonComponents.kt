package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AvatarStyle
import com.example.data.PlayingCard
import com.example.data.VipTier
import com.example.ui.theme.CardInk
import com.example.ui.theme.CardIvory
import com.example.ui.theme.CardRed
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepBronze
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.InkOnGold
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.SlateCardSurface
import java.text.NumberFormat
import java.util.Locale

fun formatChips(amount: Long): String =
    NumberFormat.getNumberInstance(Locale.US).format(amount)

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "gold_button"
) {
    val brush = Brush.horizontalGradient(
        colors = if (enabled) listOf(DeepBronze, RoyalGold, ChampagneGold, RoyalGold)
        else listOf(Color(0xFF393A3F), Color(0xFF474950))
    )
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(52.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(14.dp))
            .background(brush),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = InkOnGold,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = Color(0xFF9EA4B0)
        ),
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ChipBalancePill(
    chips: Long,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.MonetizationOn,
                contentDescription = stringResource(R.string.cd_chip_balance),
                tint = RoyalGold,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = formatChips(chips),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = ChampagneGold,
                maxLines = 1
            )
        }
    }

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier
                .testTag("chip_balance_pill"),
            shape = RoundedCornerShape(50),
            color = SlateCardSurface,
            border = BorderStroke(1.dp, GoldHairline)
        ) {
            Box(
                modifier = Modifier.padding(vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) { content() }
        }
    } else {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(50),
            color = SlateCardSurface,
            border = BorderStroke(1.dp, GoldHairline)
        ) { content() }
    }
}

@Composable
fun VipBadge(tier: VipTier, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = tier.badgeColor.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, tier.badgeColor.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = tier.badgeColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = tier.title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = tier.badgeColor
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun AvatarMedallion(
    avatarId: Int,
    size: Dp = 44.dp,
    selected: Boolean = false,
    modifier: Modifier = Modifier
) {
    val style = AvatarStyle.byId(avatarId)
    val ringColor = if (selected) ChampagneGold else Color(style.ringColorHex)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(style.bgColorHex).copy(alpha = 1f), DeepNavySurface)
                )
            )
            .border(width = if (selected) 2.5.dp else 1.5.dp, color = ringColor, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = style.monogram,
            style = MaterialTheme.typography.labelLarge.copy(
                color = ringColor,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.30f).sp
            ),
            maxLines = 1
        )
    }
}

@Composable
fun PlayMoneyBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = SlateCardSurface.copy(alpha = 0.8f),
        border = BorderStroke(1.dp, GoldHairline.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                tint = EmeraldGlow,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(R.string.play_money_disclaimer),
                style = MaterialTheme.typography.labelSmall.copy(color = MutedSilver),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GameTopBar(
    title: String,
    chipsBalance: Long,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("game_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                tint = IvoryText
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(
                color = ChampagneGold,
                fontSize = 19.sp
            ),
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        ChipBalancePill(chips = chipsBalance)
    }
}

@Composable
fun BetChipSelector(
    options: List<Long> = listOf(50L, 100L, 250L, 500L, 1000L),
    selectedBet: Long,
    enabled: Boolean,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { amount ->
            val isSelected = selectedBet == amount
            Surface(
                onClick = { if (enabled) onSelect(amount) },
                enabled = enabled,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("bet_chip_$amount"),
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) RoyalGold else SlateCardElevated,
                border = BorderStroke(1.dp, if (isSelected) ChampagneGold else GoldHairline)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (amount >= 1000L) "${amount / 1000}K" else amount.toString(),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (isSelected) InkOnGold else IvoryText
                    )
                }
            }
        }
    }
}

@Composable
fun PlayingCardView(
    card: PlayingCard,
    modifier: Modifier = Modifier,
    width: Dp = 62.dp,
    height: Dp = 90.dp,
    clickableHold: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val scale by animateFloatAsState(
        targetValue = if (card.held) 1.05f else 1f,
        label = "cardScale"
    )
    val baseModifier = modifier
        .scale(scale)
        .width(width)
        .height(height)
        .then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        )

    Surface(
        modifier = baseModifier,
        shape = RoundedCornerShape(10.dp),
        color = if (card.faceUp) CardIvory else DeepNavySurface,
        border = BorderStroke(
            width = if (card.held) 2.5.dp else 1.2.dp,
            color = when {
                card.held -> ChampagneGold
                !card.faceUp -> RoyalGold
                else -> Color(0xFFD9CFAF)
            }
        ),
        shadowElevation = if (card.held) 8.dp else 4.dp
    ) {
        if (!card.faceUp) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp)
                    .border(1.dp, GoldHairline, RoundedCornerShape(6.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF152031), Color(0xFF0B111A))
                        ),
                        shape = RoundedCornerShape(6.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "♦",
                    color = RoyalGold,
                    fontSize = 20.sp
                )
            }
        } else {
            val ink = if (card.suit.isRed) CardRed else CardInk
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = card.rank.label,
                        color = ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 14.sp
                    )
                    Text(
                        text = card.suit.symbol,
                        color = ink,
                        fontSize = 12.sp,
                        lineHeight = 12.sp
                    )
                }
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = card.suit.symbol,
                        color = ink.copy(alpha = 0.9f),
                        fontSize = 24.sp
                    )
                }
                if (clickableHold && card.held) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(RoyalGold, RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "HOLD",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkOnGold
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(
                color = IvoryText,
                fontSize = 18.sp
            )
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSilver)
            )
        }
    }
}
