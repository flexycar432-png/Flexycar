package com.example.ui.screens

import android.content.Context
import android.content.SharedPreferences
import com.example.R
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

internal enum class DesktopWindow(val title: String) {
    THIS_PC("File Explorer — This PC"),
    RECYCLE_BIN("Recycle Bin"),
    STORE("Microsoft Store"),
    CHROME("Google Chrome"),
    EDGE("Microsoft Edge"),
    YOUTUBE("YouTube"),
    NOTEPAD("Notepad"),
    CALCULATOR("Calculator"),
    PAINT("Paint"),
    TERMINAL("Windows Terminal (CMD)"),
    REGISTRY_EDITOR("Registry Editor"),
    CONTROL_PANEL("Control Panel"),
    EPIC_GAMES("Epic Games Launcher"),
    UBISOFT_STORE("Ubisoft Store"),
    XBOX_STORE("Xbox Store & Cloud Gaming"),
    BLUESTACKS("BlueStacks 5 — App Player"),
    MY_GAMES("Games Library"),
    GAME_RUNNER("GTA V — Cloud Stream"),
    EXE_RUNNER(".EXE Runner"),
    CODE_STUDIO("Code Studio (IDE)"),
    EDIT_STUDIO("Editing Studio"),
    READER_STUDIO("Reading Studio"),
    RDP("Remote Desktop (Windows 10/11)"),
    TASK_MANAGER("Task Manager"),
    SETTINGS("Settings")
}

internal enum class UserItemType {
    FOLDER,
    TEXT_FILE
}

internal enum class PcThemeMode {
    LIGHT,
    DARK
}

internal enum class PcCursorStyle {
    WHITE,
    BLACK,
    INVERTED,
    CUSTOM
}

internal enum class SettingsSection(val label: String) {
    SYSTEM("System"),
    DEVICES("Bluetooth & devices"),
    NETWORK("Network & internet"),
    PERSONALIZATION("Personalization"),
    APPS("Apps"),
    ACCOUNTS("Accounts"),
    TIME_LANGUAGE("Time & language"),
    GAMING("Gaming"),
    ACCESSIBILITY("Accessibility"),
    PRIVACY("Privacy & security"),
    UPDATE("Windows Update")
}

internal data class DesktopUserItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val type: UserItemType,
    val content: String = "",
    val createdAt: String = formatPcDateTime(),
    val inRecycleBin: Boolean = false
)

internal data class PcWallpaperOption(
    val id: String,
    val label: String,
    val drawableRes: Int? // null = procedural Windows 11 Bloom Blue wallpaper
)

internal val pcWallpaperOptions = listOf(
    PcWallpaperOption("bloom_blue", "Bloom Blue", null),
    PcWallpaperOption("gamehub_rooftop", "GameHub Rooftop", R.drawable.img_gamehub_wallpaper_1798420143464),
    PcWallpaperOption("horizon_race", "Horizon Race", R.drawable.img_card_horizon_race),
    PcWallpaperOption("coastal_heist", "Coastal Heist", R.drawable.img_hero_coastal_heist),
    PcWallpaperOption("cyber_night", "Cyber Night", R.drawable.img_card_cyber_night),
    PcWallpaperOption("frontier_dusk", "Frontier Dusk", R.drawable.img_card_western_frontier)
)

internal data class DesktopSystemIcon(
    val id: String,
    val label: String,
    val window: DesktopWindow? = null,
    val badgeCount: Int = 0,
    val iconId: String = id,
    val category: String = "Utilities & Tools",
    val onOpen: () -> Unit
)

internal data class RegistryValueEntry(
    val name: String,
    val type: String,
    val data: String
)

internal data class KeyMapBinding(
    val actionId: String,
    val label: String,
    val keyLabel: String,
    val xNorm: Float,
    val yNorm: Float
)

