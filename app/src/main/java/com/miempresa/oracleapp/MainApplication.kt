package com.miempresa.oracleapp

import android.app.Application
import com.miempresa.oracleapp.network.SessionManager

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        SessionManager.init(this)
    }
}