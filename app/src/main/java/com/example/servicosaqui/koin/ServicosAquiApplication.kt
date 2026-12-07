package com.example.servicosaqui.koin

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ServicosAquiApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@ServicosAquiApplication)
            modules(databaseModule, appModule)
        }
    }
}
