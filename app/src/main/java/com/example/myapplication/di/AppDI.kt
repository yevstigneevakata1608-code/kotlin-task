package com.example.myapplication.di

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.example.myapplication.data.local.FiltersDataStore
import com.example.myapplication.data.local.db.AppDatabase
import com.example.myapplication.data.repository.ProfileRepository

class BadgeCache {
    @Volatile var showFiltersBadge: Boolean = false
}

object AppDI {
    private lateinit var appContext: Context
    val badgeCache: BadgeCache by lazy { BadgeCache() }
    val filtersDataStore: FiltersDataStore by lazy { FiltersDataStore(appContext) }
    val profileRepository: ProfileRepository by lazy { ProfileRepository(appContext) }
    val db: AppDatabase by lazy {
        Room.databaseBuilder(appContext, AppDatabase::class.java, "app.db").build()
    }

    fun init(app: Application) {
        appContext = app.applicationContext
    }
}