internal val defaultFreeFireKeyMap = listOf(
    KeyMapBinding("move", "Move", "WASD", 0.16f, 0.72f),
    KeyMapBinding("fire", "Fire", "L-Click", 0.84f, 0.68f),
    KeyMapBinding("scope", "Scope", "R-Click", 0.91f, 0.45f),
    KeyMapBinding("jump", "Jump", "Space", 0.92f, 0.78f),
    KeyMapBinding("crouch", "Crouch", "C", 0.78f, 0.84f),
    KeyMapBinding("prone", "Prone", "Z", 0.70f, 0.87f),
    KeyMapBinding("reload", "Reload", "R", 0.81f, 0.34f),
    KeyMapBinding("sprint", "Sprint", "Shift", 0.15f, 0.47f),
    KeyMapBinding("gloo", "Gloo Wall", "G", 0.66f, 0.74f),
    KeyMapBinding("medkit", "Medkit", "4", 0.29f, 0.82f),
    KeyMapBinding("pickup", "Loot / Use", "F", 0.56f, 0.52f),
    KeyMapBinding("weapon1", "Slot 1", "1", 0.75f, 0.14f),
    KeyMapBinding("weapon2", "Slot 2", "2", 0.84f, 0.14f),
    KeyMapBinding("bag", "Bag", "Tab", 0.08f, 0.76f)
)

internal val defaultRegistryTree: Map<String, List<RegistryValueEntry>> = linkedMapOf(
    "Computer\\HKEY_LOCAL_MACHINE\\SOFTWARE\\Microsoft\\Windows\\CurrentVersion\\Policies\\Explorer" to listOf(
        RegistryValueEntry("(Default)", "REG_SZ", "(value not set)"),
        RegistryValueEntry("ForceActiveDesktopOn", "REG_DWORD", "0x00000000 (0)"),
        RegistryValueEntry("NoActiveDesktop", "REG_DWORD", "0x00000001 (1)"),
        RegistryValueEntry("NoActiveDesktopChanges", "REG_DWORD", "0x00000001 (1)"),
        RegistryValueEntry("SettingsPageVisibility", "REG_SZ", "show:all")
    ),
    "Computer\\HKEY_LOCAL_MACHINE\\SOFTWARE\\Microsoft\\Windows NT\\CurrentVersion" to listOf(
        RegistryValueEntry("ProductName", "REG_SZ", "Windows 11 Pro (Demo Rig)"),
        RegistryValueEntry("DisplayVersion", "REG_SZ", "24H2"),
        RegistryValueEntry("CurrentBuild", "REG_SZ", "26100"),
        RegistryValueEntry("EditionID", "REG_SZ", "Professional")
    ),
    "Computer\\HKEY_CURRENT_USER\\Software\\Microsoft\\Windows\\CurrentVersion\\Themes\\Personalize" to listOf(
        RegistryValueEntry("AppsUseLightTheme", "REG_DWORD", "1"),
        RegistryValueEntry("SystemUsesLightTheme", "REG_DWORD", "1"),
        RegistryValueEntry("EnableTransparency", "REG_DWORD", "1"),
        RegistryValueEntry("ColorPrevalence", "REG_DWORD", "0")
    ),
    "Computer\\HKEY_CURRENT_USER\\Software\\PlayVerse\\GamingRig" to listOf(
        RegistryValueEntry("GPU", "REG_SZ", "NVIDIA GeForce RTX 5060"),
        RegistryValueEntry("CPU", "REG_SZ", "AMD Ryzen 7 7800X3D"),
        RegistryValueEntry("GameMode", "REG_DWORD", "1"),
        RegistryValueEntry("TargetFPS", "REG_DWORD", "60")
    ),
    "Computer\\HKEY_CURRENT_CONFIG\\System\\CurrentControlSet\\Control\\Video" to listOf(
        RegistryValueEntry("DriverDesc", "REG_SZ", "Play Verse Virtual Display"),
        RegistryValueEntry("RefreshRate", "REG_DWORD", "120"),
        RegistryValueEntry("HDRSupported", "REG_DWORD", "1")
    ),
    "Computer\\HKEY_USERS\\.DEFAULT\\Control Panel\\Mouse" to listOf(
        RegistryValueEntry("MouseSpeed", "REG_SZ", "1"),
        RegistryValueEntry("MouseThreshold1", "REG_SZ", "6"),
        RegistryValueEntry("TouchIndicator", "REG_DWORD", "1")
    )
)

