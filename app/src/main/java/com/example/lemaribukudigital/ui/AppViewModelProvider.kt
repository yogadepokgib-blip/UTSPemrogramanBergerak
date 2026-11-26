package com.example.lemaribukudigital.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lemaribukudigital.LemariBukuApp
import com.example.lemaribukudigital.ui.daftar.DaftarBukuViewModel
import com.example.lemaribukudigital.ui.detail.DetailBukuViewModel
import com.example.lemaribukudigital.ui.form.FormBukuViewModel

// Helper: mengambil instance LemariBukuApp dari CreationExtras
private fun CreationExtras.app(): LemariBukuApp = this[APPLICATION_KEY] as LemariBukuApp

// AppViewModelProvider: factory DI manual untuk semua ViewModel
// Menghubungkan ViewModel dengan Repository dari AppContainer
object AppViewModelProvider {
    val Factory = viewModelFactory {
        // DaftarBukuViewModel membutuhkan BukuRepository + SettingsRepository
        initializer {
            DaftarBukuViewModel(app().container.bukuRepository, app().container.settingsRepository)
        }
        // DetailBukuViewModel membutuhkan SavedStateHandle (untuk bukuId) + BukuRepository
        initializer {
            DetailBukuViewModel(this.createSavedStateHandle(), app().container.bukuRepository)
        }
        // FormBukuViewModel membutuhkan SavedStateHandle (untuk bukuId opsional) + BukuRepository
        initializer {
            FormBukuViewModel(this.createSavedStateHandle(), app().container.bukuRepository)
        }
    }
}
