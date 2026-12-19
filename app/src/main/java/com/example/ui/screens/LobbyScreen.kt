package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameType
import com.example.data.VipTier
import com.example.ui.components.AvatarMedallion
import com.example.ui.components.ChipBalancePill
import com.example.ui.components.PlayMoneyBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.VipBadge
import com.example.ui.components.formatChips
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldVelvet
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.InkOnGold
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.SlateCardSurface
import com.example.viewmodel.ClubUiState

@Composable
fun LobbyScreen(
    uiState: ClubUiState,
    onOpenGame: (GameType) -> Unit,
    onGoToArena: () -> Unit,
    onGoToRewards: () -> Unit,
    onQuickDailyClaim: () -> Unit,
    modifier: Modifier = Modifier
) {
    val player = uiState.player ?: return
    val vipTier = VipTier.forXp(player.vipXp)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Player Luxury Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarMedallion(avatarId = player.avatarId, size = 48.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = player.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(color = IvoryText),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    VipBadge(tier = vipTier)
                }
                ChipBalancePill(
                    chips = player.chipsBalance,
                    onClick = onGoToRewards
                )
            }
        }

        // Featured Club Hero Banner
        item {
            Surface(
                onClick = onGoToArena,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(166.dp)
                    .testTag("hero_tournament_banner"),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.2.dp, GoldHairline),
                shadowElevation = 6.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_club_hero),
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        ObsidianBg.copy(alpha = 0.92f),
                                        ObsidianBg.copy(alpha = 0.65f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = RoyalGold.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, RoyalGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "STADIUM SIX CUP",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = ChampagneGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Column {
                            Text(
                                text = "25,000 Chip Pool",
                                style = MaterialTheme.typography.displaySmall.copy(
                                    color = IvoryText,
                                    fontSize = 24.sp
                                )
                            )
                            Text(
                                text = "Free entry • Fair RNG • Climb live ranks",
                                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSilver)
                            )
                        }
                    }
                }
            }
        }

        // Daily Bonus Strip (when unclaimed)
        if (uiState.canClaimDailyCheckIn) {
            item {
                Surface(
                    onClick = onQuickDailyClaim,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lobby_daily_bonus_card"),
                    shape = RoundedCornerShape(16.dp),
                    color = EmeraldVelvet,
                    border = BorderStroke(1.dp, EmeraldGlow.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CardGiftcard,
                            contentDescription = null,
                            tint = EmeraldGlow,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Daily Bonus Ready!",
                                style = MaterialTheme.typography.titleSmall.copy(color = IvoryText)
                            )
                            Text(
                                text = "Claim +${formatChips(vipTier.dailyBonusChips)} free virtual chips",
                                style = MaterialTheme.typography.bodyMedium.copy(color = EmeraldGlow)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmeraldGlow
                        ) {
                            Text(
                                text = "CLAIM",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = InkOnGold
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Featured Lounge Games",
                subtitle = "Fair random outcomes • Play with virtual chips only"
            )
        }

        // Aviator Cricket Featured Card
        item {
            GameHeroCard(
                gameType = GameType.AVIATOR_CRICKET,
                drawableRes = R.drawable.img_game_cricket,
                contentDescription = stringResource(R.string.cd_cricket_banner),
                badgeText = "CRASH ARENA",
                onClick = { onOpenGame(GameType.AVIATOR_CRICKET) }
            )
        }

        // Chicken Road Featured Card
        item {
            GameHeroCard(
                gameType = GameType.CHICKEN_ROAD,
                drawableRes = R.drawable.img_game_chicken,
                contentDescription = stringResource(R.string.cd_chicken_banner),
                badgeText = "NEW • HOT",
                onClick = { onOpenGame(GameType.CHICKEN_ROAD) }
            )
        }

        // Card Tables Side-by-Side Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CompactGameCard(
                    gameType = GameType.BLACKJACK,
                    drawableRes = R.drawable.img_game_tables,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenGame(GameType.BLACKJACK) }
                )
                CompactGameCard(
                    gameType = GameType.VIDEO_POKER,
                    drawableRes = R.drawable.img_game_tables,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenGame(GameType.VIDEO_POKER) }
                )
            }
        }

        // Honest Recent Rounds Ledger Preview
        if (uiState.ledger.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(2.dp))
                SectionHeader(
                    title = "Your Recent Activity",
                    subtitle = "Verified on-device virtual chip log"
                )
            }
            items(uiState.ledger.take(4)) { entry ->
                val isGain = entry.deltaChips >= 0
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = SlateCardSurface,
                    border = BorderStroke(1.dp, SlateCardElevated)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isGain) EmeraldGlow.copy(alpha = 0.14f) else RoyalGold.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = entry.gameTag,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isGain) EmeraldGlow else ChampagneGold
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = entry.title,
                            style = MaterialTheme.typography.bodyMedium.copy(color = IvoryText),
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${if (isGain) "+" else ""}${formatChips(entry.deltaChips)}",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (isGain) EmeraldGlow else MutedSilver
                        )
                    }
                }
            }
        }

        item {
            PlayMoneyBanner()
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun GameHeroCard(
    gameType: GameType,
    drawableRes: Int,
    contentDescription: String,
    badgeText: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(168.dp)
            .testTag("game_card_${gameType.name.lowercase()}"),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.2.dp, GoldHairline),
        shadowElevation = 5.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ObsidianBg.copy(alpha = 0.92f),
                                ObsidianBg.copy(alpha = 0.50f),
                                ObsidianBg.copy(alpha = 0.12f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ObsidianBg.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.8f))
                    ) {
                        Text(
                            text = badgeText,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = EmeraldGlow.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = gameType.maxMultiplierLabel,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = EmeraldGlow,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = gameType.label,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = IvoryText,
                                fontSize = 20.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = gameType.subtitle,
                            style = MaterialTheme.typography.bodyMedium.copy(color = MutedSilver),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RoyalGold
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = InkOnGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "PLAY",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = InkOnGold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactGameCard(
    gameType: GameType,
    drawableRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(152.dp)
            .testTag("game_card_${gameType.name.lowercase()}"),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, GoldHairline),
        color = SlateCardSurface
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = stringResource(R.string.cd_cards_banner),
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianBg.copy(alpha = 0.25f),
                                ObsidianBg.copy(alpha = 0.88f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ObsidianBg.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = gameType.maxMultiplierLabel,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Column {
                    Text(
                        text = gameType.label,
                        style = MaterialTheme.typography.titleMedium.copy(color = IvoryText),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = gameType.subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MutedSilver,
                            fontSize = 11.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
