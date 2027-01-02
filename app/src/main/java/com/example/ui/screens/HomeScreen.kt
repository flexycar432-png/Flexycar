package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ConnectedInputDevices
import com.example.data.model.GameCategory
import com.example.data.model.GameEntity
import com.example.data.model.HostStatusState
import com.example.data.model.SeedCatalog
import com.example.data.model.SteamConnectionState
import com.example.ui.components.DailyRewardsBanner
import com.example.ui.components.GamePosterCard
import com.example.ui.components.NotificationsDialog
import com.example.ui.components.PlayVerseArtworkImage
import com.example.ui.components.PlayVerseEmblem
import com.example.ui.components.StatusPill
import com.example.ui.theme.DemoAmber
import com.example.ui.theme.DemoAmberBg
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.SteamCyan

@Composable
fun HomeScreen(
    allGames: List<GameEntity>,
    filteredGames: List<GameEntity>,
    selectedCategory: GameCategory,
    searchQuery: String,
    steamState: SteamConnectionState,
    hostStatus: HostStatusState,
    connectedDevices: ConnectedInputDevices,
    onSelectCategory: (GameCategory) -> Unit,
    onSearchChange: (String) -> Unit,
    onGameClick: (GameEntity) -> Unit,
    onToggleFavorite: (GameEntity) -> Unit,
    onOpenCloudPhone: () -> Unit,
    onOpenCloudPc: () -> Unit,
    onOpenGameHubDesktop: () -> Unit = {},
    onOpenNewCloudGaming: () -> Unit = {},
    onOpenThreeACloud: () -> Unit = {},
    onOpenOpenNow: () -> Unit = {},
    onOpenNvidiaPcHost: () -> Unit = {},
    onOpenRealCloudPc: () -> Unit = {},
    onOpenNewCloudPc: () -> Unit = {},
    onOpenWindows11CloudPc: () -> Unit = {},
    onOpenWinlator: () -> Unit = {},
    onOpenCustomRom: () -> Unit = {},
    onOpenIphone16CloudOs: () -> Unit = {},
    onOpenIphone18CloudVm: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onPlayOnGeForceNow: (GameEntity) -> Unit = onGameClick,
    modifier: Modifier = Modifier
) {
    var searchExpanded by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }

    val featuredGame = remember(allGames) {
        allGames.firstOrNull { it.isFeatured } ?: allGames.firstOrNull()
    }
    val upcomingAndNewReleases = remember(filteredGames) {
        filteredGames.filter { it.isComingSoon || it.isAvailableBadge }
    }
    val geforceFreeGames = remember(filteredGames) {
        filteredGames.filter { it.isGeForceNowFree }
    }
    val ubisoftGames = remember(filteredGames) {
        filteredGames.filter { it.isUbisoftGame }
    }
    val gfnCloudGames = remember(filteredGames) {
        filteredGames.filter { it.isGeForceNowSupported && !it.isGeForceNowFree && !it.isUbisoftGame }
    }
    val showcaseGames = remember(allGames) {
        allGames.filter { it.id in setOf("forza_horizon_5", "rdr2", "cyberpunk_2077") }
    }
    val pcPopular = remember(filteredGames) {
        filteredGames.filter { (it.platform == "PC" || it.platform == "BOTH") && !it.isComingSoon }
    }
    val androidGames = remember(filteredGames) {
        filteredGames.filter { it.platform == "ANDROID" || it.platform == "BOTH" }
    }

    if (showNotifications) {
        NotificationsDialog(
            items = SeedCatalog.notifications,
            onDismiss = { showNotifications = false }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("home_game_library_root"),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Top Brand Bar
        item {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PlayVerseEmblem(size = 34.dp)
                        Column {
                            Text(
                                text = "PLAY VERSE",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.6.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "CLOUD GAMING",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.4.sp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                searchExpanded = !searchExpanded
                                if (!searchExpanded) onSearchChange("")
                            },
                            modifier = Modifier.testTag("home_search_toggle")
                        ) {
                            Icon(
                                imageVector = if (searchExpanded) Icons.Outlined.Close else Icons.Outlined.Search,
                                contentDescription = "Search games",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        IconButton(
                            onClick = { showNotifications = true },
                            modifier = Modifier.testTag("home_notifications_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Notifications",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        IconButton(
                            onClick = onOpenProfile,
                            modifier = Modifier.testTag("home_login_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = "Profile",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Live status strip
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        when (hostStatus) {
                            is HostStatusState.Online -> StatusPill(
                                text = "HOST ONLINE • ${hostStatus.latencyMs}ms",
                                dotColor = OnlineGreen,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                textColor = OnlineGreen
                            )
                            is HostStatusState.Checking -> StatusPill(
                                text = "CHECKING HOST...",
                                dotColor = MaterialTheme.colorScheme.primary,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                textColor = MaterialTheme.colorScheme.primary
                            )
                            else -> StatusPill(
                                text = "VIRTUAL DESKTOP READY",
                                dotColor = OnlineGreen,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                textColor = OnlineGreen
                            )
                        }
                    }
                    item {
                        when (steamState) {
                            is SteamConnectionState.Connected -> StatusPill(
                                text = "STEAM: ${steamState.ownedCount} GAMES",
                                dotColor = SteamCyan,
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                textColor = SteamCyan
                            )
                            is SteamConnectionState.Syncing -> StatusPill(
                                text = "STEAM SYNCING...",
                                dotColor = SteamCyan,
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                textColor = SteamCyan
                            )
                            else -> StatusPill(
                                text = "STEAM PLAY READY",
                                dotColor = SteamCyan,
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                textColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (connectedDevices.hasGamepad) {
                        item {
                            StatusPill(
                                text = "CONTROLLER READY",
                                dotColor = MaterialTheme.colorScheme.primary,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                textColor = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = searchExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Search ANANTA, NTE, GTA VI, Ubisoft, GFN...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .testTag("home_search_input")
                    )
                }
            }
        }

        // Featured Hero Banner
        if (featuredGame != null && searchQuery.isBlank()) {
            item {
                FeaturedHeroBanner(
                    game = featuredGame,
                    onPlayClick = { onPlayOnGeForceNow(featuredGame) },
                    onDetailsClick = { onGameClick(featuredGame) },
                    onToggleFavorite = { onToggleFavorite(featuredGame) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // 7-Day Daily Sign-In Rewards (Coins & Demo Play Time)
        item {
            DailyRewardsBanner(modifier = Modifier.padding(horizontal = 16.dp))
        }

        // Side-by-Side 1-Tap Launchers: CLOUD PHONE DEMO & CLOUD PC
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenCloudPhone)
                        .testTag("open_cloud_phone_card"),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhoneIphone,
                                contentDescription = "iPhone 18 Pro Demo",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "CLOUD PHONE VM",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                            Text(
                                text = "iPhone 18 • Android 17/15",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenCloudPc)
                        .testTag("open_cloud_pc_card"),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    border = BorderStroke(1.dp, SteamCyan.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SteamCyan),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Computer,
                                contentDescription = "Cloud PC",
                                tint = MaterialTheme.colorScheme.onTertiary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "CLOUD PC",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                color = SteamCyan,
                                maxLines = 1
                            )
                            Text(
                                text = "Desktop & apps",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Full-Width CUSTOM ROM Launcher Card (iPhone 15/16 Pro Max + Samsung S23/S26 Ultra)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenCustomRom)
                    .testTag("open_custom_rom_card"),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF141126),
                border = BorderStroke(
                    1.2.dp,
                    Brush.horizontalGradient(listOf(Color(0xFFE09F67), Color(0xFF8B5CF6)))
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF231712), Color(0xFF18142C), Color(0xFF0E162B))
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(listOf(Color(0xFFE09F67), Color(0xFF8B5CF6)))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = "Custom ROM Studio",
                            tint = Color.White,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "CUSTOM ROM • iPhone 15/16 & Samsung S26/S23",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFFF5CCA0),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Control Menu, AssistiveTouch, Edge Panel & Cloud Games",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFC4B5FD),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFF8B5CF6)
                    ) {
                        Text(
                            text = "BOOT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Dedicated Separate Product Option: iPhone 16 Cloud OS (AOSP + CameraX + Redroid)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenIphone16CloudOs)
                    .testTag("open_iphone_16_cloud_os_card"),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF0A1424),
                border = BorderStroke(
                    1.3.dp,
                    Brush.horizontalGradient(listOf(Color(0xFF0A84FF), Color(0xFF30D158)))
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF091A34), Color(0xFF0C1829), Color(0xFF0A2118))
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(listOf(Color(0xFF0A84FF), Color(0xFF30D158)))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneIphone,
                            contentDescription = "iPhone 16 Cloud OS",
                            tint = Color.White,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "iPhone 15 / 16 / 18 Custom ROM",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFFE0F2FE),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Real Apps, Play Store, Live Wi-Fi Control Panel & About Phone Specs",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF93C5FD),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFF0A84FF)
                    ) {
                        Text(
                            text = "LAUNCH",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Dedicated New Option: iPhone 18 Cloud VM (Custom ROM Bootloader + Boot Logo + Setup Wizard)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenIphone18CloudVm)
                    .testTag("open_iphone_18_cloud_vm_card"),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF080A12),
                border = BorderStroke(
                    1.4.dp,
                    Brush.horizontalGradient(listOf(Color(0xFFFFFFFF).copy(alpha = 0.72f), Color(0xFF6366F1), Color(0xFF38BDF8)))
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF141826), Color(0xFF0B0E18), Color(0xFF14112A))
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(listOf(Color(0xFF1E293B), Color(0xFF4F46E5)))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneIphone,
                            contentDescription = "iPhone 18 Cloud VM",
                            tint = Color.White,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "iPhone 18 Pro Custom ROM VM",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Boot Logo + Hello Wizard • iPhone 18 About Phone, Play Store & Real Apps",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFA5B4FC),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFF4F46E5)
                    ) {
                        Text(
                            text = "BOOT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Full-Width GameHub Virtual Desktop Launcher Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenGameHubDesktop)
                    .testTag("open_gamehub_desktop_card"),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF1D1130),
                border = BorderStroke(1.2.dp, Color(0xFFC084FC).copy(alpha = 0.72f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF2B1348), Color(0xFF1A1033), Color(0xFF101936))
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(74.dp)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                    ) {
                        PlayVerseArtworkImage(
                            drawableRes = R.drawable.img_gamehub_wallpaper_1798420143464,
                            contentDescription = "GameHub Virtual Desktop preview",
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF2B1348).copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SportsEsports,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "GAMEHUB DESKTOP",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                            color = Color(0xFFE9D5FF),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Virtual Desktop • Browser, Apps & Gamepad",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFC4B5FD),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFFA855F7)
                    ) {
                        Text(
                            text = "OPEN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Full-Width GameHub Cloud Gaming Launcher Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenNewCloudGaming)
                    .testTag("open_new_cloud_gaming_card"),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF0A211C),
                border = BorderStroke(1.2.dp, Color(0xFF22C55E).copy(alpha = 0.78f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF0D2E25), Color(0xFF0E2334), Color(0xFF101936))
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(74.dp)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                    ) {
                        PlayVerseArtworkImage(
                            drawableRes = R.drawable.img_hero_coastal_heist,
                            imageUrl = "https://cdn.cloudflare.steamstatic.com/steam/apps/271590/header.jpg",
                            contentDescription = "GameHub Cloud Gaming preview",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "GameHub Cloud Gaming",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFFDCFCE7),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "PIN Vault • OpenNOW, 3A云游 & Real Games",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF86EFAC),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFF16A34A)
                    ) {
                        Text(
                            text = "PLAY",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Side-by-Side Real Cloud Clients: 3A Cloud Gaming (3A云游) & OpenNOW
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenThreeACloud)
                        .testTag("open_three_a_cloud_card"),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0E1707),
                    border = BorderStroke(1.2.dp, Color(0xFFB5F22B).copy(alpha = 0.78f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFB5F22B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "3A",
                                color = Color(0xFF0A1403),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Column {
                            Text(
                                text = "3A云游",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFFB5F22B),
                                maxLines = 1
                            )
                            Text(
                                text = "Your WeChat Login",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD9F99D),
                                maxLines = 1
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenOpenNow)
                        .testTag("open_opennow_card"),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF071E18),
                    border = BorderStroke(1.2.dp, Color(0xFF4ADE80).copy(alpha = 0.78f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF22C55E)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "OpenNOW",
                                tint = Color(0xFF052E16),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "NVIDIA / OPENNOW",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFF86EFAC),
                                maxLines = 1
                            )
                            Text(
                                text = "Your Own Account",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFBBF7D0),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // New Option: Real Windows 10/11 NVIDIA Gaming PC Host (NVENC + Sunshine + Moonlight + RDP)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenNvidiaPcHost)
                    .testTag("open_nvidia_pc_host_card"),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF0A1410),
                border = BorderStroke(1.2.dp, Color(0xFF76B900).copy(alpha = 0.85f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF76B900)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Computer,
                            contentDescription = "NVIDIA Gaming PC Host",
                            tint = Color(0xFF081006),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "NVIDIA GAMING PC HOST",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFF9EE02C),
                                maxLines = 1
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF76B900).copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = "NEW",
                                    color = Color(0xFFBEF264),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = when (hostStatus) {
                                is HostStatusState.Online -> "Online • ${hostStatus.latencyMs}ms • Real Windows NVENC"
                                else -> "Real Windows 10/11 PC • Sunshine, Moonlight, Tailscale & RDP"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD9F99D),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Open NVIDIA Gaming PC Host",
                        tint = Color(0xFF76B900),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Independent REAL CLOUD PC Option (Blue/Purple Gaming Design)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenRealCloudPc)
                    .testTag("open_real_cloud_pc_card"),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF0E0E24),
                border = BorderStroke(
                    1.2.dp,
                    Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF8B5CF6)))
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF8B5CF6)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Computer,
                            contentDescription = "Real Cloud PC",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "CLOUD PC",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFF93C5FD),
                            maxLines = 1
                        )
                        Text(
                            text = "Windows Desktop • Apps, Coding, Media, Gaming & Steam",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFC4B5FD),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Open Real Cloud PC",
                        tint = Color(0xFFC4B5FD),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Dedicated Real Winlator (.EXE & GTA V Container Studio) Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenWinlator)
                    .testTag("open_winlator_studio_card"),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF0A1B16),
                border = BorderStroke(
                    1.3.dp,
                    Brush.horizontalGradient(listOf(Color(0xFF22C55E), Color(0xFF38BDF8)))
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF0C261D), Color(0xFF0E1D2F), Color(0xFF10192D))
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(listOf(Color(0xFF16A34A), Color(0xFF0EA5E9)))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = "Real Winlator Studio",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "WINLATOR • REAL .EXE & GTA V",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFF86EFAC),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Pick GTA5.exe, Box64 + DXVK Container & Cloud GTA V",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFBAE6FD),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFF16A34A)
                    ) {
                        Text(
                            text = "RUN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Categories Chip Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Categories",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(GameCategory.entries) { category ->
                        val selected = category == selectedCategory
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(category) },
                            label = {
                                Text(
                                    text = category.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("cat_chip_${category.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Upcoming & New Spotlight (ANANTA Coming Soon, NTE Available, GTA VI Coming Soon)
        if (upcomingAndNewReleases.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Coming Soon & Available",
                    subtitle = "ANANTA • NTE • GTA VI"
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(upcomingAndNewReleases, key = { "new_${it.id}" }) { game ->
                        GamePosterCard(
                            game = game,
                            onClick = { onGameClick(game) },
                            onToggleFavorite = { onToggleFavorite(game) },
                            cardWidth = 224.dp
                        )
                    }
                }
            }
        }

        // GeForce NOW Free-to-Play Showcase Rail
        if (geforceFreeGames.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "GeForce NOW Free Games",
                    subtitle = "${geforceFreeGames.size} free cloud titles"
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(geforceFreeGames, key = { "gfn_${it.id}" }) { game ->
                        GamePosterCard(
                            game = game,
                            onClick = { onGameClick(game) },
                            onToggleFavorite = { onToggleFavorite(game) },
                            cardWidth = 204.dp
                        )
                    }
                }
            }
        }

        // Ubisoft Cloud & GeForce NOW Rail
        if (ubisoftGames.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Ubisoft on GeForce NOW",
                    subtitle = "${ubisoftGames.size} Ubisoft titles"
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(ubisoftGames, key = { "ubi_${it.id}" }) { game ->
                        GamePosterCard(
                            game = game,
                            onClick = { onGameClick(game) },
                            onToggleFavorite = { onToggleFavorite(game) },
                            cardWidth = 204.dp
                        )
                    }
                }
            }
        }

        // Additional GeForce NOW Cloud Releases
        if (gfnCloudGames.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "GeForce NOW Cloud Hits",
                    subtitle = "${gfnCloudGames.size} RTX cloud games"
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(gfnCloudGames, key = { "gfnc_${it.id}" }) { game ->
                        GamePosterCard(
                            game = game,
                            onClick = { onGameClick(game) },
                            onToggleFavorite = { onToggleFavorite(game) },
                            cardWidth = 204.dp
                        )
                    }
                }
            }
        }

        // Blockbuster Showcase (Forza Horizon 5, Red Dead Redemption 2, Cyberpunk 2077)
        if (showcaseGames.isNotEmpty() && selectedCategory == GameCategory.ALL && searchQuery.isBlank()) {
            item {
                SectionHeader(
                    title = "Featured Blockbusters",
                    subtitle = "Steam Play & Cloud Streaming"
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(showcaseGames, key = { it.id }) { game ->
                        GamePosterCard(
                            game = game,
                            onClick = { onGameClick(game) },
                            onToggleFavorite = { onToggleFavorite(game) },
                            cardWidth = 236.dp
                        )
                    }
                }
            }
        }

        // Filtered / Popular PC Games
        if (pcPopular.isNotEmpty()) {
            item {
                SectionHeader(
                    title = if (selectedCategory == GameCategory.ALL && searchQuery.isBlank()) "Popular PC Games" else "Matching PC Games",
                    subtitle = "${pcPopular.size} titles • Dual launch modes"
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(pcPopular, key = { "pc_${it.id}" }) { game ->
                        GamePosterCard(
                            game = game,
                            onClick = { onGameClick(game) },
                            onToggleFavorite = { onToggleFavorite(game) },
                            cardWidth = 204.dp
                        )
                    }
                }
            }
        }

        // Mobile / Android Games Rail
        if (androidGames.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Android & Cross-Play",
                    subtitle = "Touch & controller optimized"
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(androidGames, key = { "and_${it.id}" }) { game ->
                        GamePosterCard(
                            game = game,
                            onClick = { onGameClick(game) },
                            onToggleFavorite = { onToggleFavorite(game) },
                            cardWidth = 204.dp
                        )
                    }
                }
            }
        }

        // Empty search state
        if (filteredGames.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Text("No games match your filter", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Try switching to All categories or clearing the search bar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedHeroBanner(
    game: GameEntity,
    onPlayClick: () -> Unit,
    onDetailsClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10.5f)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onDetailsClick)
            .testTag("featured_hero_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            PlayVerseArtworkImage(
                drawableRes = game.drawableRes,
                imageUrl = game.steamCoverUrl,
                contentDescription = game.title,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.15f),
                                Color.Black.copy(alpha = 0.45f),
                                MaterialTheme.colorScheme.background.copy(alpha = 0.96f)
                            )
                        )
                    )
            )
            // Top tags + favorite
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = "FEATURED",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Black.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "4K • 60 FPS",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("hero_fav_btn")
                ) {
                    Icon(
                        imageVector = if (game.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Toggle favorite",
                        tint = if (game.isFavorite) MaterialTheme.colorScheme.primary else Color.White
                    )
                }
            }

            // Bottom title + dual action buttons
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = game.title.uppercase(),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${game.subtitle}  •  Steam Play & Cloud Streaming",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onPlayClick,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("hero_play_btn")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PLAY NOW", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onDetailsClick,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier.testTag("hero_details_btn")
                    ) {
                        Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("DETAILS", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
