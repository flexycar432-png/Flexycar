package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Sync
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameEntity
import com.example.data.model.SteamConnectionState
import com.example.ui.components.GamePosterCard
import com.example.ui.components.PlayVerseArtworkImage
import com.example.ui.components.SteamSetupDialog
import com.example.ui.theme.SteamCyan

private enum class LibraryQuickFilter(val label: String) {
    ALL("All"),
    GFN_FREE("GeForce NOW Free"),
    GFN_ALL("GeForce NOW"),
    UBISOFT("Ubisoft"),
    COMING_SOON("Coming Soon"),
    FAVORITES("Favorites"),
    RECENT("Recently Played"),
    STEAM("Steam Library")
}

@Composable
fun LibraryScreen(
    allGames: List<GameEntity>,
    steamState: SteamConnectionState,
    initialSteamId: String,
    initialSteamKey: String,
    onGameClick: (GameEntity) -> Unit,
    onToggleFavorite: (GameEntity) -> Unit,
    onConnectSteam: (steamId: String, apiKey: String) -> Unit,
    onDisconnectSteam: () -> Unit,
    onSyncSteam: () -> Unit,
    onExploreHome: () -> Unit,
    onPlayOnGeForceNow: (GameEntity) -> Unit = onGameClick,
    modifier: Modifier = Modifier
) {
    var platformTab by remember { mutableIntStateOf(0) } // 0=All, 1=PC, 2=Android
    var quickFilter by remember { mutableStateOf(LibraryQuickFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var showSteamDialog by remember { mutableStateOf(false) }

    if (showSteamDialog) {
        SteamSetupDialog(
            initialSteamId = initialSteamId,
            initialApiKey = initialSteamKey,
            isConnected = steamState is SteamConnectionState.Connected,
            onDismiss = { showSteamDialog = false },
            onConnect = onConnectSteam,
            onDisconnect = onDisconnectSteam
        )
    }

    val recentlyPlayed = remember(allGames) {
        allGames.filter { it.lastPlayedTimestamp > 0L }.sortedByDescending { it.lastPlayedTimestamp }
    }
    val favoriteGames = remember(allGames) {
        allGames.filter { it.isFavorite }
    }
    val spotlightIds = remember {
        listOf(
            "gfn_fortnite",
            "steam_apex",
            "upcoming_gta_vi",
            "ubi_crew_motorfest",
            "upcoming_ananta",
            "nte_neverness_to_everness"
        )
    }
    val spotlightGames = remember(allGames) {
        spotlightIds.mapNotNull { id -> allGames.firstOrNull { it.id == id } }
    }

    val filtered = remember(allGames, platformTab, quickFilter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        allGames.filter { game ->
            val matchPlatform = when (platformTab) {
                1 -> game.platform == "PC" || game.platform == "BOTH"
                2 -> game.platform == "ANDROID" || game.platform == "BOTH"
                else -> true
            }
            val matchQuick = when (quickFilter) {
                LibraryQuickFilter.ALL -> true
                LibraryQuickFilter.GFN_FREE -> game.isGeForceNowFree
                LibraryQuickFilter.GFN_ALL -> game.isGeForceNowSupported
                LibraryQuickFilter.UBISOFT -> game.isUbisoftGame
                LibraryQuickFilter.COMING_SOON -> game.isComingSoon || game.isAvailableBadge
                LibraryQuickFilter.FAVORITES -> game.isFavorite
                LibraryQuickFilter.RECENT -> game.lastPlayedTimestamp > 0L
                LibraryQuickFilter.STEAM -> game.isSteamOwned || game.steamAppId != null
            }
            val matchQuery = q.isEmpty() ||
                game.title.lowercase().contains(q) ||
                game.subtitle.lowercase().contains(q)
            matchPlatform && matchQuick && matchQuery
        }.let { list ->
            if (quickFilter == LibraryQuickFilter.RECENT) list.sortedByDescending { it.lastPlayedTimestamp } else list
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("MY LIBRARY", style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold))
                    Text(
                        "${allGames.size} games • ${favoriteGames.size} favorites • ${recentlyPlayed.size} played",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = {
                        if (steamState is SteamConnectionState.Connected) onSyncSteam() else showSteamDialog = true
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SteamCyan),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("library_steam_sync_btn")
                ) {
                    Icon(Icons.Rounded.Sync, contentDescription = null, tint = SteamCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (steamState is SteamConnectionState.Connected) "SYNC" else "STEAM",
                        color = SteamCyan,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp)
                    )
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Filter library by title or genre...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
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
                modifier = Modifier.fillMaxWidth().testTag("library_search_input")
            )
        }

        // Platform Segmented Switcher (All | PC Games | Android Games)
        item {
            val labels = listOf("All", "PC Games", "Android")
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                labels.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = platformTab == index,
                        onClick = { platformTab = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = labels.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = MaterialTheme.colorScheme.primary,
                            activeContentColor = MaterialTheme.colorScheme.onPrimary,
                            inactiveContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            activeBorderColor = MaterialTheme.colorScheme.primary,
                            inactiveBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.testTag("lib_tab_${index}")
                    ) {
                        Text(label, style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
                    }
                }
            }
        }

        // Quick Filters (Favorites, Recently Played, Steam Library)
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LibraryQuickFilter.entries) { filter ->
                    val selected = filter == quickFilter
                    FilterChip(
                        selected = selected,
                        onClick = { quickFilter = filter },
                        label = {
                            Text(filter.label, style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("lib_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        // Recently Played Highlight Rail
        if (recentlyPlayed.isNotEmpty() && quickFilter == LibraryQuickFilter.ALL && searchQuery.isBlank()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text("Recently Played", style = MaterialTheme.typography.titleMedium)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(recentlyPlayed.take(6), key = { "rec_${it.id}" }) { game ->
                            GamePosterCard(
                                game = game,
                                onClick = { onGameClick(game) },
                                onToggleFavorite = { onToggleFavorite(game) },
                                cardWidth = 196.dp
                            )
                        }
                    }
                }
            }
        }

        // Featured Spotlight 2-Column Grid (Fortnite, Apex Legends, GTA VI, The Crew Motorfest, ANANTA, NTE)
        if (spotlightGames.isNotEmpty() && platformTab == 0 && quickFilter == LibraryQuickFilter.ALL && searchQuery.isBlank()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Featured & Upcoming",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "GTA VI • ANANTA • NTE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    spotlightGames.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { game ->
                                LibrarySpotlightCard(
                                    game = game,
                                    onClick = { onGameClick(game) },
                                    onPlay = {
                                        if (game.isComingSoon) onGameClick(game) else onPlayOnGeForceNow(game)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Main Library List
        if (filtered.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = when (quickFilter) {
                                LibraryQuickFilter.FAVORITES -> "No favorites saved yet"
                                LibraryQuickFilter.RECENT -> "No games played yet"
                                else -> "No matching games found"
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = when (quickFilter) {
                                LibraryQuickFilter.FAVORITES -> "Tap the heart icon on any game card to pin it here."
                                LibraryQuickFilter.RECENT -> "Start a game via Steam Play, Cloud Streaming, or Demo Mode to build your history."
                                else -> "Try changing your platform tab or search keywords."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onExploreHome,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
                        ) {
                            Text("Explore Games")
                        }
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { game ->
                LibraryRowCard(
                    game = game,
                    onClick = { onGameClick(game) },
                    onPlayGeForceNow = { onPlayOnGeForceNow(game) },
                    onToggleFavorite = { onToggleFavorite(game) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun LibraryRowCard(
    game: GameEntity,
    onClick: () -> Unit,
    onPlayGeForceNow: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("lib_item_${game.id}"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(104.dp)
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                PlayVerseArtworkImage(
                    drawableRes = game.drawableRes,
                    imageUrl = game.steamCoverUrl,
                    contentDescription = game.title,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = game.categoryEnum.label + " • " + game.platformEnum.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    val statusColor = if (game.isComingSoon) Color(0xFFFFB300) else Color(0xFF00E676)
                    val statusLabel = if (game.isComingSoon) "Coming Soon" else "Available"
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = statusColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    when {
                        game.isGeForceNowFree -> {
                            Text(
                                text = "GFN FREE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 10.sp),
                                color = Color(0xFF76B900)
                            )
                        }
                        game.isUbisoftGame -> {
                            Text(
                                text = "UBISOFT",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 10.sp),
                                color = Color(0xFF7C8CFF)
                            )
                        }
                        game.isGeForceNowSupported -> {
                            Text(
                                text = "GFN",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 10.sp),
                                color = Color(0xFF76B900)
                            )
                        }
                        game.isSteamOwned -> {
                            Text(
                                text = "STEAM",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                color = SteamCyan
                            )
                        }
                    }
                    if (game.playtimeMinutes > 0) {
                        Text(
                            text = "${game.playtimeMinutes}m",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (game.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Toggle favorite",
                    tint = if (game.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { if (game.isComingSoon) onClick() else onPlayGeForceNow() }) {
                val actionColor = if (game.isComingSoon) Color(0xFFFFB300) else Color(0xFF76B900)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = actionColor.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, actionColor.copy(alpha = 0.5f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = if (game.isComingSoon) "View upcoming details" else "Play Now on GeForce NOW",
                        tint = actionColor,
                        modifier = Modifier.padding(6.dp).size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LibrarySpotlightCard(
    game: GameEntity,
    onClick: () -> Unit,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColor = if (game.isComingSoon) Color(0xFFFFB300) else Color(0xFF00E676)
    val statusLabel = if (game.isComingSoon) "Coming Soon" else "Available"
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("lib_spotlight_${game.id}"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            ) {
                PlayVerseArtworkImage(
                    drawableRes = game.drawableRes,
                    imageUrl = game.steamCoverUrl,
                    contentDescription = game.title,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = statusColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .fillMaxWidth()
                        .clickable(onClick = onPlay),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = if (game.isComingSoon) "Upcoming Game" else "Play Now",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (game.isComingSoon) Color(0xFFFFB300) else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
