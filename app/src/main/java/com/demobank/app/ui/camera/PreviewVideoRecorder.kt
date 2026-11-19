package com.demobank.app.ui.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import android.view.Choreographer
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import androidx.camera.core.ImageAnalysis
import androidx.camera.view.PreviewView
import java.io.File
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val TAG = "DemoBankVideo"

/** Mean RGB over a 5x5 sample grid. */
private fun meanRgb(bitmap: Bitmap): IntArray {
    var r = 0
    var g = 0
    var b = 0
    var n = 0
    for (i in 1..5) {
        for (j in 1..5) {
            val x = (bitmap.width * i / 6).coerceIn(0, bitmap.width - 1)
            val y = (bitmap.height * j / 6).coerceIn(0, bitmap.height - 1)
            val p = bitmap.getPixel(x, y)
            r += Color.red(p)
            g += Color.green(p)
            b += Color.blue(p)
            n++
        }
    }
    return intArrayOf(r / n, g / n, b / n)
}

private fun meanRgbLabel(bitmap: Bitmap): String =
    meanRgb(bitmap).let { "rgb(${it[0]},${it[1]},${it[2]})" }

private fun isMostlyBlack(bitmap: Bitmap): Boolean = meanRgb(bitmap).all { it < 12 }

/**
 * Reads a finished MP4 back and reports duration, size and whether a decoded frame is black.
 * Used to tell "recorder wrote black frames" apart from "player shows black".
 */
fun describeClip(file: File): String {
    val retriever = android.media.MediaMetadataRetriever()
    return try {
        retriever.setDataSource(file.absolutePath)
        val durationMs = retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)
        val w = retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
        val h = retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
        val frames = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_FRAME_COUNT)
        } else null
        val frame = retriever.getFrameAtTime(500_000L, android.media.MediaMetadataRetriever.OPTION_CLOSEST)
            ?: retriever.getFrameAtTime(0L)
        val frameInfo = frame?.let { (if (isMostlyBlack(it)) "BLACK " else "content ") + meanRgbLabel(it) }
            ?: "no decodable frame"
        "clip ${durationMs}ms ${w}x$h frames=$frames bytes=${file.length()} frame@0.5s=$frameInfo"
    } catch (t: Throwable) {
        "clip unreadable (${t.javaClass.simpleName}: ${t.message}) bytes=${file.length()}"
    } finally {
        runCatching { retriever.release() }
    }
}

/**
 * Latest upright frame delivered to CameraX ImageAnalysis.
 *
 * BrowserStack injects camera media through its ImageReader hooks (the same path
 * that makes image injection work), so on a BrowserStack device with video
 * injection these frames are the injected MP4 — even when the preview surface
 * shows nothing because the Camera Preview beta toggle is off.
 */
class AnalysisFrameFeed {
    @Volatile
    var latest: Bitmap? = null
        private set

    @Volatile
    private var lastFrameNanos = 0L

    private val frames = AtomicInteger()

    val frameCount: Int get() = frames.get()

    /** True while frames keep arriving. */
    val isLive: Boolean
        get() = lastFrameNanos != 0L && System.nanoTime() - lastFrameNanos < LIVE_WINDOW_NANOS

    // Bars detected on the previous frames (analyzer thread only).
    private var barsRect: Rect? = null
    private var barsKey = 0L

    val analyzer = ImageAnalysis.Analyzer { proxy ->
        try {
            val raw = proxy.toBitmap()
            val sensorRotation = proxy.imageInfo.rotationDegrees
            // Injected media arrives upright in the camera buffer, so CameraX's sensor rotation
            // (90° on a portrait phone) would turn it sideways. Only the user's rotation applies.
            val rotation = VideoOrientation.degrees
            var frame = if (rotation == 0) raw else Bitmap.createBitmap(
                raw, 0, 0, raw.width, raw.height,
                Matrix().apply { postRotate(rotation.toFloat()) },
                true
            )
            frame = cropLetterbox(frame, frames.get())
            latest = frame
            lastFrameNanos = System.nanoTime()
            val count = frames.incrementAndGet()
            if (count == 1 || count % 60 == 0) {
                Log.i(
                    TAG,
                    "analysis frame #$count raw=${raw.width}x${raw.height} sensorRot=$sensorRotation " +
                        "userRot=$rotation out=${frame.width}x${frame.height}"
                )
            }
        } catch (t: Throwable) {
            Log.w(TAG, "analysis frame failed", t)
        } finally {
            proxy.close()
        }
    }

