package com.demobank.app.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/**
 * Offline from ConnectivityManager.
 *
 * Low network is **measured download speed only** (Wi‑Fi, SIM, 4G — does not
 * matter). Android's advertised link speed is ignored because it stays high
 * (e.g. 28404 kbps) even when BrowserStack throttles 2G/Edge.
 *
 * If measured throughput is ≤ 250 kbps, the UI shows a low-network popup.
 */
class NetworkStatusMonitor(
    context: Context,
    /** When false (app overlay), OK state ignores kbps so probes do not recompose the whole UI. */
    private val reportThroughput: Boolean = false
) {

    private val connectivity = context.applicationContext.getSystemService(ConnectivityManager::class.java)
    private val handler = Handler(Looper.getMainLooper())
    private val probeExecutor = Executors.newSingleThreadExecutor()

    private val _state = MutableStateFlow(NetworkUiState(NetworkKind.OK, "Network", 0))
    val state: StateFlow<NetworkUiState> = _state.asStateFlow()

    private var pending: NetworkUiState? = null
    @Volatile private var running = false
    @Volatile private var measuredKbps: Int? = null

    private val commitPending = Runnable {
        pending?.let { _state.value = it }
        pending = null
    }

    private val probeTick = object : Runnable {
        override fun run() {
            if (!running) return
            probeExecutor.execute {
                if (!running) return@execute
                if (hasInternet()) {
                    measureDownloadKbps()?.let { measuredKbps = it }
                } else {
                    measuredKbps = null
                }
                handler.post {
                    if (!running) return@post
                    publish(immediate = true)
                    handler.postDelayed(this, PROBE_INTERVAL_MS)
                }
            }
        }
    }

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) = publish()
        override fun onLost(network: Network) = publish()
        override fun onUnavailable() = publish()
        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) = publish()
        override fun onBlockedStatusChanged(network: Network, blocked: Boolean) = publish()
    }

    fun start() {
        stop()
        running = true
        publish(immediate = true)
        runCatching { connectivity.registerDefaultNetworkCallback(callback) }
        handler.post(probeTick)
    }

    fun stop() {
        running = false
        measuredKbps = null
        handler.removeCallbacks(commitPending)
        handler.removeCallbacks(probeTick)
        runCatching { connectivity.unregisterNetworkCallback(callback) }
    }

    private fun publish(immediate: Boolean = false) {
        val next = readState()
        val current = _state.value
        if (next == current) {
            handler.removeCallbacks(commitPending)
            pending = null
            return
        }
        if (immediate) {
            handler.removeCallbacks(commitPending)
            pending = null
            _state.value = next
            return
        }
        pending = next
        handler.removeCallbacks(commitPending)
        val delayMs = when {
            next.kind == NetworkKind.OFFLINE -> OFFLINE_CONFIRM_MS
            current.kind == NetworkKind.OFFLINE -> RECOVER_MS
            else -> 400L
        }
        handler.postDelayed(commitPending, delayMs)
    }

    private fun readState(): NetworkUiState {
        if (!hasInternet()) {
            return NetworkUiState(NetworkKind.OFFLINE, "Offline", 0)
        }
        val kbps = measuredKbps
        if (kbps != null && kbps <= SLOW_MAX_KBPS) {
            return NetworkUiState(NetworkKind.LOW, "Low speed", kbps)
        }
        val shown = if (reportThroughput) (kbps ?: 0) else 0
        return NetworkUiState(NetworkKind.OK, "Network", shown)
    }

    private fun hasInternet(): Boolean {
        val network = connectivity.activeNetwork ?: return false
        val caps = connectivity.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    /**
     * Times the download after TCP/TLS so latency does not look like low speed.
     * Returns null if the probe could not run (caller keeps the last sample).
     */
    private fun measureDownloadKbps(): Int? {
        val network = connectivity.activeNetwork ?: return null
        return measureFrom(network, PROBE_URL) ?: measureFrom(network, PROBE_URL_FALLBACK)
    }

    private fun measureFrom(network: Network, url: String): Int? {
        var connection: HttpURLConnection? = null
        return try {
            connection = network.openConnection(URL(url)) as HttpURLConnection
            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
            connection.instanceFollowRedirects = true
            connection.useCaches = false
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept-Encoding", "identity")
            connection.setRequestProperty("Cache-Control", "no-cache")
            connection.connect()

            val stream = connection.inputStream
            val buffer = ByteArray(4096)
            var total = 0
            val started = SystemClock.elapsedRealtime()
            while (total < PROBE_BYTES) {
                val read = stream.read(buffer)
                if (read <= 0) break
                total += read
            }
            val elapsedMs = (SystemClock.elapsedRealtime() - started).coerceAtLeast(1L)
            runCatching { stream.close() }
            if (total < MIN_BYTES) return null
            ((total.toLong() * 8L) / elapsedMs).toInt()
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    companion object {
        private const val OFFLINE_CONFIRM_MS = 900L
        private const val RECOVER_MS = 150L
        private const val PROBE_INTERVAL_MS = 8_000L
        private const val CONNECT_TIMEOUT_MS = 5_000
        private const val READ_TIMEOUT_MS = 8_000
        private const val PROBE_BYTES = 8_192
        private const val MIN_BYTES = 2_048
        /** 2G (~50) and Edge (~250) both fall at or under this. */
        private const val SLOW_MAX_KBPS = 250
        private const val PROBE_URL = "https://speed.cloudflare.com/__down?bytes=8192"
        private const val PROBE_URL_FALLBACK = "https://jsonplaceholder.typicode.com/todos/1"
    }
}

enum class NetworkKind { OFFLINE, LOW, OK }

data class NetworkUiState(
    val kind: NetworkKind,
    val generation: String,
    val downstreamKbps: Int
)
