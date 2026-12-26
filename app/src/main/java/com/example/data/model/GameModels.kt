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
            steamAppId = null,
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
