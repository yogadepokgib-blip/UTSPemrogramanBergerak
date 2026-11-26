package com.example.lemaribukudigital.ui.detail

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

// UiState untuk layar detail: mode tulis rangkuman, dialog hapus, dll.
data class DetailUiState(
    val buku: Buku? = null,
    val isLoading: Boolean = true,
    val sedangMenulisRangkuman: Boolean = false,
    val draftRangkuman: String = "",
    val tampilDialogHapus: Boolean = false
)

class DetailBukuViewModel(
    savedStateHandle: SavedStateHandle,
    private val repo: BukuRepository
) : ViewModel() {

    // bukuId dibaca dari argumen navigasi lewat SavedStateHandle
    private val bukuId: Long = checkNotNull(savedStateHandle["bukuId"])

    private val _ui = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _ui.asStateFlow()

    init {
        // Amati buku secara reaktif: UI otomatis update saat data berubah
        viewModelScope.launch {
            repo.observe(bukuId).collect { buku ->
                _ui.update { it.copy(buku = buku, isLoading = false) }
            }
        }
    }

    // Toggle status sudah/belum dibaca
    fun toggleStatus() {
        val buku = _ui.value.buku ?: return
        viewModelScope.launch { repo.setStatus(buku.id, !buku.sudahDibaca) }
    }

    // Mulai mode tulis rangkuman: isi draft dengan rangkuman lama
    fun mulaiTulisRangkuman() = _ui.update {
        it.copy(sedangMenulisRangkuman = true, draftRangkuman = it.buku?.rangkuman.orEmpty())
    }
    fun ubahDraft(teks: String) = _ui.update { it.copy(draftRangkuman = teks) }
    // Batal tulis: Back handler memanggil fungsi ini
    fun batalTulis() = _ui.update { it.copy(sedangMenulisRangkuman = false) }

    // Simpan rangkuman ke Room (hanya field rangkuman yang diupdate)
    fun simpanRangkuman() {
        val draf = _ui.value.draftRangkuman.trim()
        viewModelScope.launch {
            repo.setRangkuman(bukuId, draf)
            _ui.update { it.copy(sedangMenulisRangkuman = false) }
        }
    }

    fun tampilDialogHapus(tampil: Boolean) = _ui.update { it.copy(tampilDialogHapus = tampil) }

    // Hapus buku lalu panggil callback navigasi kembali ke Daftar
    fun hapus(onSelesai: () -> Unit) {
        val buku = _ui.value.buku ?: return
        viewModelScope.launch {
            repo.hapus(buku)
            onSelesai()
        }
    }
}