internal object CloudPcStorage {
    private const val PREFS_NAME = "play_verse_cloud_pc_notes"
    private const val KEY_USER_ITEMS = "desktop_user_items_json"
    private const val KEY_WALLPAPER_IDX = "wallpaper_idx_v2"
    private const val KEY_THEME_MODE = "pc_theme_mode"
    private const val KEY_CURSOR_STYLE = "pc_cursor_style_v2"
    private const val KEY_CURSOR_COLOR = "pc_cursor_color_long"
    private const val KEY_CURSOR_SIZE = "pc_cursor_size_scale"
    private const val KEY_TOUCH_INDICATOR = "pc_touch_indicator"
    private const val KEY_SHOW_ICONS = "pc_show_desktop_icons"
    private const val KEY_PC_NAME = "pc_device_name"
    private const val KEY_FOCUS_ASSIST = "pc_focus_assist"
    private const val KEY_NIGHT_LIGHT = "pc_night_light"
    private const val KEY_GAME_MODE = "pc_game_mode"
    private const val KEY_PINNED_START = "pc_pinned_start_csv"
    private const val KEY_PINNED_TASKBAR = "pc_pinned_taskbar_csv"
    private const val KEY_REGISTRY_JSON = "pc_registry_json_v1"
    private const val KEY_FF_KEYMAP_JSON = "pc_bluestacks_ff_keymap_v1"
    private const val KEY_RDP_HOST = "rdp_host"
    private const val KEY_RDP_PORT = "rdp_port"
    private const val KEY_RDP_USER = "rdp_user"
    private const val KEY_NOTES_LEGACY = "notes_txt"

    val defaultPinnedStartIds = listOf(
        "pc_edge", "pc_chrome", "pc_gtav", "pc_epic", "pc_ubisoft",
        "pc_xbox", "pc_bluestacks", "pc_control_panel", "pc_this_pc", "pc_settings",
        "pc_ms_store", "pc_regedit", "pc_notepad", "pc_terminal", "pc_steam"
    )

