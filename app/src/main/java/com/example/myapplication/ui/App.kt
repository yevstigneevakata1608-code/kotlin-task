package com.example.myapplication.ui

import android.app.Application
import com.example.myapplication.di.AppDI

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        AppDI.init(this)
    }
}


