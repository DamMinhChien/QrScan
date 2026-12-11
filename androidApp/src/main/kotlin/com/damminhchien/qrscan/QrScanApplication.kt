package com.damminhchien.qrscan

import android.app.Application
import com.damminhchien.qrscan.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class QrScanApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@QrScanApplication)
            modules(appModule)
        }
    }
}
