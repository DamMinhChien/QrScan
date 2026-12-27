package com.damminhchien.qrscan.di

import androidx.room.Room
import com.damminhchien.qrscan.AppInfo
import com.damminhchien.qrscan.data.AppDatabase
import com.damminhchien.qrscan.data.CodeRepository
import com.damminhchien.qrscan.update.UpdateChecker
import com.damminhchien.qrscan.update.UpdateMonitor
import com.damminhchien.qrscan.update.UpdateStore
import com.damminhchien.qrscan.whatsnew.WhatsNewStore
import org.koin.dsl.module

val appModule = module {
    single {
        Room.databaseBuilder(
            get(),
            AppDatabase::class.java,
            "qrscan.db",
        ).build()
    }
    single { get<AppDatabase>().scanDao() }
    single { get<AppDatabase>().savedCodeDao() }
    single { CodeRepository(get(), get()) }
    single { UpdateChecker(AppInfo.version(get())) }
    single { UpdateStore(get()) }
    single { UpdateMonitor(get(), get()) }
    single { WhatsNewStore(get()) }
}
