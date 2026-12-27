package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.R

enum class GameCategory(val label: String) {
    ALL("All"),
    RACING("Racing"),
    ACTION("Action"),
    SPORTS("Sports"),
    ADVENTURE("Adventure"),
    OPEN_WORLD("Open World")
}

enum class GamePlatform(val label: String) {
    PC("PC"),
    ANDROID("Android"),
    BOTH("PC & Android")
}

enum class GamingMode(val label: String) {
    STEAM_PLAY("Steam Play"),
    CLOUD_STREAMING("Cloud Streaming"),
    ANDROID_NATIVE("Android Game"),
    DEMO_PREVIEW("Demo Mode")
}

enum class StreamQuality(
    val label: String,
    val resolution: String,
    val defaultBitrateMbps: Int,
    val minBandwidthMbps: Int,
    val requiresPremium: Boolean
) {
    HD_720("720p", "1280×720", 12, 10, false),
    FHD_1080("1080p", "1920×1080", 25, 20, false),
    UHD_4K("4K", "3840×2160", 50, 45, true)
}

enum class MembershipTier(val label: String, val monthlyPrice: String) {
    FREE("Free", "$0 / mo"),
    PREMIUM("Premium", "$9.99 / mo"),
    ULTRA("Ultra 4K", "$19.99 / mo")
}

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val platform: String,
    val artworkKey: String,
    val description: String,
    val rating: Float,
    val releaseYear: Int,
    val publisher: String,
    val recommendedSpec: String,
    val supportedDevices: String,
    val steamAppId: Int?,
    val androidPackage: String?,
    val sunshineAppName: String?,
    val isFeatured: Boolean = false,
    val isPopular: Boolean = false,
    val isFavorite: Boolean = false,
    val isSteamOwned: Boolean = false,
    val playtimeMinutes: Int = 0,
    val lastPlayedTimestamp: Long = 0L,
    val badgeText: String = "",
    val accentHex: Long = 0xFF76FF03
) {
    val categoryEnum: GameCategory
        get() = runCatching { GameCategory.valueOf(category) }.getOrDefault(GameCategory.OPEN_WORLD)

    val platformEnum: GamePlatform
        get() = runCatching { GamePlatform.valueOf(platform) }.getOrDefault(GamePlatform.PC)

    val deviceList: List<String>
        get() = supportedDevices.split("|").filter { it.isNotBlank() }

    val steamCoverUrl: String?
        get() = steamAppId?.let { "https://cdn.cloudflare.steamstatic.com/steam/apps/$it/header.jpg" }
            ?: when (id) {
                "minecraft_java_bedrock" -> "https://cdn.cloudflare.steamstatic.com/steam/apps/1672970/header.jpg"
                else -> null
            }

    val drawableRes: Int
        get() = when (artworkKey) {
            "coastal_heist" -> R.drawable.img_hero_coastal_heist
            "horizon_race" -> R.drawable.img_card_horizon_race
            "western_frontier" -> R.drawable.img_card_western_frontier
            "cyber_night" -> R.drawable.img_card_cyber_night
            else -> R.drawable.img_card_cyber_night
        }
}

@Entity(tableName = "session_history")
data class SessionHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameId: String,
    val gameTitle: String,
    val mode: String,
    val qualityLabel: String,
    val timestamp: Long,
    val durationSeconds: Int,
    val isDemo: Boolean
)

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timeAgo: String,
    val isHighlight: Boolean = false
)

sealed interface SteamConnectionState {
    data object Disconnected : SteamConnectionState
    data object Syncing : SteamConnectionState
    data class Connected(
        val personaName: String,
        val steamId: String,
        val avatarUrl: String,
        val ownedCount: Int,
        val compatibleCount: Int
    ) : SteamConnectionState
    data class Error(val message: String) : SteamConnectionState
}

sealed interface HostStatusState {
    data object DemoOnly : HostStatusState
    data object Checking : HostStatusState
    data class Online(
        val hostName: String,
        val latencyMs: Long,
        val details: String
    ) : HostStatusState
    data class Offline(val reason: String) : HostStatusState
}

data class NetworkTestMetrics(
    val pingMs: Long,
    val jitterMs: Long,
    val downloadMbps: Float,
    val recommendedQuality: StreamQuality,
    val verdict: String,
    val testedAtMillis: Long
)

