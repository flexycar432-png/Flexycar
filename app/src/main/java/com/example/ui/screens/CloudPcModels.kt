package com.example.ui.screens

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.ui.graphics.Color
import com.example.R
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

internal enum class DesktopWindow(val title: String) {
    THIS_PC("This PC — Demo Cloud PC"),
    RECYCLE_BIN("Recycle Bin"),
    STORE("Microsoft Store & Apps"),
    CHROME("Google Chrome — Web Hub"),
    EDGE("Microsoft Edge — Cloud Hub"),
    NOTEPAD("Notepad"),
    CALCULATOR("Calculator"),
    MY_GAMES("My Games Library"),
    RDP("Windows 10/11 RDP Connection"),
    TASK_MANAGER("Task Manager & Network"),
    SETTINGS("Settings — Personalization")
}

internal enum class UserItemType {
    FOLDER,
    TEXT_FILE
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
    val drawableRes: Int? // null = procedural Windows 11-style Bloom Blue Canvas wallpaper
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
    val accent: Color,
    val window: DesktopWindow? = null,
    val badgeCount: Int = 0,
    val onOpen: () -> Unit
)

internal object CloudPcStorage {
    private const val PREFS_NAME = "play_verse_cloud_pc_notes"
    private const val KEY_USER_ITEMS = "desktop_user_items_json"
    private const val KEY_WALLPAPER_IDX = "wallpaper_idx_v2"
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
                "Play Verse Cloud PC — Notepad\n\n- Right-click (or long-press) the desktop for Refresh, New Folder, and New Text File!\n- Drag deleted files from the desktop into Recycle Bin.\n- Use Win RDP to connect a real Windows 10/11 PC or cloud VM.\n"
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
internal fun formatPcDate(): String = SimpleDateFormat("MMM d", Locale.getDefault()).format(Date())
internal fun formatPcDateTime(): String = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date())
