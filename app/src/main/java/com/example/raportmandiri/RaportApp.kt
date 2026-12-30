package com.example.raportmandiri

import android.app.Application
import com.example.raportmandiri.data.local.TokenStore

class RaportApp : Application() {
    override fun onCreate() {
        super.onCreate()
        TokenStore.init(this)
    }
}
