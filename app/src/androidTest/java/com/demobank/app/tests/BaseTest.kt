package com.demobank.app.tests

import android.Manifest
import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.core.os.LocaleListCompat
import androidx.core.content.FileProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.platform.app.InstrumentationRegistry
import com.demobank.app.MainActivity
import com.demobank.app.data.local.UserPreferencesRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import java.io.File

/**
 * Every test class extends this. Before each test it:
 *   1. grants the app's permissions, so no Android permission popup gets in the way
 *   2. clears the app's saved data, so each test starts like a fresh install
 *   3. answers the phone's file picker and gallery with sample files (no picker UI to drive)
 *   4. opens the app
 */
abstract class BaseTest {

    /** Use this in tests: compose.tap(...), compose.waitFor(...). */
    @get:Rule
    val compose = createEmptyComposeRule()

    private lateinit var app: ActivityScenario<MainActivity>
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun startApp() {
        grantPermissions()
        clearAppData()
        startInEnglish()
        Intents.init()
        answerPickersWithSampleFiles()
        app = ActivityScenario.launch(MainActivity::class.java)
    }

    @After
    fun stopApp() {
        app.close()
        Intents.release()
    }

    private fun grantPermissions() {
        val permissions = listOf(
            Manifest.permission.CAMERA,                 // profile photo, barcode scanner
            Manifest.permission.SEND_SMS,               // OTP
            Manifest.permission.ACCESS_FINE_LOCATION,   // shipping region
            Manifest.permission.ACCESS_COARSE_LOCATION,
            if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES // gallery
            else Manifest.permission.READ_EXTERNAL_STORAGE
        )
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        permissions.forEach { automation.grantRuntimePermission(context.packageName, it) }
    }

    private fun clearAppData() {
        runBlocking { UserPreferencesRepository(context).clearSession() }
    }

    /**
     * The app sets its language from the device's IP address. If that changes the language
     * after launch, Android restarts the screen, which can stall the test. Starting in English
     * avoids the restart (English is what the app picks outside France / Spain).
     */
    private fun startInEnglish() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"))
        }
    }

    /**
     * When the app opens the file picker it gets [SAMPLE_PDF]; when it opens the gallery it
     * gets [SAMPLE_IMAGE] — exactly as if a user had picked them.
     */
    private fun answerPickersWithSampleFiles() {
        Intents.intending(hasAction(Intent.ACTION_OPEN_DOCUMENT)).respondWith(picked(samplePdf()))
        Intents.intending(hasAction(Intent.ACTION_GET_CONTENT)).respondWith(picked(sampleImage()))
    }

    private fun picked(uri: Uri) = Instrumentation.ActivityResult(
        Activity.RESULT_OK,
        Intent().setData(uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    )

    /** A one-page PDF saved in the app's files, shared through the app's own FileProvider. */
    private fun samplePdf(): Uri {
        val file = File(context.filesDir, SAMPLE_PDF)
        val pdf = PdfDocument()
        val page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
        page.canvas.drawText("Nexus Demo - sample KYC document", 40f, 80f, Paint().apply { textSize = 18f })
        pdf.finishPage(page)
        file.outputStream().use { pdf.writeTo(it) }
        pdf.close()
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    /** A small purple PNG with a white circle, used as the "gallery photo". */
    private fun sampleImage(): Uri {
        val file = File(context.filesDir, SAMPLE_IMAGE)
        val bitmap = Bitmap.createBitmap(400, 400, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).apply {
            drawColor(Color.rgb(108, 99, 255))
            drawCircle(200f, 200f, 120f, Paint().apply { color = Color.WHITE })
        }
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    companion object {
        const val SAMPLE_PDF = "sample_kyc.pdf"
        const val SAMPLE_IMAGE = "sample_gallery_photo.png"
    }
}
