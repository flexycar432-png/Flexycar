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
    val packageName: String? = null
)

object RealCloudServerCatalog {
    const val OPEN_NOW_PACKAGE = "com.opencloudgaming.opennow"
    const val THREE_A_PACKAGE = "com.sayx.sagame"

    val servers = listOf(
        RealCloudServer(
            id = "three_a_cloud",
            name = "3A Cloud Gaming (3A云游)",
            region = "Asia / China • Real App & Web",
            subtitle = "WeChat login • Forza Horizon 5, GTA V, RDR2 & AAA titles",
            tierInfo = "Real 3A云游 client • Sign in via WeChat",
            isFreeTier = false,
            webUrl = "https://www.3ayx.net/",
            packageName = THREE_A_PACKAGE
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
        )
    )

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

    fun recommendedForGame(game: GameEntity): List<RealCloudServer> {
        val byId = servers.associateBy { it.id }
        val order = when (game.id) {
            "minecraft_java_bedrock" -> listOf("open_now", "geforce_now", "xbox_cloud", "three_a_cloud", "boosteroid", "shadow_pc", "jiogames_cloud", "amazon_luna")
            "forza_horizon_5" -> listOf("three_a_cloud", "open_now", "geforce_now", "xbox_cloud", "boosteroid", "jiogames_cloud", "shadow_pc", "amazon_luna")
            "gta_v", "rdr2" -> listOf("three_a_cloud", "open_now", "geforce_now", "boosteroid", "shadow_pc", "xbox_cloud", "jiogames_cloud", "amazon_luna")
            else -> listOf("open_now", "three_a_cloud", "geforce_now", "boosteroid", "xbox_cloud", "jiogames_cloud", "amazon_luna", "shadow_pc")
        }
        return order.mapNotNull { byId[it] }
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
        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(server.webUrl))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching { context.startActivity(browserIntent) }.isSuccess
    }
}
