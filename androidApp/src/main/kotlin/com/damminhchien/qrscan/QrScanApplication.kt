package com.damminhchien.qrscan

import android.app.Application
import com.damminhchien.qrscan.di.appModule
import com.damminhchien.qrscan.update.UpdateStore
import com.damminhchien.qrscan.update.UpdateWorker
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin

class QrScanApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@QrScanApplication)
            modules(appModule)
        }
        val store = GlobalContext.get().get<UpdateStore>()
        if (store.notifyOnUpdate) UpdateWorker.schedule(this) else UpdateWorker.cancel(this)
    }
}