    val defaultPinnedTaskbarWindows = listOf(
        DesktopWindow.THIS_PC,
        DesktopWindow.CHROME,
        DesktopWindow.EPIC_GAMES,
        DesktopWindow.XBOX_STORE,
        DesktopWindow.BLUESTACKS,
        DesktopWindow.CONTROL_PANEL,
        DesktopWindow.SETTINGS
    )

    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadUserItems(prefs: SharedPreferences): List<DesktopUserItem> {
        val raw = prefs.getString(KEY_USER_ITEMS, null)
        if (raw.isNullOrBlank()) {
            val legacyNote = prefs.getString(
                KEY_NOTES_LEGACY,
                "Welcome to Play Verse Cloud PC (Windows 11 Demo Rig)!\n\n- Double-tap GTA V to play smoothly right inside this Cloud PC window.\n- Open Settings for all 11 Windows 11 categories, Mouse Pointer & Touch indicator, Night Light & Focus Assist.\n- Open Registry Editor (regedit) to browse & edit Windows policy keys.\n- Open Start Menu > All apps to Pin/Unpin apps to Start or Taskbar.\n"
            ).orEmpty()
            return listOf(
                DesktopUserItem(
                    id = "default_welcome_note",
                    name = "Welcome.txt",
                    type = UserItemType.TEXT_FILE,
                    content = legacyNote
                ),
                DesktopUserItem(
                    id = "default_docs_folder",
                    name = "Documents",
                    type = UserItemType.FOLDER,
                    content = "Local workspace folder"
                )
            )
        }
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        DesktopUserItem(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            name = obj.optString("name", "Untitled"),
                            type = runCatching {
                                UserItemType.valueOf(obj.optString("type", UserItemType.TEXT_FILE.name))
                            }.getOrDefault(UserItemType.TEXT_FILE),
                            content = obj.optString("content", ""),
                            createdAt = obj.optString("createdAt", formatPcDateTime()),
                            inRecycleBin = obj.optBoolean("inRecycleBin", false)
                        )
                    )
                }
            }
        }.getOrElse { emptyList() }
    }

    fun saveUserItems(prefs: SharedPreferences, items: List<DesktopUserItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("type", item.type.name)
                    put("content", item.content)
                    put("createdAt", item.createdAt)
                    put("inRecycleBin", item.inRecycleBin)
                }
            )
        }
        prefs.edit().putString(KEY_USER_ITEMS, arr.toString()).apply()
    }

    fun loadWallpaperIndex(prefs: SharedPreferences): Int =
        prefs.getInt(KEY_WALLPAPER_IDX, 0).coerceIn(0, pcWallpaperOptions.lastIndex)

    fun saveWallpaperIndex(prefs: SharedPreferences, index: Int) {
        prefs.edit().putInt(KEY_WALLPAPER_IDX, index.coerceIn(0, pcWallpaperOptions.lastIndex)).apply()
    }

    fun loadThemeMode(prefs: SharedPreferences): PcThemeMode =
        runCatching { PcThemeMode.valueOf(prefs.getString(KEY_THEME_MODE, PcThemeMode.LIGHT.name)!!) }
            .getOrDefault(PcThemeMode.LIGHT)

    fun saveThemeMode(prefs: SharedPreferences, mode: PcThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun loadCursorStyle(prefs: SharedPreferences): PcCursorStyle =
        runCatching { PcCursorStyle.valueOf(prefs.getString(KEY_CURSOR_STYLE, PcCursorStyle.CUSTOM.name)!!) }
            .getOrDefault(PcCursorStyle.CUSTOM)

    fun saveCursorStyle(prefs: SharedPreferences, style: PcCursorStyle) {
        prefs.edit().putString(KEY_CURSOR_STYLE, style.name).apply()
    }

    fun loadCursorColor(prefs: SharedPreferences): Long =
        prefs.getLong(KEY_CURSOR_COLOR, 0xFFB8FF2C)

    fun saveCursorColor(prefs: SharedPreferences, argb: Long) {
        prefs.edit().putLong(KEY_CURSOR_COLOR, argb).apply()
    }

    fun loadCursorSize(prefs: SharedPreferences): Float =
        prefs.getFloat(KEY_CURSOR_SIZE, 1.0f).coerceIn(0.75f, 2.0f)

    fun saveCursorSize(prefs: SharedPreferences, scale: Float) {
        prefs.edit().putFloat(KEY_CURSOR_SIZE, scale.coerceIn(0.75f, 2.0f)).apply()
    }

    fun loadTouchIndicator(prefs: SharedPreferences): Boolean = prefs.getBoolean(KEY_TOUCH_INDICATOR, true)

    fun saveTouchIndicator(prefs: SharedPreferences, enabled: Boolean) {
        prefs.edit().putBoolean(KEY_TOUCH_INDICATOR, enabled).apply()
    }

    fun loadShowDesktopIcons(prefs: SharedPreferences): Boolean = prefs.getBoolean(KEY_SHOW_ICONS, true)

    fun saveShowDesktopIcons(prefs: SharedPreferences, show: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_ICONS, show).apply()
    }

    fun loadPcName(prefs: SharedPreferences): String =
        prefs.getString(KEY_PC_NAME, "PlayVerse-PC").orEmpty().ifBlank { "PlayVerse-PC" }

    fun savePcName(prefs: SharedPreferences, name: String) {
        prefs.edit().putString(KEY_PC_NAME, name.trim().ifBlank { "PlayVerse-PC" }).apply()
    }

    fun loadFocusAssist(prefs: SharedPreferences): Boolean = prefs.getBoolean(KEY_FOCUS_ASSIST, false)
    fun saveFocusAssist(prefs: SharedPreferences, enabled: Boolean) {
        prefs.edit().putBoolean(KEY_FOCUS_ASSIST, enabled).apply()
    }

    fun loadNightLight(prefs: SharedPreferences): Boolean = prefs.getBoolean(KEY_NIGHT_LIGHT, false)
    fun saveNightLight(prefs: SharedPreferences, enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NIGHT_LIGHT, enabled).apply()
    }

    fun loadGameMode(prefs: SharedPreferences): Boolean = prefs.getBoolean(KEY_GAME_MODE, true)
    fun saveGameMode(prefs: SharedPreferences, enabled: Boolean) {
        prefs.edit().putBoolean(KEY_GAME_MODE, enabled).apply()
    }

    fun loadPinnedStart(prefs: SharedPreferences): List<String> {
        val raw = prefs.getString(KEY_PINNED_START, null) ?: return defaultPinnedStartIds
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            .ifEmpty { defaultPinnedStartIds }
    }

    fun savePinnedStart(prefs: SharedPreferences, ids: List<String>) {
        prefs.edit().putString(KEY_PINNED_START, ids.distinct().joinToString(",")).apply()
    }

    fun loadPinnedTaskbar(prefs: SharedPreferences): List<DesktopWindow> {
        val raw = prefs.getString(KEY_PINNED_TASKBAR, null) ?: return defaultPinnedTaskbarWindows
        return raw.split(",").mapNotNull { token ->
            runCatching { DesktopWindow.valueOf(token.trim()) }.getOrNull()
        }.distinct().ifEmpty { defaultPinnedTaskbarWindows }
    }

    fun savePinnedTaskbar(prefs: SharedPreferences, windows: List<DesktopWindow>) {
        prefs.edit().putString(KEY_PINNED_TASKBAR, windows.distinct().joinToString(",") { it.name }).apply()
    }

    fun loadRegistry(prefs: SharedPreferences): Map<String, List<RegistryValueEntry>> {
        val raw = prefs.getString(KEY_REGISTRY_JSON, null) ?: return defaultRegistryTree
        return runCatching {
            val root = JSONObject(raw)
            linkedMapOf<String, List<RegistryValueEntry>>().apply {
                val keys = root.keys()
                while (keys.hasNext()) {
                    val path = keys.next()
                    val arr = root.getJSONArray(path)
                    put(path, buildList {
                        for (i in 0 until arr.length()) {
                            val obj = arr.getJSONObject(i)
                            add(
                                RegistryValueEntry(
                                    name = obj.optString("name"),
                                    type = obj.optString("type", "REG_SZ"),
                                    data = obj.optString("data")
                                )
                            )
                        }
                    })
                }
            }.ifEmpty { defaultRegistryTree }
        }.getOrElse { defaultRegistryTree }
    }

    fun saveRegistry(prefs: SharedPreferences, tree: Map<String, List<RegistryValueEntry>>) {
        val root = JSONObject()
        tree.forEach { (path, entries) ->
            val arr = JSONArray()
            entries.forEach { e ->
                arr.put(JSONObject().apply {
                    put("name", e.name)
                    put("type", e.type)
                    put("data", e.data)
                })
            }
            root.put(path, arr)
        }
        prefs.edit().putString(KEY_REGISTRY_JSON, root.toString()).apply()
    }

    fun loadKeyMap(prefs: SharedPreferences): List<KeyMapBinding> {
        val raw = prefs.getString(KEY_FF_KEYMAP_JSON, null) ?: return defaultFreeFireKeyMap
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        KeyMapBinding(
                            actionId = obj.optString("id"),
                            label = obj.optString("label"),
                            keyLabel = obj.optString("key"),
                            xNorm = obj.optDouble("x", 0.5).toFloat(),
                            yNorm = obj.optDouble("y", 0.5).toFloat()
                        )
                    )
                }
            }.ifEmpty { defaultFreeFireKeyMap }
        }.getOrElse { defaultFreeFireKeyMap }
    }

    fun saveKeyMap(prefs: SharedPreferences, bindings: List<KeyMapBinding>) {
        val arr = JSONArray()
        bindings.forEach { b ->
            arr.put(JSONObject().apply {
                put("id", b.actionId)
                put("label", b.label)
                put("key", b.keyLabel)
                put("x", b.xNorm.toDouble())
                put("y", b.yNorm.toDouble())
            })
        }
        prefs.edit().putString(KEY_FF_KEYMAP_JSON, arr.toString()).apply()
    }

    fun loadRdpHost(prefs: SharedPreferences): String = prefs.getString(KEY_RDP_HOST, "").orEmpty()
    fun loadRdpPort(prefs: SharedPreferences): String = prefs.getString(KEY_RDP_PORT, "3389").orEmpty()
    fun loadRdpUser(prefs: SharedPreferences): String = prefs.getString(KEY_RDP_USER, "").orEmpty()

    fun saveRdp(prefs: SharedPreferences, host: String, port: String, user: String) {
        prefs.edit()
            .putString(KEY_RDP_HOST, host.trim())
            .putString(KEY_RDP_PORT, port.trim().ifEmpty { "3389" })
            .putString(KEY_RDP_USER, user.trim())
            .apply()
    }
}

internal fun formatPcTime(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
internal fun formatPcDate(): String = SimpleDateFormat("M/d/yyyy", Locale.getDefault()).format(Date())
internal fun formatPcDateTime(): String = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date())
