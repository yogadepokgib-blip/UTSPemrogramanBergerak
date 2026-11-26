package com.example.lemaribukudigital.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// DAO: antarmuka antara Room dan Repository
@Dao
interface BukuDao {

    /** Fitur #10: cari berdasarkan judul/penulis/kategori + filter status (null = semua). */
    @Query(
        """
        SELECT * FROM buku
        WHERE (judul LIKE '%' || :query || '%'
            OR penulis LIKE '%' || :query || '%'
            OR kategori LIKE '%' || :query || '%')
          AND (:status IS NULL OR sudahDibaca = :status)
        ORDER BY id DESC
        """
    )
    fun cari(query: String, status: Boolean?): Flow<List<Buku>>

    // Amati satu buku secara reaktif (dipakai di DetailBukuViewModel)
    @Query("SELECT * FROM buku WHERE id = :id")
    fun observeById(id: Long): Flow<Buku?>

    // Ambil satu buku secara suspend (dipakai di FormBukuViewModel)
    @Query("SELECT * FROM buku WHERE id = :id")
    suspend fun getById(id: Long): Buku?

    @Insert
    suspend fun insert(buku: Buku): Long

    @Update
    suspend fun update(buku: Buku)

    @Delete
    suspend fun delete(buku: Buku)

    // Update hanya kolom status baca
    @Query("UPDATE buku SET sudahDibaca = :status WHERE id = :id")
    suspend fun setStatus(id: Long, status: Boolean)

    // Update hanya kolom rangkuman
    @Query("UPDATE buku SET rangkuman = :rangkuman WHERE id = :id")
    suspend fun setRangkuman(id: Long, rangkuman: String)

    // Statistik untuk ProgressHeader
    @Query("SELECT COUNT(*) FROM buku")
    fun total(): Flow<Int>

    @Query("SELECT COUNT(*) FROM buku WHERE sudahDibaca = 1")
    fun totalDibaca(): Flow<Int>

    // Daftar kategori unik untuk saran di FormBukuScreen
    @Query("SELECT DISTINCT kategori FROM buku WHERE kategori != '' ORDER BY kategori")
    fun daftarKategori(): Flow<List<String>>
}
