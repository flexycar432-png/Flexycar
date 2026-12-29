package com.example.ui.cloudos

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class PhotoCropPreset(val label: String, val ratio: Float?) {
    ORIGINAL("Original", null),
    SQUARE("1:1", 1f),
    FOUR_THREE("4:3", 4f / 3f),
    SIXTEEN_NINE("16:9", 16f / 9f)
}

private enum class PhotoFilterPreset(val label: String) {
    NONE("Original"),
    VIVID("Vivid"),
    MONO("Mono"),
    NOIR("Noir"),
    WARM("Titanium"),
    COOL("Chrome")
}

@Composable
internal fun CloudOsPhotosApp(
    mediaDir: File,
    initialFile: File?,
    isDark: Boolean,
    onOpenCamera: () -> Unit
) {
    val context = LocalContext.current
    val bg = if (isDark) Color(0xFF000000) else Color(0xFFF2F2F7)
    val card = if (isDark) Color(0xFF1C1C1E) else Color.White
    val fg = if (isDark) Color.White else Color.Black
    val sub = if (isDark) Color(0xFF98989D) else Color(0xFF6C6C70)

    var refreshTick by remember { mutableIntStateOf(0) }
    val mediaFiles = remember(mediaDir, refreshTick) {
        mediaDir.mkdirs()
        mediaDir.listFiles()
            ?.filter { it.isFile && (it.name.endsWith(".jpg", true) || it.name.endsWith(".png", true) || it.name.endsWith(".mp4", true)) }
            ?.sortedByDescending { it.lastModified() }
            .orEmpty()
    }

    var selectedFile by remember(initialFile) { mutableStateOf(initialFile?.takeIf { it.exists() }) }
    var editorNotice by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                mediaDir.mkdirs()
                val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                val dest = File(mediaDir, "IMPORT_$stamp.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dest).use { output -> input.copyTo(output) }
                }
                refreshTick += 1
                selectedFile = dest
                editorNotice = "Imported photo into Cloud OS Gallery"
            }.onFailure {
                editorNotice = "Could not import selected photo"
            }
        }
    }

    val activeFile = selectedFile
    if (activeFile != null && activeFile.exists()) {
        if (activeFile.name.endsWith(".mp4", true)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bg)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { selectedFile = null }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Photos", tint = fg)
                    }
                    Text(activeFile.name, color = fg, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                }
                Surface(shape = RoundedCornerShape(18.dp), color = card, modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = Color(0xFF0A84FF), modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Recorded Video (${activeFile.length() / 1024} KB)", color = fg, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", activeFile)
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(uri, "video/mp4")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                runCatching { context.startActivity(intent) }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF))
                        ) {
                            Text("Play Video", color = Color.White)
                        }
                    }
                }
            }
            return
        }

        // Photo Viewer & Real Non-Destructive Editor
        val sourceBitmap = remember(activeFile) {
            runCatching {
                val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                BitmapFactory.decodeFile(activeFile.absolutePath, opts)
            }.getOrNull()
        }

        var cropPreset by remember(activeFile) { mutableStateOf(PhotoCropPreset.ORIGINAL) }
        var filterPreset by remember(activeFile) { mutableStateOf(PhotoFilterPreset.NONE) }
        var brightness by remember(activeFile) { mutableFloatStateOf(0f) }
        var contrast by remember(activeFile) { mutableFloatStateOf(1f) }
        var exposure by remember(activeFile) { mutableFloatStateOf(0f) }
        var saturation by remember(activeFile) { mutableFloatStateOf(1f) }

        val previewBitmap = remember(sourceBitmap, cropPreset, filterPreset, brightness, contrast, exposure, saturation) {
            sourceBitmap?.let { src ->
                applyPhotoEdits(src, cropPreset, filterPreset, brightness, contrast, exposure, saturation)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { selectedFile = null }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = fg)
                }
                Text("Photo Editor", color = fg, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Row {
                    IconButton(onClick = {
                        val bmp = previewBitmap ?: return@IconButton
                        runCatching {
                            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                            val out = File(mediaDir, "EDIT_$stamp.jpg")
                            FileOutputStream(out).use { fos -> bmp.compress(Bitmap.CompressFormat.JPEG, 92, fos) }
                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", out)
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "image/jpeg"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(share, "Share Photo").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        }
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share photo", tint = Color(0xFF0A84FF))
                    }
                    IconButton(onClick = {
                        activeFile.delete()
                        selectedFile = null
                        refreshTick += 1
                    }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete photo", tint = Color(0xFFFF453A))
                    }
                }
            }

            editorNotice?.let { msg ->
                Text(msg, color = Color(0xFF30D158), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (previewBitmap != null) {
                    Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = "Edited photo preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text("Unable to decode image", color = Color.Gray)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Crop Presets
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Crop, contentDescription = null, tint = Color(0xFF0A84FF), modifier = Modifier.size(18.dp))
                    Text("Crop", color = fg, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PhotoCropPreset.entries) { preset ->
                        val active = cropPreset == preset
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) Color(0xFF0A84FF) else card,
                            border = BorderStroke(0.8.dp, sub.copy(alpha = 0.25f)),
                            modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable { cropPreset = preset }
                        ) {
                            Text(
                                text = preset.label,
                                color = if (active) Color.White else fg,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // Color Filters
                Text("Color Filters", color = fg, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PhotoFilterPreset.entries) { preset ->
                        val active = filterPreset == preset
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) Color(0xFFFF9F0A) else card,
                            border = BorderStroke(0.8.dp, sub.copy(alpha = 0.25f)),
                            modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable { filterPreset = preset }
                        ) {
                            Text(
                                text = preset.label,
                                color = if (active) Color.Black else fg,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // Adjustments
                Surface(shape = RoundedCornerShape(14.dp), color = card, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        EditorSlider("Brightness", brightness, -0.45f..0.45f, fg) { brightness = it }
                        EditorSlider("Contrast", contrast, 0.5f..1.8f, fg) { contrast = it }
                        EditorSlider("Exposure", exposure, -0.45f..0.45f, fg) { exposure = it }
                        EditorSlider("Saturation", saturation, 0f..2f, fg) { saturation = it }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            cropPreset = PhotoCropPreset.ORIGINAL
                            filterPreset = PhotoFilterPreset.NONE
                            brightness = 0f
                            contrast = 1f
                            exposure = 0f
                            saturation = 1f
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Reset", color = fg)
                    }
                    Button(
                        onClick = {
                            val bmp = previewBitmap ?: return@Button
                            runCatching {
                                val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                                val saved = File(mediaDir, "EDIT_$stamp.jpg")
                                FileOutputStream(saved).use { fos -> bmp.compress(Bitmap.CompressFormat.JPEG, 94, fos) }
                                refreshTick += 1
                                selectedFile = saved
                                editorNotice = "Saved ${saved.name}"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF30D158), contentColor = Color.Black),
                        modifier = Modifier.weight(1.4f).height(48.dp).testTag("photo_editor_save_btn")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Edited Copy", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    // Main Photos Grid
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Photos (${mediaFiles.size})", color = fg, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text("Session Camera Captures & Imported Photos", color = sub, fontSize = 11.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.testTag("photos_pick_media_btn")
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Import Photo", tint = Color(0xFF0A84FF))
                }
                IconButton(onClick = onOpenCamera) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = "Open Camera", tint = Color(0xFFFFD60A))
                }
            }
        }

        editorNotice?.let {
            Text(it, color = Color(0xFF30D158), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }

        if (mediaFiles.isEmpty()) {
            Surface(shape = RoundedCornerShape(18.dp), color = card, modifier = Modifier.fillMaxWidth().weight(1f)) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = sub, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("No Photos Yet", color = fg, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Take a photo with CameraX or import from your Android gallery using the zero-permission Photo Picker.",
                        color = sub,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = onOpenCamera, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF))) {
                            Text("Open Camera", color = Color.White)
                        }
                        OutlinedButton(onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }) {
                            Text("Import Photo", color = fg)
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(mediaFiles, key = { it.absolutePath }) { file ->
                    val isVideo = file.name.endsWith(".mp4", true)
                    val thumb = remember(file.absolutePath) {
                        if (!isVideo) {
                            runCatching {
                                BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = 4 })
                            }.getOrNull()
                        } else null
                    }
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(card)
                            .border(0.6.dp, sub.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                            .clickable { selectedFile = file },
                        contentAlignment = Alignment.Center
                    ) {
                        if (thumb != null) {
                            Image(
                                bitmap = thumb.asImageBitmap(),
                                contentDescription = file.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Rounded.PlayCircle, contentDescription = file.name, tint = Color(0xFF0A84FF), modifier = Modifier.size(32.dp))
                                Text("VIDEO", color = fg, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    fg: Color,
    onValueChange: (Float) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = fg, fontSize = 11.sp, modifier = Modifier.width(76.dp))
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color(0xFF0A84FF)),
            modifier = Modifier.weight(1f)
        )
    }
}

