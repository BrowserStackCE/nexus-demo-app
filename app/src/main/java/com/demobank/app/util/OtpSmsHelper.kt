package com.demobank.app.util

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager
import androidx.core.content.ContextCompat

/**
 * Sends the demo OTP SMS to the phone number entered in-app.
 * Message body is fixed for BrowserStack / QA determinism.
 */
object OtpSmsHelper {

    const val OTP_CODE = "1234"
    const val OTP_MESSAGE = "here is otp to verify device 1234"

    fun hasSendSmsPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * @return null on success, or an error message on failure
     */
    fun sendOtpSms(context: Context, phoneNumber: String): String? {
        if (!hasSendSmsPermission(context)) {
            return "SMS permission not granted"
        }
        val normalized = phoneNumber.trim().replace(" ", "")
        if (normalized.length < 10) {
            return "Invalid phone number"
        }
        return try {
            val smsManager = smsManager(context)
            // Split if needed (short message — usually one part)
            val parts = smsManager.divideMessage(OTP_MESSAGE)
            if (parts.size == 1) {
                smsManager.sendTextMessage(normalized, null, OTP_MESSAGE, null, null)
            } else {
                val sentIntents = ArrayList<PendingIntent>()
                smsManager.sendMultipartTextMessage(normalized, null, parts, sentIntents, null)
            }
            null
        } catch (e: Exception) {
            e.message ?: "Failed to send SMS"
        }
    }

    private fun smsManager(context: Context): SmsManager {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(SmsManager::class.java)
                ?: @Suppress("DEPRECATION") SmsManager.getDefault()
        } else {
            @Suppress("DEPRECATION")
            SmsManager.getDefault()
        }
    }
}
