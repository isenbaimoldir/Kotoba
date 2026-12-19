package com.example.kotoba

import android.app.Application
import android.util.Log
import com.example.kotoba.di.appModule
import com.example.kotoba.di.databaseModule
import com.example.kotoba.di.firebaseModule
import com.example.kotoba.di.networkModule
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class KotobaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        startKoin {
            androidLogger()
            androidContext(this@KotobaApp)
            modules(networkModule, appModule, firebaseModule, databaseModule)
        }

        // Fetch and print FCM Device Token to Logcat on startup
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                Log.d("FCM_TOKEN", "========================================")
                Log.d("FCM_TOKEN", "DEVICE FCM TOKEN: $token")
                Log.d("FCM_TOKEN", "========================================")
            } else {
                Log.w("FCM_TOKEN", "Fetching FCM registration token failed", task.exception)
            }
        }
    }
}
