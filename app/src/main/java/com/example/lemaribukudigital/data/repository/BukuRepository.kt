package com.example.lemaribukudigital.data.repository

import com.example.lemaribukudigital.data.local.Buku
import com.example.lemaribukudigital.data.local.BukuDao
import kotlinx.coroutines.flow.Flow

// Repository: perantara antara ViewModel dan DAO
// ViewModel tidak perlu tahu detail implementasi Room
class BukuRepository(private val dao: BukuDao) {

    val total: Flow<Int> = dao.total()
    val totalDibaca: Flow<Int> = dao.totalDibaca()
    val daftarKategori: Flow<List<String>> = dao.daftarKategori()

    fun cari(query: String, status: Boolean?): Flow<List<Buku>> = dao.cari(query, status)
    fun observe(id: Long): Flow<Buku?> = dao.observeById(id)
    suspend fun ambil(id: Long): Buku? = dao.getById(id)

    suspend fun tambah(buku: Buku): Long = dao.insert(buku)
    suspend fun ubah(buku: Buku) = dao.update(buku)
    suspend fun hapus(buku: Buku) = dao.delete(buku)

    suspend fun setStatus(id: Long, sudahDibaca: Boolean) = dao.setStatus(id, sudahDibaca)
    suspend fun setRangkuman(id: Long, rangkuman: String) = dao.setRangkuman(id, rangkuman)
}
