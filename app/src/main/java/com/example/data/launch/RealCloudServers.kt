package com.example.data.launch

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.model.GameEntity

data class RealCloudServer(
    val id: String,
    val name: String,
    val subtitle: String,
    val tierInfo: String,
    val webUrl: String,
    val packageName: String? = null
)

object RealCloudServerCatalog {
    val servers = listOf(
        RealCloudServer(
            id = "geforce_now",
            name = "NVIDIA GeForce NOW",
            subtitle = "Connect your Steam account • Real RTX servers",
            tierInfo = "Free tier available",
            webUrl = "https://play.geforcenow.com",
            packageName = "com.nvidia.geforcenow"
        ),
        RealCloudServer(
            id = "xbox_cloud",
            name = "Xbox Cloud Gaming",
            subtitle = "Real Forza Horizon 5 & Game Pass cloud servers",
            tierInfo = "Xbox account / Game Pass",
            webUrl = "https://www.xbox.com/play",
            packageName = null
        ),
        RealCloudServer(
            id = "boosteroid",
            name = "Boosteroid",
            subtitle = "Real Steam GTA V, RDR2, Forza & Cyberpunk",
            tierInfo = "Paid subscription",
            webUrl = "https://cloud.boosteroid.com",
            packageName = null
        )
    )

    fun recommendedForGame(game: GameEntity): List<RealCloudServer> {
        return when (game.id) {
            "forza_horizon_5" -> listOf(servers[1], servers[2], servers[0])
            "gta_v", "rdr2" -> listOf(servers[2], servers[0], servers[1])
            else -> servers
        }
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
