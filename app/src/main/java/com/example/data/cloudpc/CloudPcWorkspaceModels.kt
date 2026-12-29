package com.example.data.cloudpc

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class CloudPcSidebarItem(val id: String, val label: String) {
    CLOUD_PC("cloud_pc", "CLOUD PC"),
    NEW_CLOUD_PC("new_cloud_pc", "NEW CLOUD PC"),
    START_PC("start_pc", "START PC"),
    SHUT_DOWN("shut_down", "SHUT DOWN"),
    RESTART("restart", "RESTART"),
    RECONNECT("reconnect", "RECONNECT"),
    MY_FILES("my_files", "MY FILES"),
    MY_APPS("my_apps", "MY APPS"),
    SETTINGS("settings", "SETTINGS"),
    PERFORMANCE("performance", "PERFORMANCE"),
    STORAGE("storage", "STORAGE")
}

enum class CloudPcWindowType(
    val id: String,
    val title: String,
    val shortTitle: String,
    val icon: ImageVector,
    val accentHex: Long,
    val defaultWidthDp: Float = 520f,
    val defaultHeightDp: Float = 380f
) {
    REMOTE_DESKTOP("remote_desktop", "Remote Windows PC", "Cloud PC", Icons.Rounded.Computer, 0xFF3B82F6L, 580f, 410f),
    FILE_EXPLORER("file_explorer", "File Explorer", "Files", Icons.Rounded.Folder, 0xFFF59E0BL, 520f, 360f),
    APPS_LAUNCHER("apps_launcher", "My Apps & Software", "Apps", Icons.Rounded.Apps, 0xFF8B5CF6L, 540f, 390f),
    GAMING_HUB("gaming_hub", "PC Gaming & Steam", "Gaming", Icons.Rounded.SportsEsports, 0xFF38BDF8L, 540f, 380f),
    CODING_DEV("coding_dev", "Dev & Coding Studio", "Coding", Icons.Rounded.Code, 0xFF10B981L, 530f, 380f),
    MEDIA_STUDIO("media_studio", "Video & Media Studio", "Media", Icons.Rounded.Movie, 0xFFEC4899L, 520f, 370f),
    PERFORMANCE("performance", "Performance & Telemetry", "Perf", Icons.Rounded.Memory, 0xFF06B6D4L, 540f, 390f),
    STORAGE("storage", "Persistent Storage", "Storage", Icons.Rounded.Storage, 0xFF4ADE80L, 520f, 360f),
    SETTINGS("settings", "Cloud PC Settings", "Settings", Icons.Rounded.Settings, 0xFFA855F7L, 520f, 400f)
}

enum class WindowDisplayMode {
    NORMAL,
    MAXIMIZED,
    SPLIT_LEFT,
    SPLIT_RIGHT
}

data class CloudPcWindowState(
    val type: CloudPcWindowType,
    val isMinimized: Boolean = false,
    val displayMode: WindowDisplayMode = WindowDisplayMode.NORMAL,
    val zIndex: Int = 0,
    val offsetXDp: Float = 0f,
    val offsetYDp: Float = 0f,
    val widthDp: Float = type.defaultWidthDp,
    val heightDp: Float = type.defaultHeightDp
)

enum class CloudPcAppCategory(val label: String) {
    BROWSER("Browser & Web"),
    PRODUCTIVITY("Office & Work"),
    CODING("Development"),
    MEDIA("Video & Media"),
    GAMING("PC Gaming"),
    SYSTEM("System")
}

enum class CloudPcLaunchKind {
    OPEN_REMOTE_WINDOWS,
    OPEN_WEB_URL,
    OPEN_STEAM_LINK,
    OPEN_MOONLIGHT,
    OPEN_INTERNAL_WINDOW
}

data class CloudPcAppItem(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: CloudPcAppCategory,
    val icon: ImageVector,
    val accent: Color,
    val launchKind: CloudPcLaunchKind,
    val targetUrl: String = "",
    val windowsCommand: String = "",
    val targetWindow: CloudPcWindowType? = null
)

