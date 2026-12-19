package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AvatarStyle
import com.example.data.VipTier
import com.example.ui.components.AvatarMedallion
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.PlayMoneyBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.VipBadge
import com.example.ui.components.formatChips
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.SlateCardSurface
import com.example.viewmodel.ClubUiState
import java.util.Locale

@Composable
fun ProfileScreen(
    uiState: ClubUiState,
    onUpdateProfile: (String, Int) -> Unit,
    onHapticsToggle: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val player = uiState.player ?: return
    val tier = VipTier.forXp(player.vipXp)
    var showEditDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Luxury Profile Header Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = SlateCardSurface,
                border = BorderStroke(1.2.dp, GoldHairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AvatarMedallion(
                        avatarId = player.avatarId,
                        size = 66.dp,
                        selected = true
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = player.displayName,
                            style = MaterialTheme.typography.titleLarge.copy(color = IvoryText),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = player.phoneE164,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            color = MutedSilver
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        VipBadge(tier = tier)
                    }
                    IconButton(
                        onClick = { showEditDialog = true },
                        modifier = Modifier.testTag("edit_profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit profile",
                            tint = ChampagneGold
                        )
                    }
                }
            }
        }

        // Virtual Chips Balance Summary
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SlateCardElevated,
                border = BorderStroke(1.dp, GoldHairline.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "PLAY-MONEY VIRTUAL CHIPS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MutedSilver,
                            letterSpacing = 1.4.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatChips(player.chipsBalance),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        color = ChampagneGold
                    )
                    Text(
                        text = "Virtual entertainment tokens only — no cash value, deposits, or withdrawals.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedSilver, fontSize = 12.sp)
                    )
                }
            }
        }

        // Lifetime Fair Stats Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        label = "Rounds Played",
                        value = player.roundsPlayed.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Rounds Won",
                        value = player.winsCount.toString(),
                        valueColor = EmeraldGlow,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        label = "Best Multiplier",
                        value = String.format(Locale.US, "%.2fx", player.bestMultiplier),
                        valueColor = ChampagneGold,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Biggest Win",
                        value = formatChips(player.biggestWinChips),
                        valueColor = RoyalGold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Settings
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SlateCardSurface,
                border = BorderStroke(1.dp, HairlineOutline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Vibration,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Haptic Feedback",
                            style = MaterialTheme.typography.titleSmall.copy(color = IvoryText)
                        )
                        Text(
                            text = "Subtle vibration on hops, deals & cashouts",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MutedSilver, fontSize = 12.sp)
                        )
                    }
                    Switch(
                        checked = uiState.hapticsEnabled,
                        onCheckedChange = onHapticsToggle,
                        modifier = Modifier.testTag("haptics_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = InkOnGoldCompat,
                            checkedTrackColor = RoyalGold
                        )
                    )
                }
            }
        }

        // Full Virtual Chip Ledger
        item {
            SectionHeader(
                title = "Virtual Chip Ledger",
                subtitle = "Honest on-device log of plays, wins & bonuses"
            )
        }

        if (uiState.ledger.isEmpty()) {
            item {
                Text(
                    text = "No chip activity yet.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedSilver)
                )
            }
        } else {
            items(uiState.ledger.take(20), key = { it.id }) { entry ->
                val isGain = entry.deltaChips >= 0L
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = SlateCardSurface,
                    border = BorderStroke(1.dp, SlateCardElevated)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.bodyMedium.copy(color = IvoryText),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Balance: ${formatChips(entry.balanceAfter)}",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                color = MutedSilver
                            )
                        }
                        Text(
                            text = "${if (isGain) "+" else ""}${formatChips(entry.deltaChips)}",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (isGain) EmeraldGlow else CrimsonAccent
                        )
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CrimsonAccent.copy(alpha = 0.7f))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = CrimsonAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sign Out",
                    color = CrimsonAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            PlayMoneyBanner()
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showEditDialog) {
        var draftName by remember(player.displayName) { mutableStateOf(player.displayName) }
        var draftAvatar by remember(player.avatarId) { mutableIntStateOf(player.avatarId) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = SlateCardSurface,
            title = { Text("Edit Profile", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = { draftName = it.take(18) },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_name_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = HairlineOutline,
                            focusedTextColor = IvoryText,
                            unfocusedTextColor = IvoryText
                        )
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(AvatarStyle.entries) { style ->
                            AvatarMedallion(
                                avatarId = style.id,
                                size = 48.dp,
                                selected = draftAvatar == style.id,
                                modifier = Modifier
                                    .clickable { draftAvatar = style.id }
                                    .testTag("edit_avatar_${style.id}")
                            )
                        }
                    }
                }
            },
            confirmButton = {
                GoldPrimaryButton(
                    text = "Save",
                    onClick = {
                        onUpdateProfile(draftName, draftAvatar)
                        showEditDialog = false
                    },
                    testTag = "save_profile_button"
                )
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showEditDialog = false },
                    border = BorderStroke(1.dp, HairlineOutline)
                ) {
                    Text("Cancel", color = MutedSilver)
                }
            }
        )
    }
}

private val InkOnGoldCompat = androidx.compose.ui.graphics.Color(0xFF1A1304)

@Composable
private fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: androidx.compose.ui.graphics.Color = IvoryText
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SlateCardSurface,
        border = BorderStroke(1.dp, HairlineOutline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSilver, fontSize = 12.sp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = valueColor
            )
        }
    }
}
