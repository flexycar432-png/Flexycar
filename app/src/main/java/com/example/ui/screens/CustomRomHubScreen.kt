package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun CustomRomHubScreen(
    onBootIphoneRom: (CloudPhoneProfile) -> Unit,
    onBootSamsungRom: (SamsungDeviceModel) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedIphone by remember { mutableStateOf(CloudPhoneProfile.IPHONE_16_PRO_MAX) }
    var selectedSamsung by remember { mutableStateOf(SamsungDeviceModel.GALAXY_S26_ULTRA) }

    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("custom_rom_hub_screen")
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("custom_rom_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CUSTOM ROM STUDIO",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Virtual Phone OS Simulators inside Play Verse",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
            ) {
                Text(
                    text = "2 ROMs READY",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Honest Info Banner
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Interactive Custom ROM Mode",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Boot virtual iPhone 15/16 Pro Max or Samsung S23/S26 Ultra inside your Cloud Gaming app with Control Center, AssistiveTouch, real brightness/volume, browser, settings & games.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }

            // ROM 1: iPhone 15 / 16 Pro Max (iOS Custom ROM)
            item {
                RomSelectionCard(
                    badge = "ROM 01 • iOS",
                    title = "Apple iPhone Custom ROM",
                    subtitle = "${selectedIphone.displayName} • ${selectedIphone.osLabel}",
                    specLine = selectedIphone.specLine,
                    accent = Color(0xFFE09F67),
                    gradientColors = listOf(Color(0xFF1F1612), Color(0xFF12141E)),
                    icon = Icons.Rounded.PhoneIphone,
                    features = listOf(
                        "Dynamic Island & Titanium Wallpapers",
                        "Pull-Down iOS Control Center (Volume, Brightness, Torch)",
                        "Draggable AssistiveTouch Ball & Quick Menu",
                        "Safari, App Store, Settings & Play Verse Cloud Games"
                    ),
                    modelChips = listOf(
                        "15 Pro Max" to (selectedIphone == CloudPhoneProfile.IPHONE_15_PRO_MAX),
                        "16 Pro Max" to (selectedIphone == CloudPhoneProfile.IPHONE_16_PRO_MAX),
                        "18 Pro" to (selectedIphone == CloudPhoneProfile.IPHONE_18_PRO)
                    ),
                    onSelectChip = { idx ->
                        selectedIphone = when (idx) {
                            0 -> CloudPhoneProfile.IPHONE_15_PRO_MAX
                            1 -> CloudPhoneProfile.IPHONE_16_PRO_MAX
                            else -> CloudPhoneProfile.IPHONE_18_PRO
                        }
                    },
                    bootLabel = "Boot ${selectedIphone.shortLabel} ROM",
                    testTag = "boot_iphone_rom_btn",
                    onBoot = { onBootIphoneRom(selectedIphone) }
                )
            }

            // ROM 2: Samsung Galaxy S23 / S26 Ultra (One UI Custom ROM)
            item {
                RomSelectionCard(
                    badge = "ROM 02 • ONE UI",
                    title = "Samsung Galaxy Ultra ROM",
                    subtitle = "${selectedSamsung.displayName} • ${selectedSamsung.oneUiVersion}",
                    specLine = "${selectedSamsung.chipset} • ${selectedSamsung.ramLabel} • ${selectedSamsung.storageLabel}",
                    accent = Color(0xFF8B5CF6),
                    gradientColors = listOf(Color(0xFF19122E), Color(0xFF0E1528)),
                    icon = Icons.Rounded.Android,
                    features = listOf(
                        "One UI Quick Panel Control Menu & Game Booster 120Hz",
                        "Draggable Assistant Menu (AssistiveTouch) & Edge Panel",
                        "Device Care RAM Optimizer & Samsung One UI Settings",
                        "Samsung Internet, Galaxy Store, My Files & Cloud Games"
                    ),
                    modelChips = listOf(
                        SamsungDeviceModel.GALAXY_S23_ULTRA.shortLabel to (selectedSamsung == SamsungDeviceModel.GALAXY_S23_ULTRA),
                        SamsungDeviceModel.GALAXY_S26_ULTRA.shortLabel to (selectedSamsung == SamsungDeviceModel.GALAXY_S26_ULTRA)
                    ),
                    onSelectChip = { idx ->
                        selectedSamsung = if (idx == 0) {
                            SamsungDeviceModel.GALAXY_S23_ULTRA
                        } else {
                            SamsungDeviceModel.GALAXY_S26_ULTRA
                        }
                    },
                    bootLabel = "Boot ${selectedSamsung.shortLabel} ROM",
                    testTag = "boot_samsung_rom_btn",
                    onBoot = { onBootSamsungRom(selectedSamsung) }
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun RomSelectionCard(
    badge: String,
    title: String,
    subtitle: String,
    specLine: String,
    accent: Color,
    gradientColors: List<Color>,
    icon: ImageVector,
    features: List<String>,
    modelChips: List<Pair<String, Boolean>>,
    onSelectChip: (Int) -> Unit,
    bootLabel: String,
    testTag: String,
    onBoot: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = gradientColors.first(),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(gradientColors))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(accent.copy(alpha = 0.20f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(28.dp))
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = badge,
                        color = accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = subtitle,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = specLine,
                color = Color.White.copy(alpha = 0.68f),
                fontSize = 11.sp
            )

            // Model Version Selector Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                modelChips.forEachIndexed { index, (label, selected) ->
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) accent else Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) accent else Color.White.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onSelectChip(index) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                            }
                            Text(
                                text = label,
                                color = if (selected) Color.Black else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                features.forEach { feat ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                        Text(
                            text = feat,
                            color = Color.White.copy(alpha = 0.86f),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Button(
                onClick = onBoot,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(testTag)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = bootLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
