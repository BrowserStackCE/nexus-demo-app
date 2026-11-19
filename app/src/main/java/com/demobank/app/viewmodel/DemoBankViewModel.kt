package com.demobank.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.demobank.app.data.api.NetworkRepository
import com.demobank.app.data.local.UserPreferencesRepository
import com.demobank.app.data.model.Transaction
import com.demobank.app.data.model.UserProfile
import com.demobank.app.util.GpsBranchHelper
import com.demobank.app.util.LocaleIpHelper
import com.demobank.app.util.OtpSmsHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.round

/**
 * Single source of truth for DemoBank local state + network demo calls.
 * Persistence: DataStore. In-memory UI state: StateFlow.
 */
class DemoBankViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = UserPreferencesRepository(application)
    private val network = NetworkRepository()

    val userProfile: StateFlow<UserProfile> = prefs.userProfileFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserProfile())

    private val _uiState = MutableStateFlow(DemoBankUiState())
    val uiState: StateFlow<DemoBankUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val extras = prefs.readSessionExtras()
            _uiState.update {
                it.copy(
                    geoIpAddress = extras.geoIpAddress,
                    geoIpCountry = extras.geoIpCountry,
                    geoIpCountryName = extras.geoIpCountryName,
                    geoLanguageTag = extras.geoLanguageTag,
                    branchStateName = extras.gpsState,
                    gpsCityName = extras.gpsCity,
                    gpsCountryCode = extras.gpsCountryCode,
                    gpsCountryName = extras.gpsCountryName,
                    gpsStatusLabel = extras.gpsStatus,
                    branchLabel = extras.branchLabel.ifBlank { "DemoBank" },
                    visualDiffEnabled = extras.visualDiffEnabled,
                    selfHealEnabled = extras.selfHealEnabled
                )
            }
        }
    }

    fun setVisualDiffEnabled(enabled: Boolean) {
        _uiState.update { it.copy(visualDiffEnabled = enabled) }
        viewModelScope.launch {
            prefs.saveDemoToggles(enabled, _uiState.value.selfHealEnabled)
        }
    }

    fun setSelfHealEnabled(enabled: Boolean) {
        _uiState.update { it.copy(selfHealEnabled = enabled) }
        viewModelScope.launch {
            prefs.saveDemoToggles(_uiState.value.visualDiffEnabled, enabled)
        }
    }

    fun fireShowcaseTraffic() {
        viewModelScope.launch {
            _uiState.update { it.copy(isFiringNetwork = true, networkLogLines = emptyList()) }
            val lines = network.fireShowcaseTraffic()
            _uiState.update { it.copy(isFiringNetwork = false, networkLogLines = lines) }
        }
    }

    suspend fun readPersistedProfile(): UserProfile = prefs.readProfile()

    fun saveSelectedDomain(domainId: String) {
        viewModelScope.launch { prefs.saveSelectedDomain(domainId) }
    }

    // ── Auth (ReqRes network traffic) ──────────────────────────────────────

    /**
     * Fires POST https://reqres.in/api/login, then always saves credentials
     * locally and continues — API outcome does not block the demo flow.
     */
    fun registerOrLogin(username: String, password: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            // Known ReqRes demo user often returns 200; any username still triggers traffic
            val apiEmail = if (username.contains("@")) username else "$username@demobank.test"
            network.login(email = "eve.holt@reqres.in", password = "cityslicka")

            prefs.saveCredentials(username = username.ifBlank { apiEmail }, password = password)
            _uiState.update { it.copy(isLoading = false) }
            onDone()
        }
    }

    // ── Profile / KYC media ────────────────────────────────────────────────

    fun saveProfileImage(uri: String) {
        viewModelScope.launch { prefs.saveProfileImage(uri) }
    }

    fun saveAadhaarImage(uri: String) {
        viewModelScope.launch { prefs.saveAadhaarImage(uri) }
    }

    fun saveKycVideo(uri: String) {
        viewModelScope.launch { prefs.saveKycVideo(uri) }
    }

    // ── Phone & OTP ────────────────────────────────────────────────────────

    /**
     * Saves phone, sends real SMS: "here is otp to verify device 1234",
     * then advances to OTP entry. OTP to verify is always [VALID_OTP].
     */
    fun sendOtp(phone: String, onSent: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, otpSent = false) }
            prefs.savePhone(phone)

            if (!OtpSmsHelper.hasSendSmsPermission(getApplication())) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = getApplication<Application>()
                            .getString(com.demobank.app.R.string.otp_permission_required)
                    )
                }
                return@launch
            }

            val smsError = withContext(Dispatchers.IO) {
                OtpSmsHelper.sendOtpSms(getApplication(), phone)
            }

            if (smsError != null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = getApplication<Application>()
                            .getString(com.demobank.app.R.string.otp_sms_failed, smsError)
                    )
                }
                return@launch
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    otpSent = true,
                    errorMessage = null,
                    otpSentTo = phone
                )
            }
            onSent()
        }
    }

    /** Only "1234" is accepted — matches the SMS body. */
    fun verifyOtp(
        otp: String,
        domainId: String? = null,
        completeOnboarding: Boolean = true,
        onSuccess: () -> Unit
    ) {
        if (otp == VALID_OTP) {
            viewModelScope.launch {
                if (completeOnboarding) {
                    prefs.markOnboardingComplete(domainId)
                }
                _uiState.update { it.copy(errorMessage = null, otpSent = false) }
                onSuccess()
            }
        } else {
            _uiState.update {
                it.copy(
                    errorMessage = getApplication<Application>()
                        .getString(com.demobank.app.R.string.invalid_otp)
                )
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    // ── Dashboard transactions (JSONPlaceholder) ───────────────────────────

    fun loadTransactions() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingTransactions = true, errorMessage = null) }
            network.fetchPosts()
                .onSuccess { posts ->
                    val transactions = posts.take(5).mapIndexed { index, post ->
                        val amount = round((10 + index * 37.5) * 100) / 100.0
                        Transaction(
                            id = post.id,
                            title = post.title.replaceFirstChar { it.uppercase() },
                            amount = amount,
                            isCredit = index % 2 == 0
                        )
                    }
                    _uiState.update {
                        it.copy(isLoadingTransactions = false, transactions = transactions)
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoadingTransactions = false,
                            errorMessage = e.message ?: "Failed to load transactions",
                            transactions = emptyList()
                        )
                    }
                }
        }
    }

    // ── Geo-IP language + GPS branch ───────────────────────────────────────

    /** Re-check public IP (e.g. after BrowserStack region change) and apply FR/ES. */
    fun refreshGeoIpLanguage() {
        viewModelScope.launch {
            val result = LocaleIpHelper.applyLanguageFromIp(getApplication())
            if (result != null) {
                prefs.saveGeoIp(
                    ip = result.ip,
                    countryCode = result.countryCode,
                    countryName = result.countryName,
                    languageTag = result.languageTag
                )
            }
            _uiState.update {
                it.copy(
                    geoIpAddress = result?.ip.orEmpty(),
                    geoIpCountry = result?.countryCode.orEmpty(),
                    geoIpCountryName = result?.countryName.orEmpty(),
                    geoLanguageTag = result?.languageTag.orEmpty()
                )
            }
        }
    }

    /**
     * Reads GPS, reverse-geocodes admin/state area, and sets branch label
     * e.g. "DemoBank (California)".
     */
    fun resolveGpsBranch() {
        viewModelScope.launch {
            _uiState.update { it.copy(isResolvingBranch = true) }
            val info = GpsBranchHelper.resolveBranch(getApplication())
            val branchLabel = if (!info.stateName.isNullOrBlank()) {
                "DemoBank (${info.stateName})"
            } else {
                "DemoBank"
            }
            prefs.saveGps(
                state = info.stateName.orEmpty(),
                city = info.cityName.orEmpty(),
                countryCode = info.countryCode.orEmpty(),
                countryName = info.countryName.orEmpty(),
                statusLabel = info.statusLabel,
                branchLabel = branchLabel
            )
            _uiState.update {
                it.copy(
                    isResolvingBranch = false,
                    gpsEnabled = info.gpsEnabled,
                    gpsStatusLabel = info.statusLabel,
                    branchStateName = info.stateName.orEmpty(),
                    branchLabel = branchLabel,
                    gpsCityName = info.cityName.orEmpty(),
                    gpsCountryCode = info.countryCode.orEmpty(),
                    gpsCountryName = info.countryName.orEmpty()
                )
            }
        }
    }

    // ── Balance ────────────────────────────────────────────────────────────

    fun deposit(amount: Double, onSuccess: (Double) -> Unit) {
        if (amount <= 0) {
            _uiState.update { it.copy(errorMessage = "Enter a valid amount greater than 0.") }
            return
        }
        viewModelScope.launch {
            val newBalance = userProfile.value.balance + amount
            prefs.updateBalance(newBalance)
            _uiState.update { it.copy(errorMessage = null, lastReceiptAmount = amount) }
            onSuccess(amount)
        }
    }

    fun withdraw(amount: Double, onSuccess: () -> Unit) {
        val current = userProfile.value.balance
        when {
            amount <= 0 -> {
                _uiState.update { it.copy(errorMessage = "Enter a valid amount greater than 0.") }
            }
            amount > current -> {
                _uiState.update { it.copy(errorMessage = "Insufficient balance.") }
            }
            else -> {
                viewModelScope.launch {
                    prefs.updateBalance(current - amount)
                    _uiState.update { it.copy(errorMessage = null) }
                    onSuccess()
                }
            }
        }
    }

    fun setCartItem(item: CartItem) {
        _uiState.update { it.copy(cartItem = item) }
    }

    fun setUploadedReportName(name: String) {
        _uiState.update { it.copy(uploadedReportName = name) }
    }

    fun setScannedBarcode(rawValue: String, format: String) {
        _uiState.update { it.copy(lastBarcodeRaw = rawValue, lastBarcodeFormat = format) }
    }

    companion object {
        const val VALID_OTP = "1234"
        const val BANK_NAME = "DemoBank"
        val BARCODE_SAMPLE_PRODUCT = CartItem(
            name = "Nexus Sample Barcode Pack",
            sku = "8901234567890",
            price = 19.99,
            source = "barcode"
        )
    }
}