    /**
     * Mock cameras fit the injected clip (e.g. 16:9) inside a 4:3 buffer with black bars. Crop them
     * so the output has the clip's own aspect ratio. Bars are re-measured every 30 frames.
     */
    private fun cropLetterbox(frame: Bitmap, frameIndex: Int): Bitmap {
        val key = frame.width * 100_000L + frame.height
        if (frameIndex % 30 == 0 || key != barsKey) {
            barsKey = key
            barsRect = detectContentRect(frame)
        }
        val r = barsRect ?: return frame
        return runCatching {
            Bitmap.createBitmap(frame, r.left, r.top, r.width(), r.height())
        }.getOrDefault(frame)
    }

    private fun detectContentRect(frame: Bitmap): Rect? {
        val w = frame.width
        val h = frame.height
        val px = IntArray(w * h)
        frame.getPixels(px, 0, w, 0, 0, w, h)
        fun lit(x: Int, y: Int): Boolean {
            val p = px[y * w + x]
            return Color.red(p) + Color.green(p) + Color.blue(p) > 3 * LETTERBOX_LUMA
        }
        var top = -1
        var bottom = -1
        for (y in 0 until h) {
            if ((0 until w step 4).any { lit(it, y) }) {
                if (top < 0) top = y
                bottom = y
            }
        }
        if (top < 0) return null
        var left = -1
        var right = -1
        for (x in 0 until w) {
            if ((top..bottom step 4).any { lit(x, it) }) {
                if (left < 0) left = x
                right = x
            }
        }
        if (left < 0) return null
        val rect = Rect(left, top, right + 1, bottom + 1)
        val barsH = h - rect.height()
        val barsW = w - rect.width()
        val worthCropping = barsH >= h * MIN_BAR_FRACTION || barsW >= w * MIN_BAR_FRACTION
        val plausible = rect.width() >= w / 2 && rect.height() >= h / 2 && rect.width() >= 64 && rect.height() >= 64
        return if (worthCropping && plausible) rect else null
    }

    private companion object {
        const val LIVE_WINDOW_NANOS = 800_000_000L
        const val LETTERBOX_LUMA = 14
        const val MIN_BAR_FRACTION = 0.06f
    }
}

/**
 * User-chosen rotation (0/90/180/270) applied to injected frames. Kept for the process so the
 * choice survives closing and reopening the camera.
 */
object VideoOrientation {
    @Volatile
    var degrees = 0
        private set

    fun rotateClockwise(): Int {
        degrees = (degrees + 90) % 360
        return degrees
    }
}

/**
 * Records the camera feed into an MP4 via a MediaRecorder input surface.
 *
 * BrowserStack's CameraX mock never feeds a VideoCapture encoder surface
 * (Recorder finalizes with ERROR_NO_VALID_DATA), so frames are drawn here instead:
 * ImageAnalysis frames from [feed] when they're flowing, otherwise a copy of the
 * preview TextureView ([PreviewView.ImplementationMode.COMPATIBLE]). Main thread only.
 */