data class CloudPcStagedFile(
    val uriString: String,
    val displayName: String,
    val sizeBytes: Long?,
    val mimeType: String,
    val addedAtLabel: String
)

data class CloudPcNotification(
    val id: String,
    val title: String,
    val detail: String,
    val timestampLabel: String,
    val isWarning: Boolean = false
)

data class CloudPcInputDeviceStatus(
    val hasExternalKeyboard: Boolean = false,
    val hasMouse: Boolean = false,
    val hasGamepad: Boolean = false,
    val deviceNames: List<String> = emptyList()
)

data class CloudPcDisplaySettings(
    val desktopScalePercent: Int = 100,
    val targetResolution: String = "1920x1080",
    val targetFps: Int = 60,
    val touchMouseEnabled: Boolean = false,
    val virtualKeyboardEnabled: Boolean = false,
    val fullscreenMode: Boolean = false,
    val clipboardSyncEnabled: Boolean = true,
    val showDesktopIcons: Boolean = true
)

object CloudPcAppCatalog {
    val allApps: List<CloudPcAppItem> = listOf(
        // Browser & Web
        CloudPcAppItem(
            id = "chrome",
            name = "Google Chrome",
            subtitle = "Runs on remote Windows PC",
            category = CloudPcAppCategory.BROWSER,
            icon = Icons.Rounded.Public,
            accent = Color(0xFF4285F4),
            launchKind = CloudPcLaunchKind.OPEN_REMOTE_WINDOWS,
            windowsCommand = "start chrome"
        ),
        CloudPcAppItem(
            id = "youtube",
            name = "YouTube",
            subtitle = "Web or remote Windows browser",
            category = CloudPcAppCategory.BROWSER,
            icon = Icons.Rounded.Videocam,
            accent = Color(0xFFFF0033),
            launchKind = CloudPcLaunchKind.OPEN_WEB_URL,
            targetUrl = "https://www.youtube.com",
            windowsCommand = "start https://www.youtube.com"
        ),
        CloudPcAppItem(
            id = "edge",
            name = "Microsoft Edge",
            subtitle = "Native Windows browser",
            category = CloudPcAppCategory.BROWSER,
            icon = Icons.Rounded.Public,
            accent = Color(0xFF0EA5E9),
            launchKind = CloudPcLaunchKind.OPEN_REMOTE_WINDOWS,
            windowsCommand = "start msedge"
        ),
        // Productivity
        CloudPcAppItem(
            id = "office",
            name = "Microsoft Office",
            subtitle = "Word, Excel, PowerPoint on Windows",
            category = CloudPcAppCategory.PRODUCTIVITY,
            icon = Icons.Rounded.Computer,
            accent = Color(0xFFEA580C),
            launchKind = CloudPcLaunchKind.OPEN_REMOTE_WINDOWS,
            windowsCommand = "start winword"
        ),
        CloudPcAppItem(
            id = "file_explorer",
            name = "File Explorer",
            subtitle = "Staged files & cloud storage",
            category = CloudPcAppCategory.SYSTEM,
            icon = Icons.Rounded.Folder,
            accent = Color(0xFFF59E0B),
            launchKind = CloudPcLaunchKind.OPEN_INTERNAL_WINDOW,
            targetWindow = CloudPcWindowType.FILE_EXPLORER,
            windowsCommand = "explorer.exe"
        ),
        // Coding & Development
        CloudPcAppItem(
            id = "vscode",
            name = "VS Code",
            subtitle = "Code editor on remote Windows",
            category = CloudPcAppCategory.CODING,
            icon = Icons.Rounded.Code,
            accent = Color(0xFF3B82F6),
            launchKind = CloudPcLaunchKind.OPEN_REMOTE_WINDOWS,
            windowsCommand = "code"
        ),
        CloudPcAppItem(
            id = "visual_studio",
            name = "Visual Studio",
            subtitle = "Full Windows IDE & build tools",
            category = CloudPcAppCategory.CODING,
            icon = Icons.Rounded.Code,
            accent = Color(0xFF8B5CF6),
            launchKind = CloudPcLaunchKind.OPEN_REMOTE_WINDOWS,
            windowsCommand = "start devenv"
        ),
        CloudPcAppItem(
            id = "terminal",
            name = "Windows Terminal",
            subtitle = "PowerShell / CMD / WSL",
            category = CloudPcAppCategory.CODING,
            icon = Icons.Rounded.Terminal,
            accent = Color(0xFF10B981),
            launchKind = CloudPcLaunchKind.OPEN_REMOTE_WINDOWS,
            windowsCommand = "start wt"
        ),
        // Video, Audio & Image Editing
        CloudPcAppItem(
            id = "photoshop",
            name = "Adobe Photoshop",
            subtitle = "Requires license on remote PC",
            category = CloudPcAppCategory.MEDIA,
            icon = Icons.Rounded.Movie,
            accent = Color(0xFF31A8FF),
            launchKind = CloudPcLaunchKind.OPEN_REMOTE_WINDOWS,
            windowsCommand = "start photoshop"
        ),
        CloudPcAppItem(
            id = "video_editor",
            name = "Video Editor",
            subtitle = "Premiere / DaVinci Resolve on GPU PC",
            category = CloudPcAppCategory.MEDIA,
            icon = Icons.Rounded.Movie,
            accent = Color(0xFFEC4899),
            launchKind = CloudPcLaunchKind.OPEN_REMOTE_WINDOWS,
            windowsCommand = "start resolve"
        ),
        CloudPcAppItem(
            id = "media_player",
            name = "Media Player",
            subtitle = "VLC / Windows Media playback",
            category = CloudPcAppCategory.MEDIA,
            icon = Icons.Rounded.Videocam,
            accent = Color(0xFFF97316),
            launchKind = CloudPcLaunchKind.OPEN_REMOTE_WINDOWS,
            windowsCommand = "start vlc"
        ),
        // Gaming
        CloudPcAppItem(
            id = "steam",
            name = "Steam",
            subtitle = "Your purchased PC library",
            category = CloudPcAppCategory.GAMING,
            icon = Icons.Rounded.SportsEsports,
            accent = Color(0xFF38BDF8),
            launchKind = CloudPcLaunchKind.OPEN_STEAM_LINK,
            windowsCommand = "steam://open/bigpicture"
        ),
        CloudPcAppItem(
            id = "gta_v",
            name = "GTA V",
            subtitle = "Launch via Steam / Rockstar on PC",
            category = CloudPcAppCategory.GAMING,
            icon = Icons.Rounded.SportsEsports,
            accent = Color(0xFF22C55E),
            launchKind = CloudPcLaunchKind.OPEN_MOONLIGHT,
            windowsCommand = "steam://rungameid/271590"
        ),
        CloudPcAppItem(
            id = "forza_horizon",
            name = "Forza Horizon",
            subtitle = "Launch on GPU Windows PC",
            category = CloudPcAppCategory.GAMING,
            icon = Icons.Rounded.SportsEsports,
            accent = Color(0xFFEF4444),
            launchKind = CloudPcLaunchKind.OPEN_MOONLIGHT,
            windowsCommand = "steam://rungameid/1551360"
        ),
        CloudPcAppItem(
            id = "minecraft",
            name = "Minecraft",
            subtitle = "Java / Bedrock on Windows PC",
            category = CloudPcAppCategory.GAMING,
            icon = Icons.Rounded.SportsEsports,
            accent = Color(0xFF84CC16),
            launchKind = CloudPcLaunchKind.OPEN_MOONLIGHT,
            windowsCommand = "start minecraft://"
        ),
        // System
        CloudPcAppItem(
            id = "settings",
            name = "Cloud PC Settings",
            subtitle = "Backend, input & scaling",
            category = CloudPcAppCategory.SYSTEM,
            icon = Icons.Rounded.Settings,
            accent = Color(0xFFA855F7),
            launchKind = CloudPcLaunchKind.OPEN_INTERNAL_WINDOW,
            targetWindow = CloudPcWindowType.SETTINGS,
            windowsCommand = "ms-settings:"
        )
    )
}