data class DemoBankUiState(
    val isLoading: Boolean = false,
    val isLoadingTransactions: Boolean = false,
    val otpSent: Boolean = false,
    val otpSentTo: String = "",
    val errorMessage: String? = null,
    val transactions: List<Transaction> = emptyList(),
    val lastReceiptAmount: Double = 0.0,
    // Geo-IP
    val geoIpAddress: String = "",
    val geoIpCountry: String = "",
    val geoIpCountryName: String = "",
    // GPS branch
    val isResolvingBranch: Boolean = false,
    val gpsEnabled: Boolean = false,
    val gpsStatusLabel: String = "",
    val branchStateName: String = "",
    val branchLabel: String = "DemoBank",
    val cartItem: CartItem? = null,
    val uploadedReportName: String = "",
    val lastBarcodeRaw: String = "",
    val lastBarcodeFormat: String = "",
    val geoLanguageTag: String = "",
    val gpsCityName: String = "",
    val gpsCountryCode: String = "",
    val gpsCountryName: String = "",
    val visualDiffEnabled: Boolean = false,
    val selfHealEnabled: Boolean = false,
    val isFiringNetwork: Boolean = false,
    val networkLogLines: List<String> = emptyList()
)

data class CartItem(
    val name: String,
    val sku: String,
    val price: Double,
    val source: String = "catalog"
)
