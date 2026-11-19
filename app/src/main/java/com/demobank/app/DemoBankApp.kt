package com.demobank.app

import android.app.Application
import com.demobank.app.util.LocaleIpHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DemoBankApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        // BrowserStack IP / region change → auto switch FR / ES strings
        appScope.launch {
            LocaleIpHelper.applyLanguageFromIp(this@DemoBankApp)
        }
    }
}
