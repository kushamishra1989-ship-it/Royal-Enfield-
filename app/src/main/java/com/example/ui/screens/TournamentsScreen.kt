package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameType
import com.example.data.TournamentUi
import com.example.ui.components.ChipBalancePill
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.PlayMoneyBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatChips
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.SlateCardSurface
import com.example.viewmodel.ClubUiState

@Composable
fun TournamentsScreen(
    uiState: ClubUiState,
    onJoinTournament: (String) -> Unit,
    onPlayGame: (GameType) -> Unit,
    modifier: Modifier = Modifier
) {
    val player = uiState.player ?: return

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SectionHeader(
                    title = "Arena Tournaments",
                    subtitle = "Virtual chip pools • Solo practice rivals tagged BOT"
                )
                ChipBalancePill(chips = player.chipsBalance)
            }
        }

        items(uiState.tournaments, key = { it.id }) { tournament ->
            TournamentCard(
                tournament = tournament,
                onJoin = { onJoinTournament(tournament.id) },
                onPlay = { onPlayGame(tournament.gameType) }
            )
        }

        item {
            PlayMoneyBanner()
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun TournamentCard(
    tournament: TournamentUi,
    onJoin: () -> Unit,
    onPlay: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tournament_card_${tournament.id}"),
        shape = RoundedCornerShape(22.dp),
        color = SlateCardSurface,
        border = BorderStroke(1.2.dp, if (tournament.joined) EmeraldGlow.copy(alpha = 0.65f) else GoldHairline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RoyalGold.copy(alpha = 0.16f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = RoyalGold,
                            modifier = Modifier
                                .padding(9.dp)
                                .size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = tournament.title,
                            style = MaterialTheme.typography.titleMedium.copy(color = IvoryText),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = tournament.gameType.label,
                            style = MaterialTheme.typography.bodyMedium.copy(color = ChampagneGold)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = MutedSilver,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = tournament.timeLeftLabel,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = MutedSilver
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SlateCardElevated, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "VIRTUAL PRIZE POOL",
                        style = MaterialTheme.typography.labelSmall.copy(color = MutedSilver)
                    )
                    Text(
                        text = "${formatChips(tournament.prizePoolChips)} chips",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneGold,
                        fontSize = 14.sp
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "ENTRY",
                        style = MaterialTheme.typography.labelSmall.copy(color = MutedSilver)
                    )
                    Text(
                        text = if (tournament.entryFeeChips == 0L) "FREE" else "${formatChips(tournament.entryFeeChips)} chips",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (tournament.entryFeeChips == 0L) EmeraldGlow else IvoryText,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Standings Table (Real Player Score + Clearly Labeled BOT Rivals)
            tournament.standings.forEachIndexed { idx, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (row.isCurrentUser) EmeraldGlow.copy(alpha = 0.12f) else androidx.compose.ui.graphics.Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "#${row.rank}",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (row.rank == 1) ChampagneGold else MutedSilver,
                        modifier = Modifier.width(30.dp)
                    )
                    Text(
                        text = row.name,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = if (row.isCurrentUser) EmeraldGlow else IvoryText,
                            fontWeight = if (row.isCurrentUser) FontWeight.Bold else FontWeight.Normal
                        ),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (row.isBot) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = SapphireAccent.copy(alpha = 0.18f),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(
                                text = "BOT",
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = SapphireAccent
                            )
                        }
                    }
                    Text(
                        text = formatChips(row.scoreChips),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (row.isCurrentUser) EmeraldGlow else ChampagneGold
                    )
                }
                if (idx < tournament.standings.lastIndex) {
                    HorizontalDivider(color = HairlineOutline.copy(alpha = 0.5f))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (tournament.joined) {
                OutlinedButton(
                    onClick = onPlay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("tournament_play_${tournament.id}"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, EmeraldGlow)
                ) {
                    Text(
                        text = "PLAY ${tournament.gameType.label.uppercase()} TO SCORE",
                        color = EmeraldGlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            } else {
                GoldPrimaryButton(
                    text = if (tournament.entryFeeChips == 0L) "JOIN FREE ARENA" else "JOIN (${formatChips(tournament.entryFeeChips)} CHIPS)",
                    onClick = onJoin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    testTag = "tournament_join_${tournament.id}"
                )
            }
        }
    }
}
