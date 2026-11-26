package com.example.lemaribukudigital.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Entity Room: satu baris tabel = satu objek Buku
@Entity(tableName = "buku")
data class Buku(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val judul: String,
    val penulis: String = "",
    val kategori: String = "",
    val sudahDibaca: Boolean = false,
    val rangkuman: String = ""
)