private fun applyPhotoEdits(
    src: Bitmap,
    cropPreset: PhotoCropPreset,
    filter: PhotoFilterPreset,
    brightness: Float,
    contrast: Float,
    exposure: Float,
    saturation: Float
): Bitmap {
    val ratio = cropPreset.ratio
    val cropped = if (ratio == null) {
        src
    } else {
        val currentRatio = src.width.toFloat() / src.height.toFloat().coerceAtLeast(1f)
        val (cw, ch) = if (currentRatio > ratio) {
            (src.height * ratio).toInt().coerceAtLeast(1) to src.height
        } else {
            src.width to (src.width / ratio).toInt().coerceAtLeast(1)
        }
        val x = ((src.width - cw) / 2).coerceAtLeast(0)
        val y = ((src.height - ch) / 2).coerceAtLeast(0)
        Bitmap.createBitmap(src, x, y, cw.coerceAtMost(src.width - x), ch.coerceAtMost(src.height - y))
    }

    val out = Bitmap.createBitmap(cropped.width, cropped.height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    val matrix = ColorMatrix()

    // Base saturation
    val satMatrix = ColorMatrix().apply { setSaturation(saturation) }
    matrix.postConcat(satMatrix)

    // Filter matrix
    when (filter) {
        PhotoFilterPreset.NONE -> Unit
        PhotoFilterPreset.VIVID -> matrix.postConcat(ColorMatrix().apply { setSaturation(1.45f) })
        PhotoFilterPreset.MONO -> matrix.postConcat(ColorMatrix().apply { setSaturation(0f) })
        PhotoFilterPreset.NOIR -> {
            matrix.postConcat(ColorMatrix().apply { setSaturation(0f) })
            matrix.postConcat(
                ColorMatrix(
                    floatArrayOf(
                        1.35f, 0f, 0f, 0f, -25f,
                        0f, 1.35f, 0f, 0f, -25f,
                        0f, 0f, 1.35f, 0f, -25f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        }
        PhotoFilterPreset.WARM -> matrix.postConcat(
            ColorMatrix(
                floatArrayOf(
                    1.12f, 0f, 0f, 0f, 10f,
                    0f, 1.03f, 0f, 0f, 4f,
                    0f, 0f, 0.90f, 0f, -8f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        PhotoFilterPreset.COOL -> matrix.postConcat(
            ColorMatrix(
                floatArrayOf(
                    0.92f, 0f, 0f, 0f, -6f,
                    0f, 1.02f, 0f, 0f, 4f,
                    0f, 0f, 1.16f, 0f, 12f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }

    // Brightness + Exposure + Contrast
    val shift = (brightness + exposure) * 255f
    val c = contrast
    val t = 128f * (1f - c) + shift
    matrix.postConcat(
        ColorMatrix(
            floatArrayOf(
                c, 0f, 0f, 0f, t,
                0f, c, 0f, 0f, t,
                0f, 0f, c, 0f, t,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )

    val paint = Paint().apply { colorFilter = ColorMatrixColorFilter(matrix) }
    canvas.drawBitmap(cropped, 0f, 0f, paint)
    return out
}
