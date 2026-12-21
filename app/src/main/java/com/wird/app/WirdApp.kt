package com.wird.app

import android.app.Application
import com.wird.app.data.AppContainer

class WirdApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
