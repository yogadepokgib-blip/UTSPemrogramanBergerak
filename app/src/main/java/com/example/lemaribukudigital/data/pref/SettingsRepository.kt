package com.example.lemaribukudigital.data.pref

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// DataStore hanya untuk preferensi ringan: mode_ringkas
// Penggunaan DataStore (bukan Room) karena ini hanya 1 nilai boolean sederhana
private val Context.dataStore by preferencesDataStore(name = "pengaturan")

class SettingsRepository(private val context: Context) {

    private val kunciModeRingkas = booleanPreferencesKey("mode_ringkas")

    // Flow mode ringkas: auto-emit saat nilai berubah
    val modeRingkas: Flow<Boolean> = context.dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { it[kunciModeRingkas] ?: false }

    // Simpan preferensi mode ringkas
    suspend fun setModeRingkas(aktif: Boolean) {
        context.dataStore.edit { it[kunciModeRingkas] = aktif }
    }
}
