package com.example.lemaribukudigital.ui.daftar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lemaribukudigital.data.local.Buku
import com.example.lemaribukudigital.data.pref.SettingsRepository
import com.example.lemaribukudigital.data.repository.BukuRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Filter status bacaan: null = semua, false = belum, true = sudah
enum class StatusFilter(val label: String, val nilai: Boolean?) {
    SEMUA("Semua", null),
    BELUM("Belum dibaca", false),
    SUDAH("Sudah dibaca", true)
}

// UiState: satu-satunya sumber kebenaran untuk DaftarBukuScreen
data class DaftarUiState(
    val buku: List<Buku> = emptyList(),
    val query: String = "",
    val filter: StatusFilter = StatusFilter.SEMUA,
    val modeRingkas: Boolean = false,
    val total: Int = 0,
    val totalDibaca: Int = 0,
    val isLoading: Boolean = true
)

// Event satu kali yang dikirim ke UI (tidak di-replay)
sealed interface DaftarEvent {
    data class BukuDihapus(val judul: String) : DaftarEvent
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class DaftarBukuViewModel(
    private val repo: BukuRepository,
    private val settings: SettingsRepository
) : ViewModel() {

    // State pencarian dan filter
    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(StatusFilter.SEMUA)

    // Channel untuk event satu kali (hapus → Snackbar)
    private val _events = Channel<DaftarEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    // Menyimpan buku yang dihapus sementara untuk fitur "Urungkan"
    private var terakhirDihapus: Buku? = null

    // flatMapLatest: batalkan query lama saat kata kunci/filter berubah
    // debounce 200ms: kurangi query beruntun saat mengetik cepat
    private val hasilFlow = combine(query.debounce(200), filter) { q, f -> q to f }
        .flatMapLatest { (q, f) -> repo.cari(q.trim(), f.nilai) }

    private val statistikFlow = combine(repo.total, repo.totalDibaca) { a, b -> a to b }

    // combine: gabungkan semua flow menjadi satu UiState
    // stateIn: konversikan ke StateFlow agar bisa di-collect oleh Compose
    val uiState: StateFlow<DaftarUiState> = combine(
        query, filter, hasilFlow, statistikFlow, settings.modeRingkas
    ) { q, f, daftar, stat, ringkas ->
        DaftarUiState(
            buku = daftar, query = q, filter = f, modeRingkas = ringkas,
            total = stat.first, totalDibaca = stat.second, isLoading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DaftarUiState())

    fun onQueryChange(teks: String) { query.value = teks }
    fun onFilterChange(f: StatusFilter) { filter.value = f }
    fun resetPencarian() { query.value = ""; filter.value = StatusFilter.SEMUA }

    // Simpan preferensi mode ringkas ke DataStore
    fun onModeRingkasChange(aktif: Boolean) {
        viewModelScope.launch { settings.setModeRingkas(aktif) }
    }

    // Toggle status baca buku dari daftar
    fun onToggleStatus(buku: Buku) {
        viewModelScope.launch { repo.setStatus(buku.id, !buku.sudahDibaca) }
    }

    // Hapus buku + kirim event untuk Snackbar Urungkan
    fun onHapus(buku: Buku) {
        viewModelScope.launch {
            terakhirDihapus = buku
            repo.hapus(buku)
            _events.send(DaftarEvent.BukuDihapus(buku.judul))
        }
    }

    // Insert ulang buku yang dihapus (Urungkan hapus)
    fun urungkanHapus() {
        val buku = terakhirDihapus ?: return
        viewModelScope.launch {
            repo.tambah(buku)   // id lama dipertahankan karena autoGenerate hanya berlaku jika id=0
            terakhirDihapus = null
        }
    }
}
