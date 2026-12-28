package com.example.data.launch

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.model.GameEntity

data class RealCloudServer(
    val id: String,
    val name: String,
    val region: String,
    val subtitle: String,
    val tierInfo: String,
    val isFreeTier: Boolean,
    val webUrl: String,
    val packageName: String? = null,
    val isCustom: Boolean = false
)

object RealCloudServerCatalog {
    const val OPEN_NOW_PACKAGE = "com.opencloudgaming.opennow"
    const val THREE_A_PACKAGE = "com.sayx.sagame"
    const val ONEPLAY_PACKAGE = "in.oneplay"
    const val GAMEHUB_PACKAGE = "com.xiaoji.egggame"

    val servers = listOf(
        RealCloudServer(
            id = "three_a_cloud",
            name = "3A Cloud Gaming (3A云游)",
            region = "Asia / China • Real App & Web",
            subtitle = "WeChat login • Forza Horizon 5, GTA V, RDR2 & AAA titles",
            tierInfo = "Real 3A云游 client • Sign in via your WeChat",
            isFreeTier = false,
            webUrl = "https://www.3ayx.net/",
            packageName = THREE_A_PACKAGE
        ),
        RealCloudServer(
            id = "gamehub_official",
            name = "GameHub (GameSir Official)",
            region = "Global • Real Play Store App & Web",
            subtitle = "Official GameSir GameHub launcher, cloud & mobile hub",
            tierInfo = "Free app • Sign in with your own account",
            isFreeTier = true,
            webUrl = "https://gamehub.xiaoji.com/",
            packageName = GAMEHUB_PACKAGE
        ),
        RealCloudServer(
            id = "open_now",
            name = "OpenNOW (GeForce NOW)",
            region = "Global • Real Play Store App & Web",
            subtitle = "Open-source GeForce NOW client • Sign in with your own account",
            tierInfo = "Free tier available • Real app & in-app web",
            isFreeTier = true,
            webUrl = "https://play.geforcenow.com/",
            packageName = OPEN_NOW_PACKAGE
        ),
        RealCloudServer(
            id = "geforce_now",
            name = "NVIDIA GeForce NOW",
            region = "US / EU / Asia (JP & SG)",
            subtitle = "Connect your Steam account • Real RTX cloud GPUs",
            tierInfo = "Free tier available (1-hr sessions)",
            isFreeTier = true,
            webUrl = "https://play.geforcenow.com",
            packageName = "com.nvidia.geforcenow"
        ),
        RealCloudServer(
            id = "xbox_cloud",
            name = "Xbox Cloud Gaming",
            region = "Global • US / EU / Asia",
            subtitle = "Real Forza Horizon 5, Minecraft Legends & Fortnite",
            tierInfo = "Fortnite Free • Game Pass Ultimate",
            isFreeTier = true,
            webUrl = "https://www.xbox.com/play",
            packageName = null
        ),
        RealCloudServer(
            id = "oneplay",
            name = "OnePlay Cloud Gaming",
            region = "India / South Asia (Low Ping)",
            subtitle = "Real nearby cloud PC & AAA game streaming for Nepal & India",
            tierInfo = "Account required • Regional cloud",
            isFreeTier = false,
            webUrl = "https://www.oneplay.in",
            packageName = ONEPLAY_PACKAGE
        ),
        RealCloudServer(
            id = "jiogames_cloud",
            name = "JioGamesCloud",
            region = "India / South Asia (Low Ping)",
            subtitle = "Nearby regional cloud gaming servers for Nepal & India",
            tierInfo = "Account required • Regional cloud",
            isFreeTier = false,
            webUrl = "https://games.jio.com/cloud",
            packageName = null
        ),
        RealCloudServer(
            id = "boosteroid",
            name = "Boosteroid",
            region = "Europe / North America",
            subtitle = "Real Steam GTA V, RDR2, Cyberpunk & Minecraft Java",
            tierInfo = "Paid subscription (full Steam library)",
            isFreeTier = false,
            webUrl = "https://cloud.boosteroid.com",
            packageName = null
        ),
        RealCloudServer(
            id = "blacknut",
            name = "Blacknut Cloud Gaming",
            region = "Global • Browser Streaming",
            subtitle = "Instant catalog streaming directly inside browser",
            tierInfo = "Subscription catalog • Controller ready",
            isFreeTier = false,
            webUrl = "https://www.blacknut.com",
            packageName = null
        ),
        RealCloudServer(
            id = "amazon_luna",
            name = "Amazon Luna",
            region = "US / EU / UK",
            subtitle = "Instant browser cloud streaming with controller support",
            tierInfo = "Prime / Luna+ subscription",
            isFreeTier = false,
            webUrl = "https://luna.amazon.com",
            packageName = null
        ),
        RealCloudServer(
            id = "shadow_pc",
            name = "Shadow Cloud PC",
            region = "US / EU",
            subtitle = "Full dedicated Windows Cloud PC — install Steam, Minecraft & GTA V",
            tierInfo = "Paid monthly Windows PC",
            isFreeTier = false,
            webUrl = "https://shadow.tech",
            packageName = null
        ),
        RealCloudServer(
            id = "airgpu",
            name = "airgpu Cloud PC",
            region = "US / EU / Asia Regions",
            subtitle = "Pay-as-you-go dedicated Windows gaming PC in the cloud",
            tierInfo = "Hourly Windows GPU rental",
            isFreeTier = false,
            webUrl = "https://airgpu.com",
            packageName = null
        ),
        RealCloudServer(
            id = "parsec",
            name = "Parsec Remote Gaming",
            region = "Global • Your Host PC",
            subtitle = "Low-latency remote desktop & gaming access to your own PC",
            tierInfo = "Free personal host access",
            isFreeTier = true,
            webUrl = "https://parsec.app",
            packageName = null
        )
    )

