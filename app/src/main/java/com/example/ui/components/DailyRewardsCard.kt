package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DailyRewardTier
import com.example.data.local.DailyRewardsManager
import com.example.ui.theme.DemoAmber
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.SteamCyan

@Composable
fun DailyRewardsBanner(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var state by remember { mutableStateOf(DailyRewardsManager.load(context)) }
    var showDialog by remember { mutableStateOf(false) }
    var lastClaimedTier by remember { mutableStateOf<DailyRewardTier?>(null) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { showDialog = true }
            .testTag("daily_rewards_banner"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, if (state.canClaimToday) DemoAmber.copy(alpha = 0.75f) else MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier.size(38.dp).clip(CircleShape).background(DemoAmber.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = "Daily Rewards", tint = DemoAmber, modifier = Modifier.size(20.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "DAILY SIGN-IN • DAY ${state.streakDay}/7",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = DemoAmber, modifier = Modifier.size(13.dp))
                            Text("${state.totalCoins}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DemoAmber)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = SteamCyan, modifier = Modifier.size(13.dp))
                            Text(DailyRewardsManager.formatPlayTime(state.playTimeMinutes), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = SteamCyan)
                        }
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (state.canClaimToday) DemoAmber else MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Text(
                    text = if (state.canClaimToday) "CLAIM" else "CLAIMED",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (state.canClaimToday) Color.Black else OnlineGreen,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = DemoAmber)
                    Text("Daily Login Rewards", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Balance: ${state.totalCoins} Coins  •  ${DailyRewardsManager.formatPlayTime(state.playTimeMinutes)} Demo Play Time",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OnlineGreen
                    )
                    lastClaimedTier?.let { t ->
                        Text(
                            "Claimed Day ${t.day}: +${t.coins} Coins & +${t.playMinutes} min!",
                            fontSize = 11.sp,
                            color = DemoAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(DailyRewardsManager.tiers, key = { it.day }) { tier ->
                            val isClaimed = if (state.canClaimToday) tier.day < state.streakDay else tier.day <= state.streakDay
                            val isToday = tier.day == state.streakDay && state.canClaimToday
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = when {
                                    isToday -> DemoAmber.copy(alpha = 0.22f)
                                    isClaimed -> OnlineGreen.copy(alpha = 0.14f)
                                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        isToday -> DemoAmber
                                        isClaimed -> OnlineGreen.copy(alpha = 0.6f)
                                        else -> MaterialTheme.colorScheme.outline
                                    }
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 7.dp, horizontal = 3.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text("D${tier.day}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    if (isClaimed) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Claimed", tint = OnlineGreen, modifier = Modifier.size(16.dp))
                                    } else {
                                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = DemoAmber, modifier = Modifier.size(15.dp))
                                    }
                                    Text("+${tier.coins}", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = DemoAmber, textAlign = TextAlign.Center)
                                    Text("+${tier.playMinutes}m", fontSize = 8.sp, color = SteamCyan, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                    Text(
                        "Local demo balance saved on your phone (not paid cloud server credits).",
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val (updated, tier) = DailyRewardsManager.claimToday(context)
                        state = updated
                        if (tier != null) lastClaimedTier = tier
                    },
                    enabled = state.canClaimToday,
                    colors = ButtonDefaults.buttonColors(containerColor = DemoAmber, contentColor = Color.Black),
                    modifier = Modifier.testTag("claim_daily_reward_btn")
                ) {
                    Text(if (state.canClaimToday) "Claim Day ${state.streakDay}" else "Come Back Tomorrow", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Close") }
            }
        )
    }
}