class PreviewVideoRecorder(
    private val context: Context,
    private val previewView: PreviewView,
    private val feed: AnalysisFrameFeed,
    val outputFile: File,
    private val withAudio: Boolean
) {
    private var recorder: MediaRecorder? = null
    private var surface: Surface? = null
    private var textureView: TextureView? = null
    private var grab: Bitmap? = null
    private val contentRect = RectF()
    private val outRect = RectF()
    private val srcRect = RectF()
    private val viewTransform = Matrix()
    private val frameMatrix = Matrix()
    private val fitMatrix = Matrix()
    private val paint = Paint(Paint.FILTER_BITMAP_FLAG)
    private var running = false
    private var startNanos = 0L
    private var lastFrameNanos = 0L

    var framesWritten = 0
        private set

    val elapsedNanos: Long
        get() = if (startNanos == 0L) 0L else System.nanoTime() - startNanos

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!running) return
            if (frameTimeNanos - lastFrameNanos >= FRAME_INTERVAL_NANOS) {
                lastFrameNanos = frameTimeNanos
                drawFrame()
            }
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    /** Throws if there is no camera feed yet or the encoder can't be configured. */
    fun start() {
        val analysisFrame = feed.latest.takeIf { feed.isLive }
        textureView = findTextureView(previewView)?.takeIf { it.width > 0 && it.height > 0 }
        val tv = textureView
        check(analysisFrame != null || tv != null) { "Camera feed is not ready yet" }

        // Output frame follows the source that's live now; the other one is letterboxed if it takes over.
        val sourceW: Float
        val sourceH: Float
        if (analysisFrame != null) {
            sourceW = analysisFrame.width.toFloat()
            sourceH = analysisFrame.height.toFloat()
        } else {
            computePreviewContentRect(tv!!)
            sourceW = contentRect.width()
            sourceH = contentRect.height()
        }
        if (tv != null && contentRect.isEmpty) computePreviewContentRect(tv)
        val outScale = min(1f, MAX_OUTPUT_SIDE / max(sourceW, sourceH))
        val outW = alignTo16(sourceW * outScale)
        val outH = alignTo16(sourceH * outScale)
        outRect.set(0f, 0f, outW.toFloat(), outH.toFloat())

        val mediaRecorder = if (withAudio) {
            runCatching { prepareRecorder(outW, outH, audio = true) }
                .getOrElse { prepareRecorder(outW, outH, audio = false) }
        } else {
            prepareRecorder(outW, outH, audio = false)
        }
        recorder = mediaRecorder
        surface = mediaRecorder.surface
        mediaRecorder.start()
        running = true
        startNanos = System.nanoTime()
        Log.i(TAG, "recording ${outW}x$outH source=${if (analysisFrame != null) "analysis" else "preview"} audio=$withAudio")
        drawFrame() // MediaRecorder.stop() throws if no frame was ever queued.
        Choreographer.getInstance().postFrameCallback(frameCallback)
    }

    /** Returns true when a playable MP4 was written. Safe to call more than once. */
    fun stop(): Boolean {
        if (recorder == null) return false
        running = false
        Choreographer.getInstance().removeFrameCallback(frameCallback)
        val ok = try {
            recorder?.stop()
            framesWritten > 0 && outputFile.length() > 0L
        } catch (e: RuntimeException) {
            Log.w(TAG, "MediaRecorder.stop() failed (frames=$framesWritten)", e)
            false
        } finally {
            runCatching { recorder?.release() }
            recorder = null
            surface = null
            grab?.recycle()
            grab = null
        }
        Log.i(TAG, "recording stopped ok=$ok frames=$framesWritten bytes=${outputFile.length()}")
        if (!ok) outputFile.delete()
        return ok
    }

    private var canvasMode = ""

    /**
     * Android 17+ (API 37) is tried with a software canvas first; older versions keep the hardware
     * canvas that already works there. Either one falls back to the other if locking fails.
     */
    private fun lockEncoderCanvas(target: Surface): android.graphics.Canvas? {
        val soft = { runCatching { target.lockCanvas(null) }.getOrNull()?.also { setCanvasMode("software") } }
        val hard = { runCatching { target.lockHardwareCanvas() }.getOrNull()?.also { setCanvasMode("hardware") } }
        return if (Build.VERSION.SDK_INT >= 37) soft() ?: hard() else hard() ?: soft()
    }

    private fun setCanvasMode(mode: String) {
        if (canvasMode != mode) {
            canvasMode = mode
            Log.i(TAG, "encoder canvas=$mode sdk=${Build.VERSION.SDK_INT}")
        }
    }

    private fun drawFrame() {
        val target = surface ?: return
        var analysisFrame = feed.latest.takeIf { feed.isLive }?.takeIf { !it.isRecycled }
        val tv = textureView?.takeIf { it.isAvailable }
        // Some OS builds deliver black analysis frames while the preview shows the video:
        // fall back to the preview when the analysis frame is black and the preview is not.
        var previewBitmap: Bitmap? = null
        if (tv != null && (analysisFrame == null || isMostlyBlack(analysisFrame))) {
            val grabbed = grabPreview(tv)
            if (analysisFrame == null || !isMostlyBlack(grabbed)) {
                previewBitmap = grabbed
                analysisFrame = null
            }
        }
        val canvas = lockEncoderCanvas(target) ?: run {
            Log.w(TAG, "could not lock encoder surface; frame skipped (written=$framesWritten)")
            return
        }
        try {
            canvas.drawColor(Color.BLACK)
            when {
                analysisFrame != null -> {
                    srcRect.set(0f, 0f, analysisFrame.width.toFloat(), analysisFrame.height.toFloat())
                    fitMatrix.setRectToRect(srcRect, outRect, Matrix.ScaleToFit.CENTER)
                    canvas.drawBitmap(analysisFrame, fitMatrix, paint)
                }
                previewBitmap != null && tv != null -> drawPreview(canvas, tv, previewBitmap)
            }
        } finally {
            target.unlockCanvasAndPost(canvas)
        }
        framesWritten++
        if (framesWritten == 1 || framesWritten % 30 == 0) logFrameSource(analysisFrame, tv)
    }

    /** Diagnostics: which source fed this frame and whether it is actually non-black. */
    private fun logFrameSource(analysisFrame: Bitmap?, tv: TextureView?) {
        val usingAnalysis = analysisFrame != null && !analysisFrame.isRecycled
        val sample = if (usingAnalysis) analysisFrame else grab
        val content = sample?.takeIf { !it.isRecycled }
            ?.let { (if (hasContent(it)) "content" else "BLACK") + " " + meanRgbLabel(it) } ?: "none"
        Log.i(
            TAG,
            "frame #$framesWritten source=${if (usingAnalysis) "analysis" else "preview"} " +
                "feedLive=${feed.isLive} previewAvailable=${tv?.isAvailable} pixels=$content"
        )
    }

    private fun hasContent(bitmap: Bitmap): Boolean = !isMostlyBlack(bitmap)

    /** Copies the current preview TextureView contents into the reusable [grab] bitmap. */
    private fun grabPreview(tv: TextureView): Bitmap {
        val bitmap = grab ?: run {
            val grabScale = min(1f, MAX_GRAB_SIDE / max(tv.width, tv.height))
            Bitmap.createBitmap(
                max(1, (tv.width * grabScale).roundToInt()),
                max(1, (tv.height * grabScale).roundToInt()),
                Bitmap.Config.ARGB_8888
            ).also { grab = it }
        }
        tv.getBitmap(bitmap)
        return bitmap
    }

    private fun drawPreview(canvas: android.graphics.Canvas, tv: TextureView, bitmap: Bitmap) {
        if (contentRect.isEmpty) computePreviewContentRect(tv)
        tv.getTransform(viewTransform)
        // bitmap → view size → preview transform → visible content fitted into the encoder frame.
        frameMatrix.setScale(tv.width.toFloat() / bitmap.width, tv.height.toFloat() / bitmap.height)
        frameMatrix.postConcat(viewTransform)
        fitMatrix.setRectToRect(contentRect, outRect, Matrix.ScaleToFit.CENTER)
        frameMatrix.postConcat(fitMatrix)
        canvas.drawBitmap(bitmap, frameMatrix, paint)
    }

    /** Visible preview area = texture mapped through the preview transform, clipped to the view. */
    private fun computePreviewContentRect(tv: TextureView) {
        val viewW = tv.width.toFloat()
        val viewH = tv.height.toFloat()
        tv.getTransform(viewTransform)
        contentRect.set(0f, 0f, viewW, viewH)
        viewTransform.mapRect(contentRect)
        if (!contentRect.intersect(0f, 0f, viewW, viewH) || contentRect.width() < 16f || contentRect.height() < 16f) {
            contentRect.set(0f, 0f, viewW, viewH)
        }
    }

    @Suppress("DEPRECATION")
    private fun prepareRecorder(width: Int, height: Int, audio: Boolean): MediaRecorder {
        val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else MediaRecorder()
        try {
            if (audio) r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setVideoSource(MediaRecorder.VideoSource.SURFACE)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setOutputFile(outputFile.absolutePath)
            r.setVideoEncoder(MediaRecorder.VideoEncoder.H264)
            r.setVideoSize(width, height)
            r.setVideoFrameRate(TARGET_FPS)
            r.setVideoEncodingBitRate(VIDEO_BITRATE)
            if (audio) {
                r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                r.setAudioSamplingRate(44_100)
                r.setAudioEncodingBitRate(96_000)
                r.setAudioChannels(1)
            }
            r.prepare()
            return r
        } catch (t: Throwable) {
            r.release()
            throw t
        }
    }

    private companion object {
        const val TARGET_FPS = 30
        const val FRAME_INTERVAL_NANOS = 1_000_000_000L / TARGET_FPS - 2_000_000L
        const val VIDEO_BITRATE = 4_000_000
        const val MAX_OUTPUT_SIDE = 960f
        const val MAX_GRAB_SIDE = 1280f

        fun alignTo16(value: Float): Int = max(16, (value.roundToInt() / 16) * 16)

        fun findTextureView(view: View): TextureView? {
            if (view is TextureView) return view
            if (view is ViewGroup) {
                for (i in 0 until view.childCount) {
                    findTextureView(view.getChildAt(i))?.let { return it }
                }
            }
            return null
        }
    }
}
