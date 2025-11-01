package com.digii.gyanhub

import android.app.Application
import com.google.firebase.FirebaseApp

class GyanHubApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}