    fun normalizeAndValidateServerUrl(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return null
        val lower = trimmed.lowercase()
        if (lower.startsWith("javascript:") ||
            lower.startsWith("file:") ||
            lower.startsWith("content:") ||
            lower.startsWith("data:") ||
            lower.startsWith("intent:")
        ) {
            return null
        }
        val withScheme = if (lower.startsWith("http://") || lower.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        val uri = runCatching { Uri.parse(withScheme) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase() ?: return null
        val host = uri.host?.trim().orEmpty()
        if (scheme != "http" && scheme != "https") return null
        if (host.isEmpty() || host.contains(" ")) return null
        return withScheme
    }

    fun createCustomServer(
        name: String,
        region: String,
        rawUrl: String,
        id: String = "custom_${System.currentTimeMillis()}"
    ): RealCloudServer? {
        val validUrl = normalizeAndValidateServerUrl(rawUrl) ?: return null
        val hostLabel = runCatching { Uri.parse(validUrl).host.orEmpty() }.getOrDefault("")
        val cleanName = name.trim().ifBlank { hostLabel.ifBlank { "Custom Server" } }
        val cleanRegion = region.trim().ifBlank { "Custom • User Server" }
        return RealCloudServer(
            id = id,
            name = cleanName,
            region = cleanRegion,
            subtitle = validUrl,
            tierInfo = "User-added real server",
            isFreeTier = false,
            webUrl = validUrl,
            packageName = null,
            isCustom = true
        )
    }

    fun openNowForGame(game: GameEntity): RealCloudServer = RealCloudServer(
        id = "open_now",
        name = "OpenNOW • ${game.title}",
        region = "GeForce NOW RTX • Real Client",
        subtitle = "Play ${game.title} via OpenNOW / GeForce NOW with your account",
        tierInfo = "Free tier available (1-hr sessions)",
        isFreeTier = true,
        webUrl = "https://play.geforcenow.com/",
        packageName = OPEN_NOW_PACKAGE
    )

    fun geForceNowForGame(game: GameEntity): RealCloudServer = RealCloudServer(
        id = "geforce_now",
        name = "GeForce NOW • ${game.title}",
        region = "RTX Cloud GPU • Free Tier",
        subtitle = "Play ${game.title} inside NVIDIA GeForce NOW",
        tierInfo = "Free tier available (1-hr sessions)",
        isFreeTier = true,
        webUrl = "https://play.geforcenow.com/",
        packageName = "com.nvidia.geforcenow"
    )

    fun threeAForGame(game: GameEntity): RealCloudServer = RealCloudServer(
        id = "three_a_cloud",
        name = "3A云游 • ${game.title}",
        region = "3A Cloud Gaming • WeChat Login",
        subtitle = "Play ${game.title} on real 3A Cloud Gaming",
        tierInfo = "Sign in with your own WeChat account",
        isFreeTier = false,
        webUrl = "https://www.3ayx.net/",
        packageName = THREE_A_PACKAGE
    )

    fun recommendedForGame(
        game: GameEntity,
        customServers: List<RealCloudServer> = emptyList()
    ): List<RealCloudServer> {
        val byId = servers.associateBy { it.id }
        val order = when (game.id) {
            "minecraft_java_bedrock" -> listOf("open_now", "geforce_now", "three_a_cloud", "gamehub_official", "xbox_cloud", "oneplay", "boosteroid", "shadow_pc", "airgpu", "jiogames_cloud", "blacknut", "amazon_luna", "parsec")
            "forza_horizon_5" -> listOf("three_a_cloud", "open_now", "geforce_now", "gamehub_official", "xbox_cloud", "oneplay", "boosteroid", "jiogames_cloud", "shadow_pc", "airgpu", "blacknut", "amazon_luna", "parsec")
            "gta_v", "rdr2" -> listOf("three_a_cloud", "open_now", "geforce_now", "gamehub_official", "oneplay", "boosteroid", "shadow_pc", "airgpu", "xbox_cloud", "jiogames_cloud", "blacknut", "amazon_luna", "parsec")
            else -> listOf("open_now", "three_a_cloud", "geforce_now", "gamehub_official", "oneplay", "boosteroid", "xbox_cloud", "jiogames_cloud", "blacknut", "amazon_luna", "shadow_pc", "airgpu", "parsec")
        }
        return customServers + order.mapNotNull { byId[it] }
    }

    /**
     * Opens the official cloud gaming server app (if installed) or its official web player.
     * Users sign into their own Steam/Xbox account directly on the official service — never in chat.
     */
    fun openServer(context: Context, server: RealCloudServer): Boolean {
        val pkg = server.packageName
        if (pkg != null && LaunchBridge.isPackageInstalled(context, pkg)) {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(pkg)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                return runCatching { context.startActivity(launchIntent) }.isSuccess
            }
        }
        val validUrl = normalizeAndValidateServerUrl(server.webUrl) ?: return false
        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(validUrl))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching { context.startActivity(browserIntent) }.isSuccess
    }
}
