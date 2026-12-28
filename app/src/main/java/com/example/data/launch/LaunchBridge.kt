package com.example.data.launch

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build

object LaunchBridge {
    const val STEAM_LINK_PACKAGE = "com.valvesoftware.steamlink"
    const val STEAM_LINK_ACTIVITY = "com.valvesoftware.steamlink.SteamShellActivity"

    const val MOONLIGHT_PACKAGE = "com.limelight"
    const val MOONLIGHT_SHORTCUT_ACTIVITY = "com.limelight.ShortcutTrampoline"

    const val OPEN_NOW_PACKAGE = "com.opencloudgaming.opennow"
    const val GEFORCE_NOW_PACKAGE = "com.nvidia.geforcenow"
    const val THREE_A_PACKAGE = "com.sayx.sagame"
    const val THREE_A_WEB_URL = "https://www.3ayx.net/"
    const val WECHAT_PACKAGE = "com.tencent.mm"
    const val VIRTUAL_MASTER_PACKAGE = "com.clone.android.dual.space"
    const val GAMEHUB_PACKAGE = "com.xiaoji.egggame"
    const val GAMEHUB_WEB_URL = "https://gamehub.xiaoji.com/"

    sealed interface LaunchResult {
        data class Launched(val message: String) : LaunchResult
        data class MissingApp(val appName: String, val packageName: String) : LaunchResult
        data class Error(val message: String) : LaunchResult
    }

    fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    /**
     * Launches the official Android Steam Link client and optionally copies the host
     * steam://rungameid/<appId> shortcut so users can start the exact PC title.
     */
    fun launchSteamLink(context: Context, steamAppId: Int?, gameTitle: String): LaunchResult {
        if (steamAppId != null) {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(
                ClipData.newPlainText("Steam Launch URI", "steam://rungameid/$steamAppId")
            )
        }

        if (!isPackageInstalled(context, STEAM_LINK_PACKAGE)) {
            return LaunchResult.MissingApp("Steam Link", STEAM_LINK_PACKAGE)
        }

        return try {
            val explicitIntent = Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName(STEAM_LINK_PACKAGE, STEAM_LINK_ACTIVITY)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(explicitIntent)
            val suffix = if (steamAppId != null) " (copied steam://rungameid/$steamAppId)" else ""
            LaunchResult.Launched("Opening Steam Link for $gameTitle$suffix")
        } catch (_: Exception) {
            val fallback = context.packageManager.getLaunchIntentForPackage(STEAM_LINK_PACKAGE)
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(fallback)
                LaunchResult.Launched("Opening Steam Link")
            } else {
                LaunchResult.Error("Could not launch Steam Link on this device.")
            }
        }
    }

    /**
     * Launches open-source Moonlight Android directly into a paired Sunshine host/app.
     */
    fun launchMoonlight(
        context: Context,
        hostName: String,
        hostUuid: String,
        appName: String?
    ): LaunchResult {
        if (!isPackageInstalled(context, MOONLIGHT_PACKAGE)) {
            return LaunchResult.MissingApp("Moonlight Game Streaming", MOONLIGHT_PACKAGE)
        }

        return try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName(MOONLIGHT_PACKAGE, MOONLIGHT_SHORTCUT_ACTIVITY)
                if (hostUuid.isNotBlank()) putExtra("UUID", hostUuid.trim())
                if (hostName.isNotBlank()) putExtra("Name", hostName.trim())
                if (!appName.isNullOrBlank()) putExtra("AppName", appName.trim())
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            LaunchResult.Launched("Launching Moonlight → ${hostName.ifBlank { "Host" }}")
        } catch (_: Exception) {
            val fallback = context.packageManager.getLaunchIntentForPackage(MOONLIGHT_PACKAGE)
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(fallback)
                LaunchResult.Launched("Opening Moonlight client")
            } else {
                LaunchResult.Error("Could not launch Moonlight on this device.")
            }
        }
    }

    fun launchAndroidGame(context: Context, packageName: String, gameTitle: String): LaunchResult {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
            ?: return LaunchResult.MissingApp(gameTitle, packageName)
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            LaunchResult.Launched("Launching $gameTitle")
        } catch (e: Exception) {
            LaunchResult.Error(e.localizedMessage ?: "Failed to launch $gameTitle")
        }
    }

    const val STEAM_APP_PACKAGE = "com.valvesoftware.android.steam.community"
    const val STEAM_LOGIN_URL = "https://steamcommunity.com/login/home/"

    /**
     * Redirects directly to Valve's official Steam Mobile app or official Steam web login
     * so users always enter their Steam ID & password safely on Valve's servers only.
     */
    fun openSteamLogin(context: Context): LaunchResult {
        if (isPackageInstalled(context, STEAM_APP_PACKAGE)) {
            val intent = context.packageManager.getLaunchIntentForPackage(STEAM_APP_PACKAGE)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                return try {
                    context.startActivity(intent)
                    LaunchResult.Launched("Opening official Steam app for sign-in")
                } catch (_: Exception) {
                    openExternalUrl(context, STEAM_LOGIN_URL, "Opening official Steam login")
                }
            }
        }
        return openExternalUrl(context, STEAM_LOGIN_URL, "Redirecting to official Steam login")
    }

    /**
     * Opens the real official Steam page for a specific game AppID.
     */
    fun openSteamGamePage(context: Context, steamAppId: Int, gameTitle: String): LaunchResult {
        val url = "https://store.steampowered.com/app/$steamAppId/"
        return openExternalUrl(context, url, "Opening $gameTitle on official Steam")
    }

    private fun openExternalUrl(context: Context, url: String, message: String): LaunchResult {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            LaunchResult.Launched(message)
        } catch (e: Exception) {
            LaunchResult.Error(e.localizedMessage ?: "Unable to open browser")
        }
    }

    const val RDP_PACKAGE = "com.microsoft.rdc.androidx"

    /**
     * Launches the official Microsoft Remote Desktop / Windows App using the real rdp:// URI scheme.
     * Never fakes a Windows VM session or handles passwords inside Play Verse.
     */
    fun launchRdpConnection(
        context: Context,
        host: String,
        port: Int = 3389,
        username: String = ""
    ): LaunchResult {
        val cleanHost = host.trim()
        if (cleanHost.isEmpty()) {
            return LaunchResult.Error("Enter a valid Windows PC IP or hostname first.")
        }
        val params = buildString {
            append("full%20address=s:")
            append(Uri.encode("$cleanHost:$port"))
            if (username.isNotBlank()) {
                append("&username=s:")
                append(Uri.encode(username.trim()))
            }
        }
        val rdpIntent = Intent(Intent.ACTION_VIEW, Uri.parse("rdp://$params"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        return try {
            context.startActivity(rdpIntent)
            LaunchResult.Launched("Opening RDP → $cleanHost:$port")
        } catch (_: Exception) {
            if (isPackageInstalled(context, RDP_PACKAGE)) {
                val appIntent = context.packageManager.getLaunchIntentForPackage(RDP_PACKAGE)
                if (appIntent != null) {
                    appIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(appIntent)
                    LaunchResult.Launched("Opening Windows / Remote Desktop app")
                } else {
                    LaunchResult.MissingApp("Windows App (Microsoft RDP)", RDP_PACKAGE)
                }
            } else {
                LaunchResult.MissingApp("Windows App (Microsoft RDP)", RDP_PACKAGE)
            }
        }
    }

    /**
     * Launches the real OpenNOW (GeForce NOW open-source client) Android app from Play Store.
     */
    fun launchOpenNow(context: Context): LaunchResult {
        if (!isPackageInstalled(context, OPEN_NOW_PACKAGE)) {
            return LaunchResult.MissingApp("OpenNOW", OPEN_NOW_PACKAGE)
        }
        val intent = context.packageManager.getLaunchIntentForPackage(OPEN_NOW_PACKAGE)
            ?: return LaunchResult.MissingApp("OpenNOW", OPEN_NOW_PACKAGE)
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            LaunchResult.Launched("Opening real OpenNOW cloud gaming app")
        } catch (e: Exception) {
            LaunchResult.Error(e.localizedMessage ?: "Failed to open OpenNOW")
        }
    }

    /**
     * Launches the real 3A Cloud Gaming (3A云游) Android app (com.sayx.sagame).
     */
    fun launchThreeACloud(context: Context): LaunchResult {
        if (!isPackageInstalled(context, THREE_A_PACKAGE)) {
            return LaunchResult.MissingApp("3A Cloud Gaming (3A云游)", THREE_A_PACKAGE)
        }
        val intent = context.packageManager.getLaunchIntentForPackage(THREE_A_PACKAGE)
            ?: return LaunchResult.MissingApp("3A Cloud Gaming (3A云游)", THREE_A_PACKAGE)
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            LaunchResult.Launched("Opening real 3A Cloud Gaming (3A云游)")
        } catch (e: Exception) {
            LaunchResult.Error(e.localizedMessage ?: "Failed to open 3A Cloud Gaming")
        }
    }

    /**
     * Opens the official WeChat app so the user can approve login for 3A Cloud Gaming directly on WeChat.
     */
    fun launchWeChat(context: Context): LaunchResult {
        if (!isPackageInstalled(context, WECHAT_PACKAGE)) {
            return LaunchResult.MissingApp("WeChat", WECHAT_PACKAGE)
        }
        val intent = context.packageManager.getLaunchIntentForPackage(WECHAT_PACKAGE)
            ?: return LaunchResult.MissingApp("WeChat", WECHAT_PACKAGE)
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            LaunchResult.Launched("Opening WeChat for 3A Cloud Gaming sign-in")
        } catch (e: Exception) {
            LaunchResult.Error(e.localizedMessage ?: "Failed to open WeChat")
        }
    }

    /**
     * Launches the real Virtual Master Android VM app (com.clone.android.dual.space).
     */
    fun launchVirtualMaster(context: Context): LaunchResult {
        if (!isPackageInstalled(context, VIRTUAL_MASTER_PACKAGE)) {
            return LaunchResult.MissingApp("Virtual Master", VIRTUAL_MASTER_PACKAGE)
        }
        val intent = context.packageManager.getLaunchIntentForPackage(VIRTUAL_MASTER_PACKAGE)
            ?: return LaunchResult.MissingApp("Virtual Master", VIRTUAL_MASTER_PACKAGE)
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            LaunchResult.Launched("Opening real Virtual Master VM")
        } catch (e: Exception) {
            LaunchResult.Error(e.localizedMessage ?: "Failed to open Virtual Master")
        }
    }

    /**
     * Launches the real official GameHub (GameSir) Android app from Play Store (com.xiaoji.egggame).
     */
    fun launchGameHubApp(context: Context): LaunchResult {
        if (!isPackageInstalled(context, GAMEHUB_PACKAGE)) {
            return LaunchResult.MissingApp("GameHub (GameSir)", GAMEHUB_PACKAGE)
        }
        val intent = context.packageManager.getLaunchIntentForPackage(GAMEHUB_PACKAGE)
            ?: return LaunchResult.MissingApp("GameHub (GameSir)", GAMEHUB_PACKAGE)
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            LaunchResult.Launched("Opening real GameHub (GameSir) app")
        } catch (e: Exception) {
            LaunchResult.Error(e.localizedMessage ?: "Failed to open GameHub")
        }
    }

    fun openPlayStore(context: Context, packageName: String) {
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        runCatching { context.startActivity(marketIntent) }
            .onFailure { runCatching { context.startActivity(webIntent) } }
    }
}
