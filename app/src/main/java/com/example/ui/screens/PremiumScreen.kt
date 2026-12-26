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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MembershipTier
import com.example.ui.theme.DemoAmber
import com.example.ui.theme.DemoAmberBg
import com.example.ui.theme.SteamCyan

@Composable
fun PremiumScreen(
    currentTier: MembershipTier,
    onSelectTier: (MembershipTier) -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = primary, modifier = Modifier.size(28.dp))
                    Text("MEMBERSHIP PLANS", style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold))
                }
                Text(
                    "Transparent streaming quality tiers, session limits, and pricing.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Honest preview disclosure
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = DemoAmberBg,
                border = BorderStroke(1.dp, DemoAmber.copy(alpha = 0.55f))
            ) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = DemoAmber, modifier = Modifier.size(20.dp))
                    Text(
                        "Preview Billing Notice: Selecting a tier below previews how 720p, 1080p, and 4K options behave inside Play Verse. No real charges are billed in this APK.",
                        style = MaterialTheme.typography.bodySmall,
                        color = DemoAmber
                    )
                }
            }
        }

        // Free Tier
        item {
            TierCard(
                tier = MembershipTier.FREE,
                headline = "Free Membership",
                price = "$0",
                period = "/ month",
                badge = "STANDARD",
                accent = MaterialTheme.colorScheme.onSurfaceVariant,
                isActive = currentTier == MembershipTier.FREE,
                features = listOf(
                    "Up to 720p & 1080p @ 60 FPS (host dependent)",
                    "Unlimited Steam Link local/remote play",
                    "Standard queue priority on public cloud rigs",
                    "60-minute max cloud session limit",
                    "Touch controls, gamepads, keyboard & mouse"
                ),
                limitsText = "Usage limit: 1 hr per cloud session • Re-queue allowed • No 4K HDR.",
                onSelect = { onSelectTier(MembershipTier.FREE) }
            )
        }

        // Premium Tier
        item {
            TierCard(
                tier = MembershipTier.PREMIUM,
                headline = "Premium Cloud",
                price = "$9.99",
                period = "/ month",
                badge = "RECOMMENDED",
                accent = primary,
                isActive = currentTier == MembershipTier.PREMIUM,
                features = listOf(
                    "Full 1080p @ 60 FPS with high bitrate (35 Mbps)",
                    "Priority server access — skip standard queues",
                    "Up to 6-hour continuous cloud sessions",
                    "Enhanced H.265 / HEVC streaming profile",
                    "Cloud profile presets & Steam Link integration"
                ),
                limitsText = "Usage limit: 6 hr continuous sessions • Estimated 100 hrs/mo priority cap.",
                onSelect = { onSelectTier(MembershipTier.PREMIUM) }
            )
        }

        // Ultra 4K Tier
        item {
            TierCard(
                tier = MembershipTier.ULTRA,
                headline = "Ultra 4K RTX",
                price = "$19.99",
                period = "/ month",
                badge = "4K 120 FPS",
                accent = SteamCyan,
                isActive = currentTier == MembershipTier.ULTRA,
                features = listOf(
                    "Up to 4K (3840×2160) @ 120 FPS HDR10",
                    "Ray-tracing ready codec presets (50+ Mbps)",
                    "8-hour continuous cloud gaming sessions",
                    "Lowest-latency routing target (<25 ms)",
                    "Dedicated ultrawide & tablet display profiles"
                ),
                limitsText = "Usage limit: 8 hr sessions • Requires 45+ Mbps stable Wi-Fi 6 / 5G.",
                onSelect = { onSelectTier(MembershipTier.ULTRA) }
            )
        }

        // Streaming Quality Comparison Table
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Streaming Quality Breakdown", style = MaterialTheme.typography.titleMedium)
                    ComparisonRow("Preset", "Free", "Premium", "Ultra", isHeader = true)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    ComparisonRow("Max Res.", "1080p", "1080p+", "4K HDR")
                    ComparisonRow("Frame Rate", "60 FPS", "60 FPS", "120 FPS")
                    ComparisonRow("Bitrate", "12–20M", "35 Mbps", "50+ Mbps")
                    ComparisonRow("Session", "1 hr", "6 hrs", "8 hrs")
                    ComparisonRow("Steam Play", "Included", "Included", "Included")
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun TierCard(
    tier: MembershipTier,
    headline: String,
    price: String,
    period: String,
    badge: String,
    accent: Color,
    isActive: Boolean,
    features: List<String>,
    limitsText: String,
    onSelect: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = if (isActive) accent.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(if (isActive) 2.dp else 1.dp, if (isActive) accent else MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = accent.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(headline, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = price,
                        style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (isActive) accent else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = period,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 5.dp, start = 2.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                features.forEach { feat ->
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp).padding(top = 1.dp)
                        )
                        Text(feat, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Text(
                    text = limitsText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            if (isActive) {
                OutlinedButton(
                    onClick = onSelect,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, accent),
                    modifier = Modifier.fillMaxWidth().testTag("tier_active_${tier.name.lowercase()}")
                ) {
                    Text("ACTIVE PREVIEW TIER", color = accent, style = MaterialTheme.typography.labelLarge)
                }
            } else {
                Button(
                    onClick = onSelect,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (tier == MembershipTier.FREE) MaterialTheme.colorScheme.surfaceContainerHigh else accent,
                        contentColor = if (tier == MembershipTier.FREE) MaterialTheme.colorScheme.onSurface else Color.Black
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("tier_select_${tier.name.lowercase()}")
                ) {
                    Text("PREVIEW ${tier.label.uppercase()}", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun ComparisonRow(
    c1: String,
    c2: String,
    c3: String,
    c4: String,
    isHeader: Boolean = false
) {
    val style = if (isHeader) {
        MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp)
    } else {
        MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp)
    }
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(c1, style = style, color = if (isHeader) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.3f))
        Text(c2, style = style, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Text(c3, style = style, color = if (isHeader) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Text(c4, style = style, color = if (isHeader) SteamCyan else SteamCyan, modifier = Modifier.weight(1f))
    }
}
