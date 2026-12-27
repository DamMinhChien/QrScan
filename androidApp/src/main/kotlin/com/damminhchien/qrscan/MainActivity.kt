package com.damminhchien.qrscan

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.damminhchien.qrscan.ui.AppRoot
import com.damminhchien.qrscan.update.UpdateMonitor
import com.damminhchien.qrscan.update.UpdateNotificationSync
import com.damminhchien.qrscan.update.UpdateNotifier
import com.damminhchien.qrscan.update.UpdateStore
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val updateNotifications = UpdateNotificationSync(this)
    private val updateStore: UpdateStore by inject()
    private val updateMonitor: UpdateMonitor by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) handleIntent(intent)
        updateNotifications.start(updateStore)
        setContent { AppRoot() }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(UpdateNotifier.EXTRA_CHECK_UPDATE, false) == true) {
            lifecycleScope.launch { updateMonitor.checkNow() }
        }
    }
}
