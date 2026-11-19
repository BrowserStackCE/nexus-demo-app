package com.demobank.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import android.util.Size
import androidx.activity.compose.BackHandler
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.UseCase
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.demobank.app.ui.camera.AnalysisFrameFeed
import com.demobank.app.ui.camera.CameraInjectionPreview
import com.demobank.app.ui.camera.PreviewVideoRecorder
import com.demobank.app.ui.camera.injectionResolutionSelector
import com.demobank.app.ui.demo.captureLocator
import com.demobank.app.ui.testing.TestTags
import com.demobank.app.ui.testing.testHook
import kotlinx.coroutines.delay
import java.io.File
import java.util.concurrent.Executors

/**
 * In-app CameraX still capture. Back / injection failure returns to the
 * Capture image / Upload gallery page — never pops onboarding.
 *
 * Capture is enabled when the preview is ready — STREAMING on real devices, or
 * after CameraX bind + layout on BrowserStack (mock cameras often skip STREAMING).
 */
@Composable
fun CameraXCaptureScreen(
    sessionKey: Any = Unit,
    onCaptured: (Uri) -> Unit,
    onCancel: () -> Unit,
    onFailed: (String) -> Unit = { onCancel() }
) {
    val context = LocalContext.current
    val imageCapture = remember(sessionKey) {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .setResolutionSelector(injectionResolutionSelector())
            .build()
    }
    val useCases = remember(sessionKey, imageCapture) { arrayOf<UseCase>(imageCapture) }
    var previewReady by remember(sessionKey) { mutableStateOf(false) }
    var error by remember(sessionKey) { mutableStateOf<String?>(null) }
    var capturing by remember(sessionKey) { mutableStateOf(false) }
    val mainExecutor = ContextCompat.getMainExecutor(context)

    BackHandler { onCancel() }

    fun takePhoto() {
        capturing = true
        error = null
        val photoFile = File(
            File(context.cacheDir, "images").apply { mkdirs() },
            "capture_${System.currentTimeMillis()}.jpg"
        )
        val output = ImageCapture.OutputFileOptions.Builder(photoFile).build()
        imageCapture.takePicture(
            output,
            mainExecutor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    capturing = false
                    val uri = outputFileResults.savedUri ?: Uri.fromFile(photoFile)
                    onCaptured(uri)
                }

                override fun onError(exception: ImageCaptureException) {
                    capturing = false
                    onFailed(exception.message ?: "Capture failed")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            CameraInjectionPreview(
                modifier = Modifier.fillMaxSize(),
                sessionKey = sessionKey,
                useCases = useCases,
                onPreviewReadyChanged = { previewReady = it },
                onBindError = { message ->
                    if (message != null) onFailed(message) else error = null
                }
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(24.dp)
        ) {
            if (error != null) {
                Text(text = error.orEmpty(), color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
            }
            Button(
                onClick = { takePhoto() },
                enabled = previewReady && !capturing,
                modifier = Modifier
                    .fillMaxWidth()
                    .captureLocator()
            ) {
                Text(
                    when {
                        capturing -> "Capturing…"
                        !previewReady -> "Waiting for camera…"
                        else -> "Capture"
                    }
                )
            }
            TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel")
            }
        }
    }
}

/** Shortest clip we let the user stop, so the MP4 always has real content. */
private const val MIN_RECORDING_NANOS = 1_500_000_000L

/**
 * In-app video capture for BrowserStack video injection.
 *
 * BrowserStack's CameraX mock doesn't feed a VideoCapture encoder (Finalize
 * ERROR_NO_VALID_DATA) and only draws on the preview when the Camera Preview beta
 * toggle is on. Its ImageReader hooks — the path image injection uses — deliver the
 * injected frames to ImageAnalysis, so those frames are shown over the preview and
 * recorded by [PreviewVideoRecorder] (falling back to the preview TextureView).
 */
@Composable
fun CameraXVideoCaptureScreen(
    sessionKey: Any = Unit,
    onCaptured: (Uri) -> Unit,
    onCancel: () -> Unit,
    onFailed: (String) -> Unit = { onCancel() }
) {
    val context = LocalContext.current
    val feed = remember(sessionKey) { AnalysisFrameFeed() }
    val analysisExecutor = remember(sessionKey) { Executors.newSingleThreadExecutor() }
    val imageAnalysis = remember(sessionKey) {
        ImageAnalysis.Builder()
            .setResolutionSelector(
                ResolutionSelector.Builder()
                    .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
                    .setResolutionStrategy(
                        ResolutionStrategy(
                            Size(640, 480),
                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                        )
                    )
                    .build()
            )
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .also { it.setAnalyzer(analysisExecutor, feed.analyzer) }
    }
    val useCases = remember(sessionKey, imageAnalysis) { arrayOf<UseCase>(imageAnalysis) }
    var feedFrame by remember(sessionKey) { mutableStateOf<Bitmap?>(null) }
    var feedFrames by remember(sessionKey) { mutableStateOf(0) }
    var previewView by remember(sessionKey) { mutableStateOf<PreviewView?>(null) }
    var previewReady by remember(sessionKey) { mutableStateOf(false) }
    var previewStreaming by remember(sessionKey) { mutableStateOf(false) }
    var rotationDegrees by remember(sessionKey) {
        mutableStateOf(com.demobank.app.ui.camera.VideoOrientation.degrees)
    }
    var recorder by remember(sessionKey) { mutableStateOf<PreviewVideoRecorder?>(null) }
    var recordedNanos by remember(sessionKey) { mutableStateOf(0L) }
    var error by remember(sessionKey) { mutableStateOf<String?>(null) }
    val isRecording = recorder != null

    fun cancel() {
        recorder?.stop()
        recorder = null
        onCancel()
    }

    BackHandler { cancel() }

    DisposableEffect(sessionKey) {
        onDispose {
            recorder?.stop()
            imageAnalysis.clearAnalyzer()
            analysisExecutor.shutdown()
        }
    }

    // Mirror the injected (ImageAnalysis) feed on screen ~30 fps.
    LaunchedEffect(sessionKey) {
        while (true) {
            feedFrame = feed.latest.takeIf { feed.isLive }
            feedFrames = feed.frameCount
            delay(33)
        }
    }

    val feedLive = feedFrame != null

    // BrowserStack only loads the injected MP4 into its mock camera once it's pushed; until then
    // its ImageReader hook fails and leaks buffers, freezing the session. Reopen the camera every
    // few seconds while no frames arrive so the video is picked up as soon as it's injected.
    var cameraRestarts by remember(sessionKey) { mutableStateOf(0) }
    // The preview surface showing the injected video (STREAMING) is a valid source too: the recorder
    // falls back to the preview TextureView when ImageAnalysis frames aren't delivered. Don't keep
    // tearing down a preview that already works, and stop auto-reconnecting after a few attempts.
    val autoRestartsExhausted = cameraRestarts >= MAX_AUTO_RESTARTS
    val canRecord = feedLive || previewStreaming || (previewReady && autoRestartsExhausted)
    LaunchedEffect(feedLive, previewStreaming, previewReady, canRecord) {
        Log.i(
            "DemoBankVideo",
            "source state: analysisLive=$feedLive previewStreaming=$previewStreaming " +
                "previewReady=$previewReady canRecord=$canRecord restarts=$cameraRestarts"
        )
    }
    LaunchedEffect(sessionKey, cameraRestarts) {
        delay(NO_FRAMES_RESTART_MS)
        if (!feed.isLive && !previewStreaming && recorder == null && cameraRestarts < MAX_AUTO_RESTARTS) {
            Log.i("DemoBankVideo", "no camera frames after ${NO_FRAMES_RESTART_MS}ms, reopening camera (#${cameraRestarts + 1})")
            cameraRestarts++
        }
    }

    LaunchedEffect(recorder) {
        val active = recorder ?: return@LaunchedEffect
        while (true) {
            recordedNanos = active.elapsedNanos
            delay(200)
        }
    }

    fun startRecording() {
        error = null
        recordedNanos = 0L
        val view = previewView ?: run {
            error = "Camera is not ready yet"
            return
        }
        val videoFile = File(
            File(context.cacheDir, "videos").apply { mkdirs() },
            "kyc_${System.currentTimeMillis()}.mp4"
        )
        val withAudio = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        val next = PreviewVideoRecorder(context, view, feed, videoFile, withAudio)
        try {
            next.start()
            recorder = next
        } catch (t: Throwable) {
            next.stop()
            videoFile.delete()
            error = t.message ?: "Could not start recording"
        }
    }

    fun stopRecording() {
        val active = recorder ?: return
        recorder = null
        if (active.stop()) {
            val summary = com.demobank.app.ui.camera.describeClip(active.outputFile)
            Log.i("DemoBankVideo", "saved $summary")
            android.widget.Toast.makeText(context, summary, android.widget.Toast.LENGTH_LONG).show()
            onCaptured(Uri.fromFile(active.outputFile))
        } else error = "Recording failed — no video frames were captured. " +
            "On BrowserStack, inject the MP4 and wait for it in the preview before recording."
    }

    val canStop = isRecording && recordedNanos >= MIN_RECORDING_NANOS

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            CameraInjectionPreview(
                modifier = Modifier.fillMaxSize(),
                sessionKey = "$sessionKey-$cameraRestarts",
                useCases = useCases,
                onPreviewReadyChanged = { previewReady = it },
                onBindError = { message ->
                    if (message != null) onFailed(message) else error = null
                },
                onPreviewView = { previewView = it },
                onStreamingChanged = { previewStreaming = it }
            )
            feedFrame?.let { frame ->
                Image(
                    bitmap = frame.asImageBitmap(),
                    contentDescription = "Camera feed",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                )
            }
            Text(
                text = when {
                    feedLive -> "Camera feed live · $feedFrames frames"
                    previewStreaming -> "Camera preview live"
                    canRecord -> "Camera ready — recording the preview"
                    else -> "No video yet — inject the MP4 in BrowserStack (Files & Media → Gallery). " +
                        "Reconnecting camera… (attempt ${cameraRestarts + 1})"
                },
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .testHook(TestTags.VIDEO_FEED_STATUS)
            )
            if (isRecording) {
                Text(
                    text = "● REC  %d s".format(recordedNanos / 1_000_000_000L),
                    color = Color.Red,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 16.dp)
                        .background(Color.Black.copy(alpha = 0.4f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(24.dp)
        ) {
            if (error != null) {
                Text(text = error.orEmpty(), color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
            }
            Button(
                onClick = {
                    if (isRecording) stopRecording() else startRecording()
                },
                // Nothing to record until real frames arrive — avoids saving a black clip.
                enabled = if (isRecording) canStop else canRecord,
                modifier = Modifier
                    .fillMaxWidth()
                    .testHook(TestTags.VIDEO_RECORD)
            ) {
                Text(
                    when {
                        isRecording && !canStop -> "Recording…"
                        isRecording -> "Stop & Save"
                        !canRecord -> "Waiting for video…"
                        else -> "Start Recording"
                    }
                )
            }
            if (!isRecording) {
                TextButton(
                    onClick = {
                        rotationDegrees = com.demobank.app.ui.camera.VideoOrientation.rotateClockwise()
                        Log.i("DemoBankVideo", "user rotation set to $rotationDegrees")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Rotate video 90° (now $rotationDegrees°)")
                }
                TextButton(
                    onClick = { cameraRestarts++ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testHook(TestTags.VIDEO_RESTART_CAMERA)
                ) {
                    Text("Restart camera")
                }
            }
            TextButton(onClick = { cancel() }, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel")
            }
        }
    }
}

private const val NO_FRAMES_RESTART_MS = 4_000L
private const val MAX_AUTO_RESTARTS = 3
