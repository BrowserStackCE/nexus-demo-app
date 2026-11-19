package com.demobank.app.ui.camera

import android.content.Context
import android.util.Log
import android.view.Surface
import android.view.View
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.core.UseCase
import androidx.camera.core.UseCaseGroup
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.doOnLayout
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.demobank.app.ui.testing.TestTags
import com.demobank.app.ui.testing.testHook
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * CameraX preview for BrowserStack App Live / App Automate image & video injection.
 *
 * TextureView (COMPATIBLE) + FIT_CENTER keeps the injected frame inside the
 * preview. Binding waits until the view has a real size and uses a ViewPort so
 * capture/analysis match the visible area (avoids out-of-bounds crops).
 *
 * BrowserStack mock cameras often show injected frames without ever reporting
 * PreviewView.StreamState.STREAMING (especially after cancel → reopen). We treat
 * the preview as ready once bind succeeds and the view is laid out.
 */
fun injectionResolutionSelector(): ResolutionSelector =
    ResolutionSelector.Builder()
        .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
        .build()

fun PreviewView.configureForImageInjection() {
    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
    scaleType = PreviewView.ScaleType.FIT_CENTER
    keepScreenOn = true
}

/** Invalidates in-flight bind callbacks when the user closes and reopens the camera. */
private object CameraBindSession {
    private val token = AtomicInteger(0)

    fun open(): Int = token.incrementAndGet()

    fun close() {
        token.incrementAndGet()
    }

    fun isCurrent(sessionId: Int): Boolean = token.get() == sessionId
}

fun bindCameraUseCases(
    context: Context,
    lifecycleOwner: LifecycleOwner,
    previewView: PreviewView,
    sessionId: Int,
    vararg useCases: UseCase,
    onSuccess: () -> Unit = {},
    onFailure: (Throwable) -> Unit = {}
) {
    val executor = ContextCompat.getMainExecutor(context)
    val future = ProcessCameraProvider.getInstance(context)
    future.addListener({
        if (!CameraBindSession.isCurrent(sessionId)) return@addListener
        try {
            val provider = future.get()
            provider.unbindAll()
            if (!CameraBindSession.isCurrent(sessionId)) return@addListener
            val preview = Preview.Builder()
                .setResolutionSelector(injectionResolutionSelector())
                .build()
                .apply { surfaceProvider = previewView.surfaceProvider }
            val rotation = previewView.display?.rotation ?: Surface.ROTATION_0
            useCases.forEach { useCase ->
                when (useCase) {
                    is ImageCapture -> useCase.targetRotation = rotation
                    is ImageAnalysis -> useCase.targetRotation = rotation
                }
            }
            provider.unbindAll()
            val selector = when {
                provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) ->
                    CameraSelector.DEFAULT_BACK_CAMERA
                provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) ->
                    CameraSelector.DEFAULT_FRONT_CAMERA
                else -> error("No camera available on this device")
            }
            val viewPort = previewView.viewPort
            try {
                if (viewPort != null) {
                    val group = UseCaseGroup.Builder()
                        .setViewPort(viewPort)
                        .addUseCase(preview)
                    useCases.forEach { group.addUseCase(it) }
                    provider.bindToLifecycle(lifecycleOwner, selector, group.build())
                } else {
                    provider.bindToLifecycle(lifecycleOwner, selector, preview, *useCases)
                }
            } catch (_: Throwable) {
                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, selector, preview, *useCases)
            }
            if (CameraBindSession.isCurrent(sessionId)) onSuccess()
        } catch (error: Throwable) {
            if (CameraBindSession.isCurrent(sessionId)) onFailure(error)
        }
    }, executor)
}

fun unbindAllCameras(context: Context) {
    val executor = ContextCompat.getMainExecutor(context)
    val future = ProcessCameraProvider.getInstance(context)
    future.addListener({
        runCatching { future.get().unbindAll() }
    }, executor)
}

/** Unbind immediately when the provider is already warm (cancel → reopen path). */
private fun unbindAllCamerasNow(context: Context) {
    runCatching {
        ProcessCameraProvider.getInstance(context).get().unbindAll()
    }.onFailure {
        unbindAllCameras(context)
    }
}

