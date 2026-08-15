package com.iqbalansyori.shaum

import android.app.Application
import com.iqbalansyori.shaum.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ShaumApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@ShaumApplication)
            modules(appModule)
        }
    }
}