sealed interface NetworkTestState {
    data object Idle : NetworkTestState
    data class Running(val progress: Float, val phase: String) : NetworkTestState
    data class Completed(val metrics: NetworkTestMetrics) : NetworkTestState
    data class Failed(val reason: String) : NetworkTestState
}

data class ConnectedInputDevices(
    val gamepadNames: List<String> = emptyList(),
    val keyboardNames: List<String> = emptyList(),
    val mouseNames: List<String> = emptyList()
) {
    val hasGamepad: Boolean get() = gamepadNames.isNotEmpty()
    val hasKeyboard: Boolean get() = keyboardNames.isNotEmpty()
    val hasMouse: Boolean get() = mouseNames.isNotEmpty()
}

data class UserPreferences(
    val username: String = "ApexPlayer",
    val gamerTag: String = "#PV2049",
    val avatarUri: String = "",
    val hasSignedIn: Boolean = false,
    val authProvider: String = "",
    val steamId64: String = "",
    val steamApiKey: String = "",
    val cloudHostUrl: String = "",
    val cloudHostName: String = "",
    val cloudHostUuid: String = "",
    val demoModeEnabled: Boolean = true,
    val selectedTier: MembershipTier = MembershipTier.FREE,
    val defaultQuality: StreamQuality = StreamQuality.FHD_1080,
    val targetFps: Int = 60,
    val bitrateMbps: Int = 25,
    val touchControlOpacity: Float = 0.85f,
    val vibrationEnabled: Boolean = true
)

object SeedCatalog {
    val notifications = listOf(
        NotificationItem(
            id = "n1",
            title = "Steam Play Ready",
            message = "Connect your SteamID64 & Web API key in Profile to sync your owned library.",
            timeAgo = "Just now",
            isHighlight = true
        ),
        NotificationItem(
            id = "n2",
            title = "Open-Source Cloud Host",
            message = "Pair a Sunshine + Moonlight host URL for real remote GPU streaming.",
            timeAgo = "2h ago"
        ),
        NotificationItem(
            id = "n3",
            title = "Controller Support Active",
            message = "Play Verse detects Bluetooth/USB gamepads, keyboard & mouse in Demo Mode.",
            timeAgo = "Today"
        )
    )

