package com.example.ui.cloudos

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.view.MotionEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.FlashAuto
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

private enum class CameraMode(val label: String) {
    PHOTO("PHOTO"),
    VIDEO("VIDEO")
}

@Composable
internal fun CloudOsCameraApp(
    mediaDir: File,
    onOpenPhotos: (File?) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mainExecutor = remember(context) { ContextCompat.getMainExecutor(context) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasAudioPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var mode by remember { mutableStateOf(CameraMode.PHOTO) }
    var useFrontCamera by remember { mutableStateOf(false) }
    var flashMode by remember { mutableIntStateOf(ImageCapture.FLASH_MODE_OFF) }
    var linearZoom by remember { mutableFloatStateOf(0f) }
    var exposureNormalized by remember { mutableFloatStateOf(0.5f) }
    var statusText by remember { mutableStateOf("Ready") }
    var activeCamera by remember { mutableStateOf<Camera?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    var activeRecording by remember { mutableStateOf<Recording?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var hasBackCamera by remember { mutableStateOf(true) }
    var hasFrontCamera by remember { mutableStateOf(false) }
    var hasFlashHardware by remember { mutableStateOf(false) }
    var minZoomRatio by remember { mutableFloatStateOf(1f) }
    var maxZoomRatio by remember { mutableFloatStateOf(1f) }
    var exposureSupported by remember { mutableStateOf(false) }
    var focusRingOffset by remember { mutableStateOf<Offset?>(null) }
    var latestMediaFile by remember {
        mutableStateOf(mediaDir.listFiles()?.maxByOrNull { it.lastModified() })
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingSeconds = 0
            while (isRecording) {
                delay(1000)
                recordingSeconds += 1
            }
        }
    }

    LaunchedEffect(focusRingOffset) {
        if (focusRingOffset != null) {
            delay(1100)
            focusRingOffset = null
        }
    }

    if (!hasCameraPermission) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = Color(0xFFFFD60A), modifier = Modifier.size(56.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text("Camera Permission Required", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Grant Android camera access to use the real hardware or virtual-device camera preview, photo capture, and video recording.",
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD60A), contentColor = Color.Black),
                modifier = Modifier.testTag("camera_grant_permission_btn")
            ) {
                Text("Enable Camera", fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    val previewView = remember(context) {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(lifecycleOwner, useFrontCamera, mode) {
        val future = ProcessCameraProvider.getInstance(context)
        var providerRef: ProcessCameraProvider? = null
        future.addListener({
            runCatching {
                val provider = future.get()
                providerRef = provider
                hasBackCamera = provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)
                hasFrontCamera = provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)

                val selector = when {
                    useFrontCamera && hasFrontCamera -> CameraSelector.DEFAULT_FRONT_CAMERA
                    hasBackCamera -> CameraSelector.DEFAULT_BACK_CAMERA
                    hasFrontCamera -> CameraSelector.DEFAULT_FRONT_CAMERA
                    else -> null
                }
                if (selector == null) {
                    statusText = "No camera hardware available on this virtual device"
                    return@runCatching
                }

                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val imgCap = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .setFlashMode(flashMode)
                    .build()
                val recorder = Recorder.Builder()
                    .setQualitySelector(QualitySelector.from(Quality.HD))
                    .build()
                val vidCap = VideoCapture.withOutput(recorder)

                provider.unbindAll()
                val camera = if (mode == CameraMode.PHOTO) {
                    provider.bindToLifecycle(lifecycleOwner, selector, preview, imgCap)
                } else {
                    provider.bindToLifecycle(lifecycleOwner, selector, preview, vidCap)
                }

                activeCamera = camera
                imageCapture = imgCap
                videoCapture = vidCap
                hasFlashHardware = camera.cameraInfo.hasFlashUnit()
                val z = camera.cameraInfo.zoomState.value
                minZoomRatio = z?.minZoomRatio ?: 1f
                maxZoomRatio = z?.maxZoomRatio ?: 1f
                val expRange = camera.cameraInfo.exposureState.exposureCompensationRange
                exposureSupported = expRange.upper > expRange.lower
                statusText = if (hasFlashHardware) {
                    "Camera ready (${"%.1f".format(minZoomRatio)}x–${"%.1f".format(maxZoomRatio)}x)"
                } else {
                    "Camera ready • Flash unsupported on this lens"
                }
            }.onFailure { err ->
                statusText = "Camera init failed: ${err.localizedMessage ?: "Unsupported hardware"}"
            }
        }, mainExecutor)

        onDispose {
            activeRecording?.stop()
            activeRecording = null
            isRecording = false
            runCatching { providerRef?.unbindAll() }
        }
    }

    fun capturePhoto() {
        val cap = imageCapture ?: return
        mediaDir.mkdirs()
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val outFile = File(mediaDir, "IMG_$stamp.jpg")
        val opts = ImageCapture.OutputFileOptions.Builder(outFile).build()
        cap.flashMode = if (hasFlashHardware) flashMode else ImageCapture.FLASH_MODE_OFF
        statusText = "Capturing..."
        cap.takePicture(opts, mainExecutor, object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                latestMediaFile = outFile
                statusText = "Saved ${outFile.name}"
            }

            override fun onError(exception: ImageCaptureException) {
                statusText = "Capture failed: ${exception.message}"
            }
        })
    }

    fun toggleVideoRecording() {
        if (isRecording) {
            activeRecording?.stop()
            activeRecording = null
            isRecording = false
            return
        }
        val vc = videoCapture ?: return
        mediaDir.mkdirs()
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val outFile = File(mediaDir, "VID_$stamp.mp4")
        val outOpts = FileOutputOptions.Builder(outFile).build()
        var pending = vc.output.prepareRecording(context, outOpts)
        if (hasAudioPermission) {
            pending = pending.withAudioEnabled()
        }
        activeRecording = pending.start(mainExecutor) { event ->
            when (event) {
                is VideoRecordEvent.Start -> {
                    isRecording = true
                    statusText = if (hasAudioPermission) "Recording video + audio" else "Recording video (mic not granted)"
                }
                is VideoRecordEvent.Finalize -> {
                    isRecording = false
                    if (!event.hasError()) {
                        latestMediaFile = outFile
                        statusText = "Saved ${outFile.name}"
                    } else {
                        statusText = "Video error: ${event.cause?.localizedMessage ?: event.error}"
                    }
                }
            }
        }
    }

    val density = LocalDensity.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Top Camera Bar (Flash, Status, Camera Switch)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0A0A0C))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (!hasFlashHardware) {
                        statusText = "No flash unit on active camera"
                        return@IconButton
                    }
                    flashMode = when (flashMode) {
                        ImageCapture.FLASH_MODE_OFF -> ImageCapture.FLASH_MODE_ON
                        ImageCapture.FLASH_MODE_ON -> ImageCapture.FLASH_MODE_AUTO
                        else -> ImageCapture.FLASH_MODE_OFF
                    }
                    if (mode == CameraMode.VIDEO) {
                        activeCamera?.cameraControl?.enableTorch(flashMode == ImageCapture.FLASH_MODE_ON)
                    }
                },
                modifier = Modifier.testTag("camera_flash_btn")
            ) {
                Icon(
                    imageVector = when (flashMode) {
                        ImageCapture.FLASH_MODE_ON -> Icons.Rounded.FlashOn
                        ImageCapture.FLASH_MODE_AUTO -> Icons.Rounded.FlashAuto
                        else -> Icons.Rounded.FlashOff
                    },
                    contentDescription = "Flash mode",
                    tint = if (!hasFlashHardware) Color.Gray else if (flashMode == ImageCapture.FLASH_MODE_OFF) Color.White else Color(0xFFFFD60A)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                if (isRecording) {
                    Surface(shape = RoundedCornerShape(999.dp), color = Color(0xFFFF453A)) {
                        Text(
                            text = "REC %02d:%02d".format(recordingSeconds / 60, recordingSeconds % 60),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                } else {
                    Text(
                        text = statusText,
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }

            IconButton(
                onClick = {
                    if (hasFrontCamera && hasBackCamera) {
                        useFrontCamera = !useFrontCamera
                    } else {
                        statusText = "Only one camera lens detected on this device"
                    }
                },
                modifier = Modifier.testTag("camera_switch_lens_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Cameraswitch,
                    contentDescription = "Switch camera",
                    tint = if (hasFrontCamera && hasBackCamera) Color.White else Color.Gray
                )
            }
        }

        // Live CameraX Preview + Tap-to-Focus Ring
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.Black)
        ) {
            AndroidView(
                factory = {
                    previewView.setOnTouchListener { view, event ->
                        if (event.action == MotionEvent.ACTION_UP) {
                            val cam = activeCamera ?: return@setOnTouchListener true
                            val factory = previewView.meteringPointFactory
                            val pt = factory.createPoint(event.x, event.y)
                            val action = FocusMeteringAction.Builder(pt, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE)
                                .setAutoCancelDuration(3, TimeUnit.SECONDS)
                                .build()
                            cam.cameraControl.startFocusAndMetering(action)
                            focusRingOffset = Offset(event.x, event.y)
                            view.performClick()
                        }
                        true
                    }
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )

            focusRingOffset?.let { pt ->
                val ringPx = with(density) { 64.dp.toPx() }
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (pt.x - ringPx / 2f).roundToInt(),
                                (pt.y - ringPx / 2f).roundToInt()
                            )
                        }
                        .size(64.dp)
                        .border(1.8.dp, Color(0xFFFFD60A), RoundedCornerShape(10.dp))
                )
            }

            // Zoom & Exposure quick controls overlay at bottom of viewfinder
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val zoomSteps = listOf("1x" to 0f, "2x" to 0.35f, "Max" to 1f)
                    zoomSteps.forEach { (label, frac) ->
                        val active = kotlin.math.abs(linearZoom - frac) < 0.12f
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) Color(0xFFFFD60A) else Color.Black.copy(alpha = 0.55f),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    linearZoom = frac
                                    activeCamera?.cameraControl?.setLinearZoom(frac)
                                }
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.Black else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    if (maxZoomRatio > minZoomRatio + 0.05f) {
                        Slider(
                            value = linearZoom,
                            onValueChange = {
                                linearZoom = it
                                activeCamera?.cameraControl?.setLinearZoom(it)
                            },
                            colors = SliderDefaults.colors(thumbColor = Color(0xFFFFD60A), activeTrackColor = Color(0xFFFFD60A)),
                            modifier = Modifier.weight(1f).padding(start = 8.dp)
                        )
                    }
                }
                if (exposureSupported) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("EXP", color = Color(0xFFFFD60A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Slider(
                            value = exposureNormalized,
                            onValueChange = { frac ->
                                exposureNormalized = frac
                                val range = activeCamera?.cameraInfo?.exposureState?.exposureCompensationRange
                                if (range != null && range.upper > range.lower) {
                                    val idx = (range.lower + frac * (range.upper - range.lower)).roundToInt()
                                    activeCamera?.cameraControl?.setExposureCompensationIndex(idx)
                                }
                            },
                            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color(0xFFFFD60A)),
                            modifier = Modifier.weight(1f).padding(start = 8.dp)
                        )
                    }
                }
            }
        }

        // Mode Switcher (PHOTO / VIDEO) & Shutter Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0A0A0C))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                CameraMode.entries.forEach { m ->
                    val selected = mode == m
                    Text(
                        text = m.label,
                        color = if (selected) Color(0xFFFFD60A) else Color.White.copy(alpha = 0.65f),
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                if (!isRecording) {
                                    mode = m
                                    if (m == CameraMode.VIDEO && !hasAudioPermission) {
                                        audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Gallery Thumbnail
                val thumbBmp = remember(latestMediaFile) {
                    val f = latestMediaFile
                    if (f != null && f.exists() && f.name.endsWith(".jpg", ignoreCase = true)) {
                        runCatching {
                            BitmapFactory.decodeFile(f.absolutePath, BitmapFactory.Options().apply { inSampleSize = 4 })
                        }.getOrNull()
                    } else null
                }
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1C1C1E))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .clickable { onOpenPhotos(latestMediaFile) }
                        .testTag("camera_open_photos_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    if (thumbBmp != null) {
                        Image(
                            bitmap = thumbBmp.asImageBitmap(),
                            contentDescription = "Latest photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Photos", tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }

                // Shutter / Record Button
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .border(3.dp, Color.White, CircleShape)
                        .padding(5.dp)
                        .clip(CircleShape)
                        .background(
                            if (mode == CameraMode.VIDEO) Color(0xFFFF453A) else Color.White
                        )
                        .clickable {
                            if (mode == CameraMode.PHOTO) capturePhoto() else toggleVideoRecording()
                        }
                        .testTag("camera_shutter_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isRecording) {
                        Icon(Icons.Rounded.Stop, contentDescription = "Stop recording", tint = Color.White, modifier = Modifier.size(28.dp))
                    } else if (mode == CameraMode.VIDEO) {
                        Icon(Icons.Rounded.Videocam, contentDescription = "Record video", tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }

                Spacer(modifier = Modifier.size(52.dp))
            }
        }
    }
}
