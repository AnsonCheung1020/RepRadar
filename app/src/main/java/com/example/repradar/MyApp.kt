// app/src/main/java/com/example/repradar/MyApp.kt
package com.example.repradar

import android.app.Application
import com.example.repradar.repository.FirestoreRepository
import com.example.repradar.ui.TrackingViewModel
import com.google.firebase.firestore.FirebaseFirestore

import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.dsl.module

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MyApp)
            modules(appModule)
        }
    }
}

val appModule = module {
    single { FirebaseFirestore.getInstance() }
    single { FirestoreRepository(get()) }
    
}