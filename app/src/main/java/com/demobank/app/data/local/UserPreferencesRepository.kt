package com.demobank.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.demobank.app.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "demobank_prefs")

/**
 * Persists session, balance, media URIs, domain, GPS, and geo-IP so
 * BrowserStack IP / locale recreates do not force re-onboarding.
 */
class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val USERNAME = stringPreferencesKey("username")
        val PASSWORD = stringPreferencesKey("password")
        val PHONE = stringPreferencesKey("phone")
        val PROFILE_IMAGE_URI = stringPreferencesKey("profile_image_uri")
        val AADHAAR_IMAGE_URI = stringPreferencesKey("aadhaar_image_uri")
        val KYC_VIDEO_URI = stringPreferencesKey("kyc_video_uri")
        val BALANCE = doublePreferencesKey("balance")
        val IS_REGISTERED = booleanPreferencesKey("is_registered")
        val IS_ONBOARDING_COMPLETE = booleanPreferencesKey("is_onboarding_complete")
        val SELECTED_DOMAIN = stringPreferencesKey("selected_domain")
        val GEO_IP_ADDRESS = stringPreferencesKey("geo_ip_address")
        val GEO_IP_COUNTRY = stringPreferencesKey("geo_ip_country")
        val GEO_IP_COUNTRY_NAME = stringPreferencesKey("geo_ip_country_name")
        val GEO_LANGUAGE_TAG = stringPreferencesKey("geo_language_tag")
        val GPS_STATE = stringPreferencesKey("gps_state")
        val GPS_CITY = stringPreferencesKey("gps_city")
        val GPS_COUNTRY_CODE = stringPreferencesKey("gps_country_code")
        val GPS_COUNTRY_NAME = stringPreferencesKey("gps_country_name")
        val GPS_STATUS = stringPreferencesKey("gps_status")
        val BRANCH_LABEL = stringPreferencesKey("branch_label")
        val VISUAL_DIFF = booleanPreferencesKey("visual_diff_enabled")
        val SELF_HEAL = booleanPreferencesKey("self_heal_enabled")
    }

    val userProfileFlow: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        UserProfile(
            username = prefs[Keys.USERNAME].orEmpty(),
            password = prefs[Keys.PASSWORD].orEmpty(),
            phone = prefs[Keys.PHONE].orEmpty(),
            profileImageUri = prefs[Keys.PROFILE_IMAGE_URI].orEmpty(),
            aadhaarImageUri = prefs[Keys.AADHAAR_IMAGE_URI].orEmpty(),
            kycVideoUri = prefs[Keys.KYC_VIDEO_URI].orEmpty(),
            balance = prefs[Keys.BALANCE] ?: 0.0,
            isRegistered = prefs[Keys.IS_REGISTERED] ?: false,
            isOnboardingComplete = prefs[Keys.IS_ONBOARDING_COMPLETE] ?: false,
            selectedDomainId = prefs[Keys.SELECTED_DOMAIN].orEmpty()
        )
    }

    val sessionExtrasFlow: Flow<SessionExtras> = context.dataStore.data.map { prefs ->
        SessionExtras(
            geoIpAddress = prefs[Keys.GEO_IP_ADDRESS].orEmpty(),
            geoIpCountry = prefs[Keys.GEO_IP_COUNTRY].orEmpty(),
            geoIpCountryName = prefs[Keys.GEO_IP_COUNTRY_NAME].orEmpty(),
            geoLanguageTag = prefs[Keys.GEO_LANGUAGE_TAG].orEmpty(),
            gpsState = prefs[Keys.GPS_STATE].orEmpty(),
            gpsCity = prefs[Keys.GPS_CITY].orEmpty(),
            gpsCountryCode = prefs[Keys.GPS_COUNTRY_CODE].orEmpty(),
            gpsCountryName = prefs[Keys.GPS_COUNTRY_NAME].orEmpty(),
            gpsStatus = prefs[Keys.GPS_STATUS].orEmpty(),
            branchLabel = prefs[Keys.BRANCH_LABEL].orEmpty(),
            visualDiffEnabled = prefs[Keys.VISUAL_DIFF] ?: false,
            selfHealEnabled = prefs[Keys.SELF_HEAL] ?: false
        )
    }

    suspend fun readProfile(): UserProfile = userProfileFlow.first()

    suspend fun readSessionExtras(): SessionExtras = sessionExtrasFlow.first()

    suspend fun saveCredentials(username: String, password: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USERNAME] = username
            prefs[Keys.PASSWORD] = password
            prefs[Keys.IS_REGISTERED] = true
        }
    }

    suspend fun saveProfileImage(uri: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PROFILE_IMAGE_URI] = uri
        }
    }

    suspend fun saveAadhaarImage(uri: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AADHAAR_IMAGE_URI] = uri
        }
    }

    suspend fun saveKycVideo(uri: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.KYC_VIDEO_URI] = uri
        }
    }

    suspend fun savePhone(phone: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PHONE] = phone
        }
    }

    suspend fun saveSelectedDomain(domainId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_DOMAIN] = domainId
        }
    }

    suspend fun markOnboardingComplete(domainId: String? = null) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_ONBOARDING_COMPLETE] = true
            if (!domainId.isNullOrBlank()) {
                prefs[Keys.SELECTED_DOMAIN] = domainId
            }
        }
    }

    suspend fun saveGeoIp(
        ip: String,
        countryCode: String,
        countryName: String,
        languageTag: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.GEO_IP_ADDRESS] = ip
            prefs[Keys.GEO_IP_COUNTRY] = countryCode
            prefs[Keys.GEO_IP_COUNTRY_NAME] = countryName
            prefs[Keys.GEO_LANGUAGE_TAG] = languageTag
        }
    }

    suspend fun saveGps(
        state: String,
        city: String,
        countryCode: String,
        countryName: String,
        statusLabel: String,
        branchLabel: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.GPS_STATE] = state
            prefs[Keys.GPS_CITY] = city
            prefs[Keys.GPS_COUNTRY_CODE] = countryCode
            prefs[Keys.GPS_COUNTRY_NAME] = countryName
            prefs[Keys.GPS_STATUS] = statusLabel
            prefs[Keys.BRANCH_LABEL] = branchLabel
        }
    }

    suspend fun saveDemoToggles(visualDiff: Boolean, selfHeal: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.VISUAL_DIFF] = visualDiff
            prefs[Keys.SELF_HEAL] = selfHeal
        }
    }

    suspend fun updateBalance(balance: Double) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BALANCE] = balance
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}

data class SessionExtras(
    val geoIpAddress: String = "",
    val geoIpCountry: String = "",
    val geoIpCountryName: String = "",
    val geoLanguageTag: String = "",
    val gpsState: String = "",
    val gpsCity: String = "",
    val gpsCountryCode: String = "",
    val gpsCountryName: String = "",
    val gpsStatus: String = "",
    val branchLabel: String = "",
    val visualDiffEnabled: Boolean = false,
    val selfHealEnabled: Boolean = false
)
