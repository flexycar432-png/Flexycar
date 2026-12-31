package com.example.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.view.InputDevice
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.cloudpc.CloudPcDisplaySettings
import com.example.data.cloudpc.CloudPcInputDeviceStatus
import com.example.data.cloudpc.CloudPcNotification
import com.example.data.cloudpc.CloudPcSidebarItem
import com.example.data.cloudpc.CloudPcStagedFile
import com.example.data.cloudpc.CloudPcWindowState
import com.example.data.cloudpc.CloudPcWindowType
import com.example.data.cloudpc.WindowDisplayMode
import com.example.data.model.NetworkTestMetrics
import com.example.data.network.NetworkProbe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class CloudPcWorkspaceViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val networkProbe = NetworkProbe()
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    private var nextZIndex = 10

    private val _windows = MutableStateFlow(
        listOf(
            CloudPcWindowState(
                type = CloudPcWindowType.REMOTE_DESKTOP,
                isMinimized = false,
                displayMode = WindowDisplayMode.MAXIMIZED,
                zIndex = nextZIndex++
            )
        )
    )
    val windows: StateFlow<List<CloudPcWindowState>> = _windows.asStateFlow()

    private val _selectedSidebarItem = MutableStateFlow(CloudPcSidebarItem.CLOUD_PC)
    val selectedSidebarItem: StateFlow<CloudPcSidebarItem> = _selectedSidebarItem.asStateFlow()

    private val _startMenuOpen = MutableStateFlow(false)
    val startMenuOpen: StateFlow<Boolean> = _startMenuOpen.asStateFlow()

    private val _notificationCenterOpen = MutableStateFlow(false)
    val notificationCenterOpen: StateFlow<Boolean> = _notificationCenterOpen.asStateFlow()

    private val _sidebarExpanded = MutableStateFlow(true)
    val sidebarExpanded: StateFlow<Boolean> = _sidebarExpanded.asStateFlow()

    private val _splitScreenActive = MutableStateFlow(false)
    val splitScreenActive: StateFlow<Boolean> = _splitScreenActive.asStateFlow()

    private val _displaySettings = MutableStateFlow(loadDisplaySettings())
    val displaySettings: StateFlow<CloudPcDisplaySettings> = _displaySettings.asStateFlow()

    private val _stagedFiles = MutableStateFlow<List<CloudPcStagedFile>>(emptyList())
    val stagedFiles: StateFlow<List<CloudPcStagedFile>> = _stagedFiles.asStateFlow()

    private val _notifications = MutableStateFlow<List<CloudPcNotification>>(emptyList())
    val notifications: StateFlow<List<CloudPcNotification>> = _notifications.asStateFlow()

    private val _inputDevices = MutableStateFlow(detectConnectedInputDevices())
    val inputDevices: StateFlow<CloudPcInputDeviceStatus> = _inputDevices.asStateFlow()

    private val _backendLatencyMs = MutableStateFlow<Int?>(null)
    val backendLatencyMs: StateFlow<Int?> = _backendLatencyMs.asStateFlow()

    private val _speedTestMetrics = MutableStateFlow<NetworkTestMetrics?>(null)
    val speedTestMetrics: StateFlow<NetworkTestMetrics?> = _speedTestMetrics.asStateFlow()

    private val _speedTestStatus = MutableStateFlow<String?>(null)
    val speedTestStatus: StateFlow<String?> = _speedTestStatus.asStateFlow()

    private val _isProbing = MutableStateFlow(false)
    val isProbing: StateFlow<Boolean> = _isProbing.asStateFlow()

    private val _virtualCursorNorm = MutableStateFlow(0.5f to 0.5f)
    val virtualCursorNorm: StateFlow<Pair<Float, Float>> = _virtualCursorNorm.asStateFlow()

    private fun loadDisplaySettings(): CloudPcDisplaySettings {
        val iconSizeName = prefs.getString(KEY_ICON_SIZE, com.example.data.cloudpc.DesktopIconSize.MEDIUM.name)
        val sortByName = prefs.getString(KEY_SORT_BY, com.example.data.cloudpc.DesktopSortBy.NAME.name)
        return CloudPcDisplaySettings(
            desktopScalePercent = prefs.getInt(KEY_SCALE, 125).coerceIn(75, 175),
            targetResolution = prefs.getString(KEY_RESOLUTION, "1920x1080") ?: "1920x1080",
            targetFps = prefs.getInt(KEY_FPS, 60).coerceIn(30, 120),
            displayOrientation = prefs.getString(KEY_ORIENTATION, "Landscape") ?: "Landscape",
            multipleDisplaysMode = prefs.getString(KEY_MULTI_DISPLAY, "Extend these displays") ?: "Extend these displays",
            makeMainDisplay = prefs.getBoolean(KEY_MAIN_DISPLAY, true),
            nightLightEnabled = prefs.getBoolean(KEY_NIGHT_LIGHT, false),
            touchMouseEnabled = prefs.getBoolean(KEY_TOUCH_MOUSE, false),
            virtualKeyboardEnabled = false,
            fullscreenMode = false,
            clipboardSyncEnabled = prefs.getBoolean(KEY_CLIPBOARD_SYNC, true),
            showDesktopIcons = prefs.getBoolean(KEY_DESKTOP_ICONS, true),
            wallpaperPresetId = prefs.getString(KEY_WALLPAPER_ID, com.example.data.cloudpc.CloudPcWallpaperPreset.WIN11_BLOOM.id)
                ?: com.example.data.cloudpc.CloudPcWallpaperPreset.WIN11_BLOOM.id,
            customWallpaperUri = prefs.getString(KEY_CUSTOM_WALLPAPER, null),
            backgroundMode = prefs.getString(KEY_BG_MODE, "Picture") ?: "Picture",
            wallpaperFit = prefs.getString(KEY_WALLPAPER_FIT, "Fill") ?: "Fill",
            solidColorHex = prefs.getLong(KEY_SOLID_COLOR, 0xFF0A2463L),
            isDarkMode = prefs.getBoolean(KEY_DARK_MODE, true),
            transparencyEffects = prefs.getBoolean(KEY_TRANSPARENCY, true),
            accentColorHex = prefs.getLong(KEY_ACCENT_COLOR, 0xFF00A4EFL),
            iconSize = runCatching { com.example.data.cloudpc.DesktopIconSize.valueOf(iconSizeName ?: "") }
                .getOrDefault(com.example.data.cloudpc.DesktopIconSize.MEDIUM),
            sortBy = runCatching { com.example.data.cloudpc.DesktopSortBy.valueOf(sortByName ?: "") }
                .getOrDefault(com.example.data.cloudpc.DesktopSortBy.NAME)
        )
    }

    private fun persistDisplaySettings(settings: CloudPcDisplaySettings) {
        prefs.edit()
            .putInt(KEY_SCALE, settings.desktopScalePercent)
            .putString(KEY_RESOLUTION, settings.targetResolution)
            .putInt(KEY_FPS, settings.targetFps)
            .putString(KEY_ORIENTATION, settings.displayOrientation)
            .putString(KEY_MULTI_DISPLAY, settings.multipleDisplaysMode)
            .putBoolean(KEY_MAIN_DISPLAY, settings.makeMainDisplay)
            .putBoolean(KEY_NIGHT_LIGHT, settings.nightLightEnabled)
            .putBoolean(KEY_TOUCH_MOUSE, settings.touchMouseEnabled)
            .putBoolean(KEY_CLIPBOARD_SYNC, settings.clipboardSyncEnabled)
            .putBoolean(KEY_DESKTOP_ICONS, settings.showDesktopIcons)
            .putString(KEY_WALLPAPER_ID, settings.wallpaperPresetId)
            .putString(KEY_CUSTOM_WALLPAPER, settings.customWallpaperUri)
            .putString(KEY_BG_MODE, settings.backgroundMode)
            .putString(KEY_WALLPAPER_FIT, settings.wallpaperFit)
            .putLong(KEY_SOLID_COLOR, settings.solidColorHex)
            .putBoolean(KEY_DARK_MODE, settings.isDarkMode)
            .putBoolean(KEY_TRANSPARENCY, settings.transparencyEffects)
            .putLong(KEY_ACCENT_COLOR, settings.accentColorHex)
            .putString(KEY_ICON_SIZE, settings.iconSize.name)
            .putString(KEY_SORT_BY, settings.sortBy.name)
            .apply()
    }

    fun selectSidebar(item: CloudPcSidebarItem) {
        _selectedSidebarItem.value = item
        _startMenuOpen.value = false
        when (item) {
            CloudPcSidebarItem.CLOUD_PC -> openOrFocusWindow(CloudPcWindowType.REMOTE_DESKTOP)
            CloudPcSidebarItem.MY_FILES -> openOrFocusWindow(CloudPcWindowType.FILE_EXPLORER)
            CloudPcSidebarItem.MY_APPS -> openOrFocusWindow(CloudPcWindowType.APPS_LAUNCHER)
            CloudPcSidebarItem.SETTINGS -> openOrFocusWindow(CloudPcWindowType.SETTINGS)
            CloudPcSidebarItem.PERFORMANCE -> openOrFocusWindow(CloudPcWindowType.PERFORMANCE)
            CloudPcSidebarItem.STORAGE -> openOrFocusWindow(CloudPcWindowType.STORAGE)
            CloudPcSidebarItem.NEW_CLOUD_PC,
            CloudPcSidebarItem.START_PC,
            CloudPcSidebarItem.SHUT_DOWN,
            CloudPcSidebarItem.RESTART,
            CloudPcSidebarItem.RECONNECT -> { /* Handled with real backend call in Screen */ }
        }
    }

    fun toggleSidebar() {
        _sidebarExpanded.value = !_sidebarExpanded.value
    }

    fun toggleStartMenu() {
        val next = !_startMenuOpen.value
        _startMenuOpen.value = next
        if (next) _notificationCenterOpen.value = false
    }

    fun closeStartMenu() {
        _startMenuOpen.value = false
    }

    fun toggleNotificationCenter() {
        val next = !_notificationCenterOpen.value
        _notificationCenterOpen.value = next
        if (next) {
            _startMenuOpen.value = false
            refreshInputDevices()
        }
    }

    fun closeNotificationCenter() {
        _notificationCenterOpen.value = false
    }

    fun closeOverlays() {
        _startMenuOpen.value = false
        _notificationCenterOpen.value = false
    }

    fun openSettingsCategory(category: com.example.data.cloudpc.WindowsSettingsCategory, maximized: Boolean = false) {
        updateDisplaySettings { it.copy(activeSettingsCategory = category) }
        openOrFocusWindow(CloudPcWindowType.SETTINGS, maximized = maximized)
    }

    fun openOrFocusWindow(type: CloudPcWindowType, maximized: Boolean = false) {
        _startMenuOpen.value = false
        _notificationCenterOpen.value = false
        _windows.update { list ->
            val existing = list.find { it.type == type }
            val z = nextZIndex++
            if (existing != null) {
                list.map {
                    if (it.type == type) {
                        it.copy(
                            isMinimized = false,
                            zIndex = z,
                            displayMode = if (maximized) WindowDisplayMode.MAXIMIZED else it.displayMode
                        )
                    } else {
                        it
                    }
                }
            } else {
                val cascade = (list.size % 4) * 20f
                val mode = if (maximized || _splitScreenActive.value) {
                    if (maximized) WindowDisplayMode.MAXIMIZED else WindowDisplayMode.NORMAL
                } else {
                    WindowDisplayMode.NORMAL
                }
                list + CloudPcWindowState(
                    type = type,
                    isMinimized = false,
                    displayMode = mode,
                    zIndex = z,
                    offsetXDp = 18f + cascade,
                    offsetYDp = 16f + cascade
                )
            }
        }
        if (_splitScreenActive.value) {
            applySplitScreenLayout()
        }
    }

    fun focusWindow(type: CloudPcWindowType) {
        _windows.update { list ->
            val z = nextZIndex++
            list.map {
                if (it.type == type) it.copy(isMinimized = false, zIndex = z) else it
            }
        }
    }

    fun toggleMinimizeFromTaskbar(type: CloudPcWindowType) {
        _windows.update { list ->
            val target = list.find { it.type == type } ?: return@update list
            val topVisible = list.filterNot { it.isMinimized }.maxByOrNull { it.zIndex }
            val shouldMinimize = !target.isMinimized && topVisible?.type == type
            val z = nextZIndex++
            list.map {
                if (it.type == type) {
                    it.copy(
                        isMinimized = shouldMinimize,
                        zIndex = if (shouldMinimize) it.zIndex else z
                    )
                } else {
                    it
                }
            }
        }
    }

    fun minimizeWindow(type: CloudPcWindowType) {
        _windows.update { list ->
            list.map { if (it.type == type) it.copy(isMinimized = true) else it }
        }
    }

    fun toggleMaximizeWindow(type: CloudPcWindowType) {
        _splitScreenActive.value = false
        _windows.update { list ->
            val z = nextZIndex++
            list.map {
                if (it.type == type) {
                    val nextMode = if (it.displayMode == WindowDisplayMode.MAXIMIZED) {
                        WindowDisplayMode.NORMAL
                    } else {
                        WindowDisplayMode.MAXIMIZED
                    }
                    it.copy(displayMode = nextMode, isMinimized = false, zIndex = z)
                } else {
                    it
                }
            }
        }
    }

    fun snapWindow(type: CloudPcWindowType, mode: WindowDisplayMode) {
        _windows.update { list ->
            val z = nextZIndex++
            list.map {
                if (it.type == type) {
                    it.copy(displayMode = mode, isMinimized = false, zIndex = z)
                } else {
                    it
                }
            }
        }
        _splitScreenActive.value = mode == WindowDisplayMode.SPLIT_LEFT || mode == WindowDisplayMode.SPLIT_RIGHT
    }

    fun closeWindow(type: CloudPcWindowType) {
        _windows.update { list -> list.filterNot { it.type == type } }
    }

    fun moveWindow(type: CloudPcWindowType, deltaXDp: Float, deltaYDp: Float) {
        _windows.update { list ->
            list.map {
                if (it.type == type && it.displayMode == WindowDisplayMode.NORMAL) {
                    it.copy(
                        offsetXDp = (it.offsetXDp + deltaXDp).coerceAtLeast(0f),
                        offsetYDp = (it.offsetYDp + deltaYDp).coerceAtLeast(0f)
                    )
                } else {
                    it
                }
            }
        }
    }

    fun resizeWindow(type: CloudPcWindowType, deltaWidthDp: Float, deltaHeightDp: Float) {
        _windows.update { list ->
            list.map {
                if (it.type == type && it.displayMode == WindowDisplayMode.NORMAL) {
                    it.copy(
                        widthDp = (it.widthDp + deltaWidthDp).coerceIn(280f, 1100f),
                        heightDp = (it.heightDp + deltaHeightDp).coerceIn(220f, 800f)
                    )
                } else {
                    it
                }
            }
        }
    }

    fun toggleSplitScreen() {
        val next = !_splitScreenActive.value
        _splitScreenActive.value = next
        if (next) {
            if (_windows.value.filterNot { it.isMinimized }.size < 2) {
                openOrFocusWindow(CloudPcWindowType.APPS_LAUNCHER)
            }
            applySplitScreenLayout()
            pushNotification("Split-Screen Enabled", "Top 2 open windows tiled side by side.")
        } else {
            _windows.update { list ->
                list.map {
                    if (it.displayMode == WindowDisplayMode.SPLIT_LEFT || it.displayMode == WindowDisplayMode.SPLIT_RIGHT) {
                        it.copy(displayMode = WindowDisplayMode.NORMAL)
                    } else {
                        it
                    }
                }
            }
        }
    }

    private fun applySplitScreenLayout() {
        _windows.update { list ->
            val topTwo = list.filterNot { it.isMinimized }
                .sortedByDescending { it.zIndex }
                .take(2)
                .map { it.type }
            list.map { w ->
                when (w.type) {
                    topTwo.getOrNull(0) -> w.copy(displayMode = WindowDisplayMode.SPLIT_RIGHT)
                    topTwo.getOrNull(1) -> w.copy(displayMode = WindowDisplayMode.SPLIT_LEFT)
                    else -> w
                }
            }
        }
    }

    fun updateDisplaySettings(transform: (CloudPcDisplaySettings) -> CloudPcDisplaySettings) {
        _displaySettings.update { current ->
            val next = transform(current)
            persistDisplaySettings(next)
            next
        }
    }

    fun moveVirtualCursor(deltaXNorm: Float, deltaYNorm: Float) {
        _virtualCursorNorm.update { (x, y) ->
            (x + deltaXNorm).coerceIn(0.02f, 0.98f) to (y + deltaYNorm).coerceIn(0.02f, 0.98f)
        }
    }

    fun refreshInputDevices() {
        _inputDevices.value = detectConnectedInputDevices()
    }

    private fun detectConnectedInputDevices(): CloudPcInputDeviceStatus {
        var hasKeyboard = false
        var hasMouse = false
        var hasGamepad = false
        val names = mutableListOf<String>()
        runCatching {
            InputDevice.getDeviceIds().forEach { id ->
                val device = InputDevice.getDevice(id) ?: return@forEach
                if (device.isVirtual) return@forEach
                val sources = device.sources
                val isKeyboard = (sources and InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD &&
                    device.keyboardType == InputDevice.KEYBOARD_TYPE_ALPHABETIC
                val isMouse = (sources and InputDevice.SOURCE_MOUSE) == InputDevice.SOURCE_MOUSE
                val isGamepad = (sources and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
                    (sources and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
                if (isKeyboard || isMouse || isGamepad) {
                    if (isKeyboard) hasKeyboard = true
                    if (isMouse) hasMouse = true
                    if (isGamepad) hasGamepad = true
                    val label = device.name?.trim().orEmpty()
                    if (label.isNotEmpty() && label !in names) names.add(label)
                }
            }
        }
        return CloudPcInputDeviceStatus(
            hasExternalKeyboard = hasKeyboard,
            hasMouse = hasMouse,
            hasGamepad = hasGamepad,
            deviceNames = names
        )
    }

    fun addStagedFile(uri: Uri) {
        val ctx = getApplication<Application>()
        var name = uri.lastPathSegment ?: "Selected file"
        var size: Long? = null
        val mime = ctx.contentResolver.getType(uri) ?: "application/octet-stream"
        runCatching {
            ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (nameIdx >= 0 && !cursor.isNull(nameIdx)) name = cursor.getString(nameIdx)
                        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx)
                    }
                }
        }
        val entry = CloudPcStagedFile(
            uriString = uri.toString(),
            displayName = name,
            sizeBytes = size,
            mimeType = mime,
            addedAtLabel = timeFormat.format(Date())
        )
        _stagedFiles.update { list ->
            listOf(entry) + list.filterNot { it.uriString == entry.uriString }
        }
        pushNotification("File Staged", "$name ready for remote transfer.")
    }

    fun removeStagedFile(uriString: String) {
        _stagedFiles.update { list -> list.filterNot { it.uriString == uriString } }
    }

    fun copyToClipboard(label: String, text: String) {
        val ctx = getApplication<Application>()
        val cb = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cb?.setPrimaryClip(ClipData.newPlainText(label, text))
        pushNotification("Copied to Clipboard", "$label ready to paste on remote PC.")
    }

    fun readClipboardText(): String {
        val ctx = getApplication<Application>()
        val cb = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        return cb?.primaryClip?.getItemAt(0)?.coerceToText(ctx)?.toString().orEmpty()
    }

    fun runRealDiagnostics(backendBaseUrl: String) {
        if (_isProbing.value) return
        viewModelScope.launch {
            _isProbing.value = true
            _speedTestStatus.value = "Measuring real connection..."
            if (backendBaseUrl.isNotBlank()) {
                val pingTarget = "${backendBaseUrl.trimEnd('/')}/health"
                _backendLatencyMs.value = networkProbe.pingServerLatencyMs(pingTarget)
            } else {
                _backendLatencyMs.value = null
            }
            networkProbe.runSpeedTest { _, phase ->
                _speedTestStatus.value = phase
            }.onSuccess { metrics ->
                _speedTestMetrics.value = metrics
                _speedTestStatus.value = "Last checked at ${timeFormat.format(Date())}"
                pushNotification(
                    "Speed Test Complete",
                    "${"%.1f".format(metrics.downloadMbps)} Mbps • ${metrics.pingMs} ms ping"
                )
            }.onFailure { err ->
                _speedTestStatus.value = "Test failed: ${err.localizedMessage ?: "network error"}"
                pushNotification("Speed Test Failed", err.localizedMessage ?: "Unable to measure connection", isWarning = true)
            }
            refreshInputDevices()
            _isProbing.value = false
        }
    }

    fun pushNotification(title: String, detail: String, isWarning: Boolean = false) {
        val item = CloudPcNotification(
            id = UUID.randomUUID().toString(),
            title = title,
            detail = detail,
            timestampLabel = timeFormat.format(Date()),
            isWarning = isWarning
        )
        _notifications.update { (listOf(item) + it).take(30) }
    }

    fun clearNotifications() {
        _notifications.value = emptyList()
    }

    private companion object {
        const val PREFS_NAME = "playverse_cloud_pc_workspace"
        const val KEY_SCALE = "desktop_scale_percent"
        const val KEY_RESOLUTION = "target_resolution"
        const val KEY_FPS = "target_fps"
        const val KEY_ORIENTATION = "display_orientation"
        const val KEY_MULTI_DISPLAY = "multiple_displays_mode"
        const val KEY_MAIN_DISPLAY = "make_main_display"
        const val KEY_NIGHT_LIGHT = "night_light_enabled"
        const val KEY_TOUCH_MOUSE = "touch_mouse_enabled"
        const val KEY_CLIPBOARD_SYNC = "clipboard_sync_enabled"
        const val KEY_DESKTOP_ICONS = "show_desktop_icons"
        const val KEY_WALLPAPER_ID = "wallpaper_preset_id"
        const val KEY_CUSTOM_WALLPAPER = "custom_wallpaper_uri"
        const val KEY_BG_MODE = "background_mode"
        const val KEY_WALLPAPER_FIT = "wallpaper_fit"
        const val KEY_SOLID_COLOR = "solid_color_hex"
        const val KEY_DARK_MODE = "is_dark_mode"
        const val KEY_TRANSPARENCY = "transparency_effects"
        const val KEY_ACCENT_COLOR = "accent_color_hex"
        const val KEY_ICON_SIZE = "desktop_icon_size"
        const val KEY_SORT_BY = "desktop_sort_by"
    }
}
