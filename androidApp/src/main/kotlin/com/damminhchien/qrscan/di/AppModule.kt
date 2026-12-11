package com.damminhchien.qrscan.di

import androidx.room.Room
import com.damminhchien.qrscan.data.AppDatabase
import com.damminhchien.qrscan.data.CodeRepository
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
}
