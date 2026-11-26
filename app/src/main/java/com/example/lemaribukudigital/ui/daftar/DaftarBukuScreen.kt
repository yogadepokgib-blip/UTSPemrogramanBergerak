package com.example.lemaribukudigital.ui.daftar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lemaribukudigital.data.local.Buku
import com.example.lemaribukudigital.ui.AppViewModelProvider
import com.example.lemaribukudigital.ui.components.BukuCard
import com.example.lemaribukudigital.ui.components.EmptyState
import com.example.lemaribukudigital.ui.components.ProgressHeader
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaftarBukuScreen(
    pesanMasuk: Flow<String>,
    onPesanSelesai: () -> Unit,
    onTambah: () -> Unit,
    onBukaDetail: (Long) -> Unit,
    vm: DaftarBukuViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val fokus = LocalFocusManager.current
    var tampilPengaturan by rememberSaveable { mutableStateOf(false) }
    // FAB melebar hanya saat item pertama daftar terlihat
    val fabMelebar by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }

    // Terima pesan dari layar lain (tambah/ubah) lewat SavedStateHandle
    LaunchedEffect(Unit) {
        pesanMasuk.collect { pesan ->
            snackbar.showSnackbar(pesan)
            onPesanSelesai()
        }
    }
    // Tangkap event hapus → tampilkan Snackbar dengan aksi "Urungkan"
    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is DaftarEvent.BukuDihapus -> {
                    val hasil = snackbar.showSnackbar(
                        message = "\"${event.judul}\" dihapus",
                        actionLabel = "Urungkan",
                        duration = SnackbarDuration.Short
                    )
                    if (hasil == SnackbarResult.ActionPerformed) vm.urungkanHapus()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lemari Buku", style = MaterialTheme.typography.headlineSmall) },
                actions = {
                    // Tombol buka BottomSheet pengaturan
                    IconButton(onClick = { tampilPengaturan = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Pengaturan")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            // FAB Extended: mengecil jadi ikon saat daftar di-scroll ke bawah
            ExtendedFloatingActionButton(
                onClick = onTambah,
                expanded = fabMelebar,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Tambah buku") },
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(Modifier.padding(padding)) {

            // ===== Kolom pencarian (judul / penulis / kategori) =====
            OutlinedTextField(
                value = state.query,
                onValueChange = vm::onQueryChange,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text("Cari judul, penulis, atau kategori") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    // Tombol ✕ muncul/hilang dengan AnimatedVisibility
                    AnimatedVisibility(visible = state.query.isNotEmpty()) {
                        IconButton(onClick = { vm.onQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { fokus.clearFocus() })
            )

            // ===== Filter chip: Semua / Belum dibaca / Sudah dibaca =====
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusFilter.entries.forEach { f ->
                    FilterChip(
                        selected = state.filter == f,
                        onClick = { vm.onFilterChange(f) },
                        label = { Text(f.label) },
                        // Centang muncul di chip yang terpilih
                        leadingIcon = if (state.filter == f) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                        } else null
                    )
                }
            }

            // ===== Daftar buku =====
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header progress hanya tampil jika ada buku
                if (state.total > 0) {
                    item(key = "header") { ProgressHeader(state.total, state.totalDibaca) }
                }
                when {
                    state.isLoading -> item(key = "loading") {
                        Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    // Lemari benar-benar kosong (belum ada buku)
                    state.total == 0 -> item(key = "kosong") {
                        EmptyState(
                            judul = "Lemari masih kosong",
                            pesan = "Belum ada buku tersimpan. Tambahkan buku pertama Anda untuk mulai mencatat bacaan.",
                            labelAksi = "Tambah buku",
                            onAksi = onTambah
                        )
                    }
                    // Ada buku tapi tidak ada yang cocok pencarian/filter
                    state.buku.isEmpty() -> item(key = "tidakAda") {
                        EmptyState(
                            judul = "Buku tidak ditemukan",
                            pesan = "Tidak ada buku yang cocok dengan pencarian atau filter Anda.",
                            labelAksi = "Reset pencarian",
                            onAksi = vm::resetPencarian
                        )
                    }
                    else -> items(state.buku, key = { it.id }) { buku ->
                        SwipeBukuItem(
                            buku = buku,
                            ringkas = state.modeRingkas,
                            onClick = { onBukaDetail(buku.id) },
                            onToggle = { vm.onToggleStatus(buku) },
                            onHapus = { vm.onHapus(buku) },
                            // animateItem: animasi masuk/keluar saat item ditambah/dihapus/difilter
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }

    // ===== Bottom Sheet Pengaturan: Mode tampilan ringkas (DataStore) =====
    if (tampilPengaturan) {
        ModalBottomSheet(onDismissRequest = { tampilPengaturan = false }) {
            Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 32.dp)) {
                Text("Pengaturan", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Mode tampilan ringkas", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Daftar buku lebih padat, tanpa pratinjau rangkuman.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // Switch ini terhubung ke DataStore lewat ViewModel
                    Switch(checked = state.modeRingkas, onCheckedChange = vm::onModeRingkasChange)
                }
            }
        }
    }
}

/** Item dengan fitur swipe-to-delete ke kiri → latar merah + ikon hapus. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeBukuItem(
    buku: Buku,
    ringkas: Boolean,
    onClick: () -> Unit,
    onToggle: () -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { nilai ->
            // Konfirmasi hapus hanya untuk geser dari kanan ke kiri
            if (nilai == SwipeToDismissBoxValue.EndToStart) { onHapus(); true } else false
        }
    )
    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            // Latar merah muncul saat di-swipe, animasi warna
            val warna by animateColorAsState(
                if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart)
                    MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.errorContainer,
                label = "warnaHapus"
            )
            Box(
                Modifier.fillMaxSize().clip(MaterialTheme.shapes.medium).background(warna).padding(end = 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.onError)
            }
        }
    ) {
        BukuCard(buku = buku, ringkas = ringkas, onClick = onClick, onToggle = onToggle)
    }
}
