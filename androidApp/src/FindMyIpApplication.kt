package com.maksimowiczm.findmyip.app

import android.app.Application
import com.maksimowiczm.findmyip.app.di.initKoinApplication
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class FindMyIpApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        val koinApplication = initKoinApplication { androidContext(this@FindMyIpApplication) }
        startKoin(koinApplication)
    }
}