    val games: List<GameEntity> = listOf(
        GameEntity(
            id = "minecraft_java_bedrock",
            title = "Minecraft",
            subtitle = "Block Sandbox & Survival",
            category = GameCategory.OPEN_WORLD.name,
            platform = GamePlatform.BOTH.name,
            artworkKey = "western_frontier",
            description = "Explore infinite worlds and build everything from the simplest of homes to the grandest of castles. Play in creative mode with unlimited resources or mine deep into the world in survival mode, crafting weapons and armor to fend off dangerous mobs. Stream via Steam/PC or launch natively.",
            rating = 4.9f,
            releaseYear = 2011,
            publisher = "Mojang Studios",
            recommendedSpec = "1080p 60FPS • 20 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse|Touch Controls|Phone & Tablet",
            steamAppId = null,
            androidPackage = "com.mojang.minecraftpe",
            sunshineAppName = "Minecraft",
            isFeatured = true,
            isPopular = true,
            badgeText = "FEATURED",
            accentHex = 0xFF00E676
        ),
        GameEntity(
            id = "gta_v",
            title = "Grand Theft Auto V",
            subtitle = "Los Santos • Open World Action",
            category = GameCategory.OPEN_WORLD.name,
            platform = GamePlatform.PC.name,
            artworkKey = "coastal_heist",
            description = "Explore the sprawling coastal metropolis of Los Santos and Blaine County in high-speed heists, stunt races, and seamless open-world action. Launch via your own Steam Play host or compatible cloud GPU server.",
            rating = 4.9f,
            releaseYear = 2015,
            publisher = "Rockstar Games",
            recommendedSpec = "1080p 60FPS • 25 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse|Touch Controls|Phone & Tablet",
            steamAppId = 271590,
            androidPackage = null,
            sunshineAppName = "Grand Theft Auto V",
            isFeatured = true,
            isPopular = true,
            badgeText = "FEATURED",
            accentHex = 0xFF76FF03
        ),
        GameEntity(
            id = "forza_horizon_5",
            title = "Forza Horizon 5",
            subtitle = "Open World Supercar Racing",
            category = GameCategory.RACING.name,
            platform = GamePlatform.PC.name,
            artworkKey = "horizon_race",
            description = "Tear across sun-drenched canyons, coastal highways, and dynamic storm-lit roads in hundreds of meticulously detailed hypercars. Built for ultra-responsive 60–120 FPS streaming with controller triggers.",
            rating = 4.8f,
            releaseYear = 2021,
            publisher = "Xbox Game Studios",
            recommendedSpec = "1080p–4K 60FPS • 35 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse|Touch Controls|Tablet",
            steamAppId = 1551360,
            androidPackage = null,
            sunshineAppName = "Forza Horizon 5",
            isFeatured = false,
            isPopular = true,
            badgeText = "4K HDR",
            accentHex = 0xFF00E676
        ),
        GameEntity(
            id = "rdr2",
            title = "Red Dead Redemption 2",
            subtitle = "Frontier Epic Adventure",
            category = GameCategory.ADVENTURE.name,
            platform = GamePlatform.PC.name,
            artworkKey = "western_frontier",
            description = "Ride across a vast, atmospheric frontier of mist-filled valleys, rugged canyons, and crackling outlaw camps. Experience cinematic storytelling and rich open-world immersion via remote streaming.",
            rating = 4.9f,
            releaseYear = 2019,
            publisher = "Rockstar Games",
            recommendedSpec = "1080p 60FPS • 30 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse|Touch Controls|Phone & Tablet",
            steamAppId = 1174180,
            androidPackage = null,
            sunshineAppName = "Red Dead Redemption 2",
            isFeatured = false,
            isPopular = true,
            badgeText = "POPULAR",
            accentHex = 0xFFFFB300
        ),
        GameEntity(
            id = "cyberpunk_2077",
            title = "Cyberpunk 2077",
            subtitle = "Neon Metropolis Action RPG",
            category = GameCategory.ACTION.name,
            platform = GamePlatform.PC.name,
            artworkKey = "cyber_night",
            description = "Step into a rain-slicked, neon-soaked futuristic skyline filled with cybernetic upgrades, high-stakes mercenary gigs, and ray-traced street reflections. Ideal showcase for high-bitrate cloud streaming.",
            rating = 4.7f,
            releaseYear = 2020,
            publisher = "CD PROJEKT RED",
            recommendedSpec = "4K Ray Tracing • 50 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse|Touch Controls|Phone & Tablet",
            steamAppId = 1091500,
            androidPackage = null,
            sunshineAppName = "Cyberpunk 2077",
            isFeatured = false,
            isPopular = true,
            badgeText = "RTX READY",
            accentHex = 0xFF29B6F6
        ),
        GameEntity(
            id = "apex_rivals_pc",
            title = "Velocity Drift GT",
            subtitle = "Street Circuit Racing • PC",
            category = GameCategory.RACING.name,
            platform = GamePlatform.PC.name,
            artworkKey = "horizon_race",
            description = "High-tempo midnight drift championships and tuner duels across canyon switchbacks. Configured for ultra-low-latency Bluetooth gamepads and virtual throttle touch layouts.",
            rating = 4.5f,
            releaseYear = 2024,
            publisher = "Play Verse Showcase",
            recommendedSpec = "1080p 120FPS • 25 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse|Touch Controls",
            steamAppId = null,
            androidPackage = null,
            sunshineAppName = "Velocity Drift GT",
            isPopular = true,
            badgeText = "120 FPS",
            accentHex = 0xFF76FF03
        ),
        GameEntity(
            id = "fc_arena_sports",
            title = "Pro Striker Arena",
            subtitle = "Next-Gen Football & Sports",
            category = GameCategory.SPORTS.name,
            platform = GamePlatform.BOTH.name,
            artworkKey = "coastal_heist",
            description = "Fast-paced 11v11 stadium matches and street-ball tournaments with responsive analog dribbling, local co-op controller support, and crisp 60 FPS remote playback.",
            rating = 4.6f,
            releaseYear = 2025,
            publisher = "EA / Play Verse Profile",
            recommendedSpec = "1080p 60FPS • 18 Mbps",
            supportedDevices = "Controller|Touch Controls|Phone & Tablet",
            steamAppId = 2669320,
            androidPackage = "com.ea.gp.fifamobile",
            sunshineAppName = "Pro Striker Arena",
            isPopular = true,
            badgeText = "CROSS-PLAY",
            accentHex = 0xFF00E676
        ),
        GameEntity(
            id = "asphalt_unite_android",
            title = "Asphalt Legends Unite",
            subtitle = "Native Android Arcade Racing",
            category = GameCategory.RACING.name,
            platform = GamePlatform.ANDROID.name,
            artworkKey = "horizon_race",
            description = "High-octane arcade racing built natively for Android 10+ devices. Launches directly on-device if installed, or jumps straight to its Google Play listing.",
            rating = 4.6f,
            releaseYear = 2024,
            publisher = "Gameloft",
            recommendedSpec = "Native Android • 60 FPS",
            supportedDevices = "Touch Controls|Controller|Phone & Tablet",
            steamAppId = 1815780,
            androidPackage = "com.gameloft.android.ANMP.GloftA9HM",
            sunshineAppName = null,
            isPopular = true,
            badgeText = "ANDROID",
            accentHex = 0xFF29B6F6
        ),
        GameEntity(
            id = "codm_android",
            title = "Call of Duty: Mobile",
            subtitle = "Native Android Tactical Shooter",
            category = GameCategory.ACTION.name,
            platform = GamePlatform.ANDROID.name,
            artworkKey = "cyber_night",
            description = "Competitive multiplayer and battle royale optimized for Android touch aiming, gyroscope, and paired Xbox/PlayStation controllers.",
            rating = 4.7f,
            releaseYear = 2025,
            publisher = "Activision",
            recommendedSpec = "Native Android • 60–120 FPS",
            supportedDevices = "Touch Controls|Controller|Phone & Tablet",
            steamAppId = null,
            androidPackage = "com.activision.callofduty.shooter",
            sunshineAppName = null,
            isPopular = true,
            badgeText = "ANDROID",
            accentHex = 0xFF76FF03
        ),
        GameEntity(
            id = "steam_cs2",
            title = "Counter-Strike 2",
            subtitle = "Competitive Tactical FPS",
            category = GameCategory.ACTION.name,
            platform = GamePlatform.PC.name,
            artworkKey = "cyber_night",
            description = "The premier competitive 5v5 tactical shooter powered by Source 2. Launch via Steam Link or your remote Windows gaming PC.",
            rating = 4.7f,
            releaseYear = 2023,
            publisher = "Valve",
            recommendedSpec = "1080p 120FPS • 25 Mbps",
            supportedDevices = "Keyboard & Mouse|Controller",
            steamAppId = 730,
            androidPackage = null,
            sunshineAppName = "Counter-Strike 2",
            isPopular = true,
            badgeText = "FREE STEAM",
            accentHex = 0xFFFFB300
        ),
        GameEntity(
            id = "steam_elden_ring",
            title = "Elden Ring",
            subtitle = "Open World Action RPG",
            category = GameCategory.ADVENTURE.name,
            platform = GamePlatform.PC.name,
            artworkKey = "western_frontier",
            description = "Journey through the Lands Between in FromSoftware's acclaimed dark fantasy epic with full Xbox/PlayStation controller support.",
            rating = 4.9f,
            releaseYear = 2022,
            publisher = "FromSoftware",
            recommendedSpec = "1080p 60FPS • 30 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse",
            steamAppId = 1245620,
            androidPackage = null,
            sunshineAppName = "ELDEN RING",
            isPopular = true,
            badgeText = "GOTY",
            accentHex = 0xFFFFB300
        ),
        GameEntity(
            id = "steam_wukong",
            title = "Black Myth: Wukong",
            subtitle = "Mythological Action RPG",
            category = GameCategory.ACTION.name,
            platform = GamePlatform.PC.name,
            artworkKey = "western_frontier",
            description = "Confront legendary foes across breathtaking landscapes rooted in Chinese mythology with stunning Unreal Engine 5 visuals.",
            rating = 4.9f,
            releaseYear = 2024,
            publisher = "Game Science",
            recommendedSpec = "1080p–4K 60FPS • 35 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse",
            steamAppId = 2358720,
            androidPackage = null,
            sunshineAppName = "Black Myth: Wukong",
            isPopular = true,
            badgeText = "TOP RATED",
            accentHex = 0xFFFFB300
        ),
        GameEntity(
            id = "steam_pubg",
            title = "PUBG: BATTLEGROUNDS",
            subtitle = "100-Player Battle Royale",
            category = GameCategory.ACTION.name,
            platform = GamePlatform.PC.name,
            artworkKey = "coastal_heist",
            description = "Drop in, loot, and fight to be the last squad standing on massive tactical PC battlegrounds.",
            rating = 4.5f,
            releaseYear = 2017,
            publisher = "KRAFTON",
            recommendedSpec = "1080p 60FPS • 25 Mbps",
            supportedDevices = "Keyboard & Mouse|Controller",
            steamAppId = 578080,
            androidPackage = null,
            sunshineAppName = "PUBG: BATTLEGROUNDS",
            isPopular = true,
            badgeText = "FREE STEAM",
            accentHex = 0xFFFFB300
        ),
        GameEntity(
            id = "steam_apex",
            title = "Apex Legends",
            subtitle = "Hero Battle Royale Shooter",
            category = GameCategory.ACTION.name,
            platform = GamePlatform.PC.name,
            artworkKey = "cyber_night",
            description = "Fast-paced squad shooter featuring unique Legends, ziplines, and slick movement built for 60–120 FPS play.",
            rating = 4.6f,
            releaseYear = 2020,
            publisher = "Electronic Arts",
            recommendedSpec = "1080p 120FPS • 25 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse",
            steamAppId = 1172470,
            androidPackage = null,
            sunshineAppName = "Apex Legends",
            isPopular = true,
            badgeText = "FREE STEAM",
            accentHex = 0xFF29B6F6
        ),
        GameEntity(
            id = "steam_dota2",
            title = "Dota 2",
            subtitle = "Competitive 5v5 MOBA",
            category = GameCategory.ACTION.name,
            platform = GamePlatform.PC.name,
            artworkKey = "cyber_night",
            description = "Deep strategic 5v5 arena battles with over 120 playable heroes on Steam.",
            rating = 4.7f,
            releaseYear = 2013,
            publisher = "Valve",
            recommendedSpec = "1080p 60FPS • 20 Mbps",
            supportedDevices = "Keyboard & Mouse",
            steamAppId = 570,
            androidPackage = null,
            sunshineAppName = "Dota 2",
            isPopular = true,
            badgeText = "FREE STEAM",
            accentHex = 0xFF29B6F6
        ),
        GameEntity(
            id = "steam_bg3",
            title = "Baldur's Gate 3",
            subtitle = "Epic Party RPG",
            category = GameCategory.ADVENTURE.name,
            platform = GamePlatform.PC.name,
            artworkKey = "western_frontier",
            description = "Gather your party and return to the Forgotten Realms in a sweeping story-driven RPG.",
            rating = 4.9f,
            releaseYear = 2023,
            publisher = "Larian Studios",
            recommendedSpec = "1080p 60FPS • 25 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse",
            steamAppId = 1086940,
            androidPackage = null,
            sunshineAppName = "Baldur's Gate 3",
            isPopular = true,
            badgeText = "STEAM",
            accentHex = 0xFFFFB300
        ),
        GameEntity(
            id = "steam_hogwarts",
            title = "Hogwarts Legacy",
            subtitle = "Open World Wizarding RPG",
            category = GameCategory.OPEN_WORLD.name,
            platform = GamePlatform.PC.name,
            artworkKey = "western_frontier",
            description = "Explore Hogwarts and the surrounding highlands, brew potions, master spells, and fly broomsticks.",
            rating = 4.8f,
            releaseYear = 2023,
            publisher = "Warner Bros. Games",
            recommendedSpec = "1080p 60FPS • 30 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse",
            steamAppId = 990080,
            androidPackage = null,
            sunshineAppName = "Hogwarts Legacy",
            isPopular = true,
            badgeText = "STEAM",
            accentHex = 0xFF29B6F6
        ),
        GameEntity(
            id = "steam_ets2",
            title = "Euro Truck Simulator 2",
            subtitle = "Realistic Highway Trucking",
            category = GameCategory.RACING.name,
            platform = GamePlatform.PC.name,
            artworkKey = "horizon_race",
            description = "Drive iconic trucks across Europe, deliver cargo, and build your own transport company.",
            rating = 4.8f,
            releaseYear = 2012,
            publisher = "SCS Software",
            recommendedSpec = "1080p 60FPS • 20 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse",
            steamAppId = 227300,
            androidPackage = null,
            sunshineAppName = "Euro Truck Simulator 2",
            isPopular = true,
            badgeText = "SIMULATOR",
            accentHex = 0xFF00E676
        ),
        GameEntity(
            id = "steam_palworld",
            title = "Palworld",
            subtitle = "Open World Survival Craft",
            category = GameCategory.OPEN_WORLD.name,
            platform = GamePlatform.PC.name,
            artworkKey = "coastal_heist",
            description = "Catch, battle, build bases, and farm alongside mysterious creatures in a vast multiplayer world.",
            rating = 4.7f,
            releaseYear = 2024,
            publisher = "Pocketpair",
            recommendedSpec = "1080p 60FPS • 25 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse",
            steamAppId = 1623730,
            androidPackage = null,
            sunshineAppName = "Palworld",
            isPopular = true,
            badgeText = "STEAM",
            accentHex = 0xFF29B6F6
        ),
        GameEntity(
            id = "steam_rust",
            title = "Rust",
            subtitle = "Multiplayer Survival",
            category = GameCategory.OPEN_WORLD.name,
            platform = GamePlatform.PC.name,
            artworkKey = "western_frontier",
            description = "Survive the elements, build fortified bases, and team up or raid other players on intense servers.",
            rating = 4.6f,
            releaseYear = 2018,
            publisher = "Facepunch Studios",
            recommendedSpec = "1080p 60FPS • 25 Mbps",
            supportedDevices = "Keyboard & Mouse",
            steamAppId = 252490,
            androidPackage = null,
            sunshineAppName = "Rust",
            isPopular = false,
            badgeText = "STEAM",
            accentHex = 0xFFFFB300
        ),
        GameEntity(
            id = "steam_helldivers2",
            title = "Helldivers 2",
            subtitle = "Co-Op Sci-Fi Shooter",
            category = GameCategory.ACTION.name,
            platform = GamePlatform.PC.name,
            artworkKey = "cyber_night",
            description = "Team up with friends in explosive galactic co-op missions using stratagems and heavy firepower.",
            rating = 4.7f,
            releaseYear = 2024,
            publisher = "Arrowhead Game Studios",
            recommendedSpec = "1080p 60FPS • 30 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse",
            steamAppId = 553850,
            androidPackage = null,
            sunshineAppName = "HELLDIVERS 2",
            isPopular = true,
            badgeText = "STEAM",
            accentHex = 0xFFFFB300
        ),
        GameEntity(
            id = "steam_witcher3",
            title = "The Witcher 3: Wild Hunt",
            subtitle = "Story-Driven Fantasy RPG",
            category = GameCategory.ADVENTURE.name,
            platform = GamePlatform.PC.name,
            artworkKey = "western_frontier",
            description = "Play as Geralt of Rivia hunting monsters across war-torn kingdoms in a massive award-winning RPG.",
            rating = 4.9f,
            releaseYear = 2015,
            publisher = "CD PROJEKT RED",
            recommendedSpec = "1080p 60FPS • 25 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse",
            steamAppId = 292030,
            androidPackage = null,
            sunshineAppName = "The Witcher 3",
            isPopular = true,
            badgeText = "STEAM",
            accentHex = 0xFF29B6F6
        ),
        GameEntity(
            id = "steam_cod",
            title = "Call of Duty",
            subtitle = "Warzone & Multiplayer FPS",
            category = GameCategory.ACTION.name,
            platform = GamePlatform.PC.name,
            artworkKey = "cyber_night",
            description = "Jump into Call of Duty HQ for Warzone battle royale, multiplayer, and tactical operations on PC.",
            rating = 4.5f,
            releaseYear = 2023,
            publisher = "Activision",
            recommendedSpec = "1080p 120FPS • 30 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse",
            steamAppId = 1938090,
            androidPackage = null,
            sunshineAppName = "Call of Duty",
            isPopular = true,
            badgeText = "STEAM",
            accentHex = 0xFF76FF03
        ),
        GameEntity(
            id = "steam_marvel_rivals",
            title = "Marvel Rivals",
            subtitle = "6v6 Super Hero Shooter",
            category = GameCategory.ACTION.name,
            platform = GamePlatform.PC.name,
            artworkKey = "cyber_night",
            description = "Assemble your dream Marvel team with destructible environments and dynamic hero team-up skills.",
            rating = 4.7f,
            releaseYear = 2024,
            publisher = "NetEase Games",
            recommendedSpec = "1080p 60FPS • 25 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse",
            steamAppId = 2767030,
            androidPackage = null,
            sunshineAppName = "Marvel Rivals",
            isPopular = true,
            badgeText = "FREE STEAM",
            accentHex = 0xFF29B6F6
        ),
        GameEntity(
            id = "steam_spiderman",
            title = "Marvel's Spider-Man Remastered",
            subtitle = "Open World Super Hero Action",
            category = GameCategory.OPEN_WORLD.name,
            platform = GamePlatform.PC.name,
            artworkKey = "coastal_heist",
            description = "Swing across New York City with fluid combat, ray-traced reflections, and cinematic action.",
            rating = 4.9f,
            releaseYear = 2022,
            publisher = "PlayStation Publishing",
            recommendedSpec = "1080p 60FPS • 30 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse",
            steamAppId = 1817070,
            androidPackage = null,
            sunshineAppName = "Marvel's Spider-Man",
            isPopular = true,
            badgeText = "STEAM",
            accentHex = 0xFF29B6F6
        ),
        GameEntity(
            id = "steam_godofwar",
            title = "God of War",
            subtitle = "Norse Action Adventure",
            category = GameCategory.ADVENTURE.name,
            platform = GamePlatform.PC.name,
            artworkKey = "western_frontier",
            description = "Join Kratos and Atreus on a gripping journey through the Norse realms on PC.",
            rating = 4.9f,
            releaseYear = 2022,
            publisher = "PlayStation Publishing",
            recommendedSpec = "1080p 60FPS • 30 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse",
            steamAppId = 1593500,
            androidPackage = null,
            sunshineAppName = "God of War",
            isPopular = true,
            badgeText = "STEAM",
            accentHex = 0xFF29B6F6
        ),
        GameEntity(
            id = "steam_l4d2",
            title = "Left 4 Dead 2",
            subtitle = "Classic 4-Player Co-Op Survival",
            category = GameCategory.ACTION.name,
            platform = GamePlatform.PC.name,
            artworkKey = "cyber_night",
            description = "Fast, unforgettable 4-player zombie co-op campaigns with massive Steam Workshop support.",
            rating = 4.9f,
            releaseYear = 2009,
            publisher = "Valve",
            recommendedSpec = "1080p 60FPS • 15 Mbps",
            supportedDevices = "Keyboard & Mouse|Controller",
            steamAppId = 550,
            androidPackage = null,
            sunshineAppName = "Left 4 Dead 2",
            isPopular = false,
            badgeText = "CLASSIC",
            accentHex = 0xFF00E676
        ),
        GameEntity(
            id = "steam_terraria",
            title = "Terraria",
            subtitle = "2D Sandbox Adventure",
            category = GameCategory.ADVENTURE.name,
            platform = GamePlatform.PC.name,
            artworkKey = "coastal_heist",
            description = "Dig, fight, explore, and build in one of Steam's highest-rated sandbox games ever.",
            rating = 4.9f,
            releaseYear = 2011,
            publisher = "Re-Logic",
            recommendedSpec = "720p–1080p 60FPS • 10 Mbps",
            supportedDevices = "Keyboard & Mouse|Controller",
            steamAppId = 105600,
            androidPackage = null,
            sunshineAppName = "Terraria",
            isPopular = false,
            badgeText = "STEAM",
            accentHex = 0xFF00E676
        ),
        GameEntity(
            id = "steam_portal2",
            title = "Portal 2",
            subtitle = "Masterpiece Puzzle Platformer",
            category = GameCategory.ADVENTURE.name,
            platform = GamePlatform.PC.name,
            artworkKey = "cyber_night",
            description = "Solve mind-bending physics puzzles in Aperture Science with portal guns and cooperative campaigns.",
            rating = 4.9f,
            releaseYear = 2011,
            publisher = "Valve",
            recommendedSpec = "1080p 60FPS • 15 Mbps",
            supportedDevices = "Keyboard & Mouse|Controller",
            steamAppId = 620,
            androidPackage = null,
            sunshineAppName = "Portal 2",
            isPopular = true,
            badgeText = "LEGENDARY",
            accentHex = 0xFF29B6F6
        ),
        GameEntity(
            id = "steam_sekiro",
            title = "Sekiro: Shadows Die Twice",
            subtitle = "Action Adventure Masterpiece",
            category = GameCategory.ACTION.name,
            platform = GamePlatform.PC.name,
            artworkKey = "western_frontier",
            description = "Carve your own clever path to vengeance in FromSoftware's award-winning adventure.",
            rating = 4.9f,
            releaseYear = 2019,
            publisher = "FromSoftware",
            recommendedSpec = "1080p 60FPS • 30 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse",
            steamAppId = 814380,
            androidPackage = null,
            sunshineAppName = "Sekiro",
            isPopular = true,
            badgeText = "GOTY",
            accentHex = 0xFFFFB300
        ),
        GameEntity(
            id = "steam_skyrim",
            title = "The Elder Scrolls V: Skyrim",
            subtitle = "Legendary Open World RPG",
            category = GameCategory.OPEN_WORLD.name,
            platform = GamePlatform.PC.name,
            artworkKey = "western_frontier",
            description = "Winner of more than 200 Game of the Year Awards, Skyrim Special Edition brings epic fantasy to life.",
            rating = 4.8f,
            releaseYear = 2016,
            publisher = "Bethesda Softworks",
            recommendedSpec = "1080p 60FPS • 25 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse",
            steamAppId = 489830,
            androidPackage = null,
            sunshineAppName = "Skyrim",
            isPopular = true,
            badgeText = "CLASSIC",
            accentHex = 0xFFFFB300
        ),
        GameEntity(
            id = "steam_stardew",
            title = "Stardew Valley",
            subtitle = "Relaxing Country Life RPG",
            category = GameCategory.ADVENTURE.name,
            platform = GamePlatform.PC.name,
            artworkKey = "horizon_race",
            description = "Raise animals, fish, grow crops, and start a new life in Pelican Town.",
            rating = 4.9f,
            releaseYear = 2016,
            publisher = "ConcernedApe",
            recommendedSpec = "720p–1080p 60FPS • 10 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse|Touch Controls",
            steamAppId = 413150,
            androidPackage = null,
            sunshineAppName = "Stardew Valley",
            isPopular = false,
            badgeText = "VERIFIED",
            accentHex = 0xFF00E676
        ),
        GameEntity(
            id = "steam_darksouls3",
            title = "Dark Souls III",
            subtitle = "Dark Fantasy Action RPG",
            category = GameCategory.ACTION.name,
            platform = GamePlatform.PC.name,
            artworkKey = "western_frontier",
            description = "Atmospheric action RPG featuring challenging combat and sweeping dark fantasy lore.",
            rating = 4.8f,
            releaseYear = 2016,
            publisher = "BANDAI NAMCO",
            recommendedSpec = "1080p 60FPS • 30 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse",
            steamAppId = 374320,
            androidPackage = null,
            sunshineAppName = "Dark Souls III",
            isPopular = true,
            badgeText = "STEAM",
            accentHex = 0xFFFFB300
        ),
        GameEntity(
            id = "steam_fallout4",
            title = "Fallout 4",
            subtitle = "Post-Apocalyptic Open World",
            category = GameCategory.OPEN_WORLD.name,
            platform = GamePlatform.PC.name,
            artworkKey = "cyber_night",
            description = "Survivor of Vault 111, explore the ruins of Boston and rebuild the wasteland.",
            rating = 4.7f,
            releaseYear = 2015,
            publisher = "Bethesda Softworks",
            recommendedSpec = "1080p 60FPS • 25 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse",
            steamAppId = 377160,
            androidPackage = null,
            sunshineAppName = "Fallout 4",
            isPopular = true,
            badgeText = "STEAM",
            accentHex = 0xFF29B6F6
        ),
        GameEntity(
            id = "steam_borderlands3",
            title = "Borderlands 3",
            subtitle = "Chaos-Fueled Looter Shooter",
            category = GameCategory.ACTION.name,
            platform = GamePlatform.PC.name,
            artworkKey = "cyber_night",
            description = "Blast your way through multiple worlds as one of four Vault Hunters hunting the Calypso Twins.",
            rating = 4.6f,
            releaseYear = 2019,
            publisher = "2K",
            recommendedSpec = "1080p 60FPS • 30 Mbps",
            supportedDevices = "Controller|Keyboard & Mouse",
            steamAppId = 397540,
            androidPackage = null,
            sunshineAppName = "Borderlands 3",
            isPopular = true,
            badgeText = "STEAM",
            accentHex = 0xFFFFB300
        ),
        GameEntity(
            id = "genshin_android",
            title = "Frontier Odyssey Mobile",
            subtitle = "Native Android Open-World RPG",
            category = GameCategory.ADVENTURE.name,
            platform = GamePlatform.ANDROID.name,
            artworkKey = "western_frontier",
            description = "Expansive open-world adventure spanning mountain ridges, misty canyons, and elemental boss arenas with customizable controller and touch HUD support.",
            rating = 4.8f,
            releaseYear = 2025,
            publisher = "Play Verse Mobile",
            recommendedSpec = "Native Android • 60 FPS",
            supportedDevices = "Touch Controls|Controller|Tablet",
            steamAppId = null,
            androidPackage = "com.miHoYo.GenshinImpact",
            sunshineAppName = null,
            isPopular = false,
            badgeText = "ANDROID",
            accentHex = 0xFFFFB300
        )
    )
}
