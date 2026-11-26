package com.example.lemaribukudigital.ui.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemaribukudigital.data.local.Buku
import com.example.lemaribukudigital.data.repository.BukuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Kategori default yang selalu muncul sebagai saran
private val KATEGORI_DEFAULT = listOf("Novel", "Teknologi", "Biografi", "Sains", "Sejarah", "Agama")
private const val BATAS_JUDUL = 100

// UiState form: validasi, loading, daftar saran kategori
data class FormUiState(
    val isEdit: Boolean = false,
    val judul: String = "",
    val penulis: String = "",
    val kategori: String = "",
    val sudahDibaca: Boolean = false,
    val judulError: String? = null,
    val kategoriSaran: List<String> = KATEGORI_DEFAULT,
    val sedangMenyimpan: Boolean = false
)

class FormBukuViewModel(
    savedStateHandle: SavedStateHandle,
    private val repo: BukuRepository
) : ViewModel() {

    // bukuId = -1 artinya mode tambah; > 0 artinya mode ubah
    private val bukuId: Long = savedStateHandle["bukuId"] ?: -1L
    private var rangkumanAsli: String = ""  // Rangkuman lama dipertahankan saat ubah data

    private val _ui = MutableStateFlow(FormUiState(isEdit = bukuId != -1L))
    val uiState: StateFlow<FormUiState> = _ui.asStateFlow()

    init {
        if (bukuId != -1L) {
            // Mode ubah: pre-fill form dengan data buku yang ada
            viewModelScope.launch {
                repo.ambil(bukuId)?.let { b ->
                    rangkumanAsli = b.rangkuman
                    _ui.update {
                        it.copy(judul = b.judul, penulis = b.penulis, kategori = b.kategori, sudahDibaca = b.sudahDibaca)
                    }
                }
            }
        }
        // Gabungkan kategori default + kategori dari database (tanpa duplikat)
        viewModelScope.launch {
            repo.daftarKategori.collect { daftar ->
                _ui.update {
                    it.copy(kategoriSaran = (KATEGORI_DEFAULT + daftar).distinctBy { k -> k.lowercase() })
                }
            }
        }
    }

    // Handler perubahan field (judul dibatasi 100 karakter)
    fun onJudulChange(teks: String) = _ui.update { it.copy(judul = teks.take(BATAS_JUDUL), judulError = null) }
    fun onPenulisChange(teks: String) = _ui.update { it.copy(penulis = teks) }
    fun onKategoriChange(teks: String) = _ui.update { it.copy(kategori = teks) }
    fun onStatusChange(sudah: Boolean) = _ui.update { it.copy(sudahDibaca = sudah) }

    // Simpan buku: validasi judul kosong, lalu insert/update ke Room
    fun simpan(onSelesai: (pesan: String) -> Unit) {
        val s = _ui.value
        if (s.sedangMenyimpan) return

        val judul = s.judul.trim()
        // Validasi: judul wajib diisi
        if (judul.isEmpty()) {
            _ui.update { it.copy(judulError = "Judul buku wajib diisi, ya.") }
            return
        }

        viewModelScope.launch {
            _ui.update { it.copy(sedangMenyimpan = true) }
            val buku = Buku(
                id = if (s.isEdit) bukuId else 0,
                judul = judul,
                penulis = s.penulis.trim(),
                kategori = s.kategori.trim(),
                sudahDibaca = s.sudahDibaca,
                rangkuman = rangkumanAsli   // Rangkuman lama tidak hilang saat ubah data
            )
            if (s.isEdit) {
                repo.ubah(buku)
                onSelesai("Perubahan disimpan")
            } else {
                repo.tambah(buku)
                onSelesai("\"$judul\" ditambahkan ke lemari")
            }
        }
    }
}
