package com.example.lemaribukudigital

import android.app.Application
import android.content.Context
import com.example.lemaribukudigital.data.local.BukuDatabase
import com.example.lemaribukudigital.data.pref.SettingsRepository
import com.example.lemaribukudigital.data.repository.BukuRepository

// AppContainer: DI manual tanpa Hilt agar mudah dijelaskan di laporan
// Menyimpan satu instance repository yang dibagikan ke semua ViewModel
class AppContainer(context: Context) {
    private val db = BukuDatabase.get(context)
    val bukuRepository = BukuRepository(db.bukuDao())
    val settingsRepository = SettingsRepository(context.applicationContext)
}

// Application class: titik awal pembuatan AppContainer
class LemariBukuApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
