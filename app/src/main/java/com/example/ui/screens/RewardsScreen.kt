package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MissionProgressEntity
import com.example.data.VipTier
import com.example.ui.components.ChipBalancePill
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.PlayMoneyBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.VipBadge
import com.example.ui.components.formatChips
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldVelvet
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
import com.example.viewmodel.ClubUiState

@Composable
fun RewardsScreen(
    uiState: ClubUiState,
    onClaimDailyCheckIn: () -> Unit,
    onClaimMission: (String) -> Unit,
    onRedeemCode: (String) -> Unit,
    onClaimFreeRefill: () -> Unit,
    modifier: Modifier = Modifier
) {
    val player = uiState.player ?: return
    val context = LocalContext.current
    val currentTier = VipTier.forXp(player.vipXp)
    val nextTier = VipTier.nextTier(currentTier)
    var codeInput by remember { mutableStateOf("") }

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
                    title = "Club Rewards",
                    subtitle = "VIP tiers, daily missions & free virtual chips"
                )
                ChipBalancePill(chips = player.chipsBalance)
            }
        }

        // VIP Tier Progression Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = SlateCardSurface,
                border = BorderStroke(1.2.dp, currentTier.badgeColor.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "VIP Club Status",
                                style = MaterialTheme.typography.titleMedium.copy(color = IvoryText)
                            )
                            Text(
                                text = "${player.vipXp} Club XP earned from fair play",
                                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSilver)
                            )
                        }
                        VipBadge(tier = currentTier)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val progress = if (nextTier == null) 1f else {
                        ((player.vipXp - currentTier.minXp).toFloat() / (nextTier.minXp - currentTier.minXp).coerceAtLeast(1)).coerceIn(0f, 1f)
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = currentTier.badgeColor,
                        trackColor = SlateCardElevated
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (nextTier != null)
                            "${nextTier.minXp - player.vipXp} XP until ${nextTier.title} (${formatChips(nextTier.dailyBonusChips)} daily chips)"
                        else
                            "Maximum Royal Diamond Tier reached!",
                        style = MaterialTheme.typography.bodyMedium.copy(color = ChampagneGold, fontSize = 12.sp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(VipTier.entries) { tier ->
                            val reached = player.vipXp >= tier.minXp
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (reached) tier.badgeColor.copy(alpha = 0.14f) else SlateCardElevated,
                                border = BorderStroke(1.dp, if (reached) tier.badgeColor else HairlineOutline),
                                modifier = Modifier.width(150.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = tier.badgeColor,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = tier.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = tier.badgeColor
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = tier.perkSummary,
                                        fontSize = 11.sp,
                                        color = MutedSilver,
                                        lineHeight = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Daily Check-In Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = if (uiState.canClaimDailyCheckIn) EmeraldVelvet else SlateCardSurface,
                border = BorderStroke(1.dp, if (uiState.canClaimDailyCheckIn) EmeraldGlow else HairlineOutline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = null,
                        tint = if (uiState.canClaimDailyCheckIn) EmeraldGlow else MutedSilver,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Check-In Bonus",
                            style = MaterialTheme.typography.titleSmall.copy(color = IvoryText)
                        )
                        Text(
                            text = "Streak: Day ${player.checkInStreak.coerceAtLeast(1)} • +${formatChips(currentTier.dailyBonusChips)} base chips",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MutedSilver)
                        )
                    }
                    Button(
                        onClick = onClaimDailyCheckIn,
                        enabled = uiState.canClaimDailyCheckIn,
                        modifier = Modifier.testTag("claim_daily_checkin_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldGlow,
                            contentColor = InkOnGold,
                            disabledContainerColor = SlateCardElevated,
                            disabledContentColor = MutedSilver
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (uiState.canClaimDailyCheckIn) "CLAIM" else "CLAIMED",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Low-Balance Free Refill Card
        item {
            val eligible = player.chipsBalance < 500L
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SlateCardSurface,
                border = BorderStroke(1.dp, if (eligible) RoyalGold else HairlineOutline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        tint = if (eligible) RoyalGold else MutedSilver,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Free Practice Refill (+1,500)",
                            style = MaterialTheme.typography.titleSmall.copy(color = IvoryText)
                        )
                        Text(
                            text = if (eligible) "Balance below 500 — claim free chips!" else "Unlocks anytime balance drops below 500",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MutedSilver, fontSize = 12.sp)
                        )
                    }
                    OutlinedButton(
                        onClick = onClaimFreeRefill,
                        enabled = eligible,
                        modifier = Modifier.testTag("claim_refill_button"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (eligible) RoyalGold else HairlineOutline)
                    ) {
                        Text(
                            text = "Refill",
                            color = if (eligible) ChampagneGold else MutedSilver,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Daily Missions
        item {
            SectionHeader(
                title = "Daily Missions",
                subtitle = "Automatically tracked from real gameplay rounds"
            )
        }

        items(uiState.missions, key = { it.missionId }) { mission ->
            MissionRowCard(
                mission = mission,
                onClaim = { onClaimMission(mission.missionId) }
            )
        }

        // Promo Code & Referral Share Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = SlateCardSurface,
                border = BorderStroke(1.dp, GoldHairline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.ConfirmationNumber,
                            contentDescription = null,
                            tint = RoyalGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Custom Bonus Code",
                            style = MaterialTheme.typography.titleMedium.copy(color = IvoryText)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Try starter codes: ROYAL500, CRICKET250, or CLUB300",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedSilver, fontSize = 12.sp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = codeInput,
                            onValueChange = { codeInput = it.uppercase().take(14) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bonus_code_input"),
                            placeholder = { Text("Enter code") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoyalGold,
                                unfocusedBorderColor = HairlineOutline,
                                focusedTextColor = IvoryText,
                                unfocusedTextColor = IvoryText,
                                cursorColor = RoyalGold
                            )
                        )
                        GoldPrimaryButton(
                            text = "Apply",
                            onClick = {
                                if (codeInput.isNotBlank()) {
                                    onRedeemCode(codeInput)
                                    codeInput = ""
                                }
                            },
                            enabled = codeInput.isNotBlank(),
                            testTag = "redeem_code_button"
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = SlateCardElevated,
                        border = BorderStroke(1.dp, HairlineOutline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Your Referral Code",
                                    style = MaterialTheme.typography.labelSmall.copy(color = MutedSilver)
                                )
                                Text(
                                    text = player.referralCode,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = ChampagneGold
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Join me on Royal Crest (free-to-play virtual chips arcade)! My referral code: ${player.referralCode}"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Referral Code"))
                                },
                                modifier = Modifier.testTag("share_referral_button"),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, RoyalGold)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = stringResource(R.string.cd_share_referral),
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share", color = ChampagneGold, fontWeight = FontWeight.Bold)
                            }
                        }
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
private fun MissionRowCard(
    mission: MissionProgressEntity,
    onClaim: () -> Unit
) {
    val completed = mission.currentValue >= mission.targetValue
    val progress = (mission.currentValue.toFloat() / mission.targetValue.coerceAtLeast(1)).coerceIn(0f, 1f)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mission_card_${mission.missionId}"),
        shape = RoundedCornerShape(16.dp),
        color = SlateCardSurface,
        border = BorderStroke(
            1.dp,
            when {
                mission.claimed -> HairlineOutline
                completed -> EmeraldGlow
                else -> GoldHairline.copy(alpha = 0.7f)
            }
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mission.title,
                        style = MaterialTheme.typography.titleSmall.copy(color = IvoryText)
                    )
                    Text(
                        text = mission.description,
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedSilver, fontSize = 12.sp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                when {
                    mission.claimed -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldGlow,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Done", color = EmeraldGlow, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                    completed -> {
                        Button(
                            onClick = onClaim,
                            modifier = Modifier.testTag("claim_mission_${mission.missionId}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldGlow,
                                contentColor = InkOnGold
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("+${mission.rewardChips}", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .background(RoyalGold.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "+${mission.rewardChips}",
                                fontFamily = JetBrainsMonoFamily,
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (completed) EmeraldGlow else RoyalGold,
                    trackColor = SlateCardElevated
                )
                Text(
                    text = "${mission.currentValue}/${mission.targetValue}",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = MutedSilver
                )
            }
        }
    }
}
