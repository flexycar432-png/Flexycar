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
    MY_GAMES("Games Library"),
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
    BLUE_GREEN,
    CLASSIC_WHITE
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
    val onOpen: () -> Unit
)

internal object CloudPcStorage {
    private const val PREFS_NAME = "play_verse_cloud_pc_notes"
    private const val KEY_USER_ITEMS = "desktop_user_items_json"
    private const val KEY_WALLPAPER_IDX = "wallpaper_idx_v2"
    private const val KEY_THEME_MODE = "pc_theme_mode"
    private const val KEY_CURSOR_STYLE = "pc_cursor_style"
    private const val KEY_SHOW_ICONS = "pc_show_desktop_icons"
    private const val KEY_RDP_HOST = "rdp_host"
    private const val KEY_RDP_PORT = "rdp_port"
    private const val KEY_RDP_USER = "rdp_user"
    private const val KEY_NOTES_LEGACY = "notes_txt"

    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadUserItems(prefs: SharedPreferences): List<DesktopUserItem> {
        val raw = prefs.getString(KEY_USER_ITEMS, null)
        if (raw.isNullOrBlank()) {
            val legacyNote = prefs.getString(
                KEY_NOTES_LEGACY,
                "Welcome to Play Verse Cloud PC!\n\n- Chrome, Edge & YouTube open RIGHT INSIDE this desktop window.\n- Right-click (or long-press) the desktop for Refresh, New Folder & New Text File.\n- Open Settings for full Windows 11 Light/Dark theme, Wallpaper, Cursor, Sound, System & Network options.\n"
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
        runCatching { PcCursorStyle.valueOf(prefs.getString(KEY_CURSOR_STYLE, PcCursorStyle.BLUE_GREEN.name)!!) }
            .getOrDefault(PcCursorStyle.BLUE_GREEN)

    fun saveCursorStyle(prefs: SharedPreferences, style: PcCursorStyle) {
        prefs.edit().putString(KEY_CURSOR_STYLE, style.name).apply()
    }

    fun loadShowDesktopIcons(prefs: SharedPreferences): Boolean = prefs.getBoolean(KEY_SHOW_ICONS, true)

    fun saveShowDesktopIcons(prefs: SharedPreferences, show: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_ICONS, show).apply()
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
