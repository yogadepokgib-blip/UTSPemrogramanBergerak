package com.example.lemaribukudigital.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Database Room: singleton agar hanya ada satu instance di seluruh aplikasi
@Database(entities = [Buku::class], version = 1, exportSchema = false)
abstract class BukuDatabase : RoomDatabase() {

    abstract fun bukuDao(): BukuDao

    companion object {
        @Volatile private var INSTANCE: BukuDatabase? = null

        fun get(context: Context): BukuDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BukuDatabase::class.java,
                    "lemari_buku.db"
                ).build().also { INSTANCE = it }
            }
    }
}