@Composable
fun CameraInjectionPreview(
    modifier: Modifier = Modifier,
    sessionKey: Any = Unit,
    useCases: Array<UseCase>,
    onPreviewReadyChanged: (Boolean) -> Unit,
    onBindError: (String?) -> Unit,
    onPreviewView: (PreviewView) -> Unit = {},
    /** True while the preview surface reports real frames (StreamState.STREAMING). */
    onStreamingChanged: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember(sessionKey) {
        PreviewView(context).apply { configureForImageInjection() }
    }
    SideEffect { onPreviewView(previewView) }
    val reopenDelayMs = remember(sessionKey) {
        when (val key = sessionKey) {
            is Int -> if (key > 1) 450L else 0L
            else -> 0L
        }
    }

    DisposableEffect(lifecycleOwner, sessionKey) {
        val bindSessionId = CameraBindSession.open()
        val bindStarted = AtomicBoolean(false)
        val retryUsed = AtomicBoolean(false)
        var bound = false
        var streaming = false
        var attachRunnable: Runnable? = null
        var retryRunnable: Runnable? = null
        var readyRunnable: Runnable? = null

        fun clearPending() {
            attachRunnable?.let { previewView.removeCallbacks(it) }
            retryRunnable?.let { previewView.removeCallbacks(it) }
            readyRunnable?.let { previewView.removeCallbacks(it) }
            attachRunnable = null
            retryRunnable = null
            readyRunnable = null
        }

        fun publishReady() {
            if (!CameraBindSession.isCurrent(bindSessionId)) return
            val laidOut = previewView.width > 0 && previewView.height > 0
            onPreviewReadyChanged(streaming || (bound && laidOut))
        }

        fun scheduleReadyAfterBind() {
            readyRunnable?.let { previewView.removeCallbacks(it) }
            val promote = Runnable {
                if (!CameraBindSession.isCurrent(bindSessionId)) return@Runnable
                publishReady()
            }
            readyRunnable = promote
            // BrowserStack may never flip STREAMING after cancel → reopen.
            previewView.postDelayed(promote, 650L)
            previewView.postDelayed(promote, 1400L)
        }

        fun attach(delayMs: Long = reopenDelayMs) {
            if (!CameraBindSession.isCurrent(bindSessionId)) return
            val runAttach = Runnable {
                if (!CameraBindSession.isCurrent(bindSessionId)) return@Runnable
                if (!bindStarted.compareAndSet(false, true)) return@Runnable
                bound = false
                publishReady()
                bindCameraUseCases(
                    context,
                    lifecycleOwner,
                    previewView,
                    bindSessionId,
                    *useCases,
                    onSuccess = {
                        if (!CameraBindSession.isCurrent(bindSessionId)) return@bindCameraUseCases
                        bound = true
                        Log.i("DemoBankVideo", "camera bound session=$bindSessionId view=${previewView.width}x${previewView.height}")
                        onBindError(null)
                        publishReady()
                        scheduleReadyAfterBind()
                    },
                    onFailure = { first ->
                        if (!CameraBindSession.isCurrent(bindSessionId)) return@bindCameraUseCases
                        bound = false
                        Log.w("DemoBankVideo", "camera bind failed session=$bindSessionId", first)
                        publishReady()
                        if (retryUsed.compareAndSet(false, true)) {
                            bindStarted.set(false)
                            unbindAllCamerasNow(context)
                            val retry = Runnable { attach(delayMs = 450L) }
                            retryRunnable = retry
                            previewView.postDelayed(retry, 450L)
                        } else {
                            bindStarted.set(false)
                            onPreviewReadyChanged(false)
                            onBindError(first.message ?: "Camera failed to start")
                        }
                    }
                )
            }
            attachRunnable?.let { previewView.removeCallbacks(it) }
            attachRunnable = runAttach
            if (delayMs > 0L) previewView.postDelayed(runAttach, delayMs)
            else previewView.post(runAttach)
        }

        val attachListener = object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) {
                v.doOnLayout { attach() }
            }

            override fun onViewDetachedFromWindow(v: View) = Unit
        }
        val streamObserver = Observer<PreviewView.StreamState> { state ->
            if (!CameraBindSession.isCurrent(bindSessionId)) return@Observer
            streaming = state == PreviewView.StreamState.STREAMING
            Log.i("DemoBankVideo", "preview stream state=$state session=$bindSessionId")
            onStreamingChanged(streaming)
            publishReady()
        }

        previewView.addOnAttachStateChangeListener(attachListener)
        previewView.previewStreamState.observe(lifecycleOwner, streamObserver)
        if (previewView.isAttachedToWindow) {
            previewView.doOnLayout { attach() }
        }

        onDispose {
            clearPending()
            bound = false
            streaming = false
            CameraBindSession.close()
            onPreviewReadyChanged(false)
            onStreamingChanged(false)
            previewView.previewStreamState.removeObserver(streamObserver)
            previewView.removeOnAttachStateChangeListener(attachListener)
            unbindAllCamerasNow(context)
        }
    }

    key(sessionKey) {
        AndroidView(
            factory = { previewView },
            modifier = modifier
                .clipToBounds()
                .testHook(TestTags.CAMERA_PREVIEW)
        )
    }
}
