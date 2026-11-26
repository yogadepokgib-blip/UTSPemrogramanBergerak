package com.example.lemaribukudigital.ui.detail

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lemaribukudigital.ui.AppViewModelProvider
import com.example.lemaribukudigital.ui.components.KategoriPill
import com.example.lemaribukudigital.ui.components.ReadToggle
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailBukuScreen(
    pesanMasuk: Flow<String>,
    onPesanSelesai: () -> Unit,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onDihapus: () -> Unit,
    vm: DetailBukuViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val buku = state.buku
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        pesanMasuk.collect { pesan -> snackbar.showSnackbar(pesan); onPesanSelesai() }
    }
    // BackHandler: saat sedang menulis rangkuman, tombol Back membatalkan mode tulis
    BackHandler(enabled = state.sedangMenulisRangkuman) { vm.batalTulis() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail buku") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    if (buku != null) {
                        IconButton(onClick = { onEdit(buku.id) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Ubah buku")
                        }
                        IconButton(onClick = { vm.tampilDialogHapus(true) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus buku")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (buku == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                if (state.isLoading) CircularProgressIndicator() else Text("Buku tidak ditemukan")
            }
            return@Scaffold
        }

        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ===== Kartu identitas buku (judul, penulis, kategori) =====
            Card(
                Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        buku.judul, style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (buku.penulis.isNotBlank()) {
                        Text(
                            "oleh ${buku.penulis}", style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    KategoriPill(buku.kategori)
                }
            }

            // ===== Kartu status baca (ketuk untuk toggle) =====
            Card(
                onClick = vm::toggleStatus,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    ReadToggle(checked = buku.sudahDibaca, onToggle = vm::toggleStatus)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        // Crossfade: teks status berganti dengan animasi fade
                        Crossfade(buku.sudahDibaca, label = "statusTeks") { sudah ->
                            Text(
                                if (sudah) "Sudah dibaca" else "Belum dibaca",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text(
                            "Ketuk untuk mengubah status",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ===== Kartu rangkuman =====
            Card(
                Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Rangkuman", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                        if (!state.sedangMenulisRangkuman) {
                            TextButton(onClick = vm::mulaiTulisRangkuman) {
                                Text(if (buku.rangkuman.isBlank()) "Tulis" else "Ubah")
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    // AnimatedContent: transisi antara mode baca ↔ mode tulis
                    AnimatedContent(targetState = state.sedangMenulisRangkuman, label = "modeRangkuman") { menulis ->
                        if (menulis) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = state.draftRangkuman,
                                    onValueChange = vm::ubahDraft,
                                    modifier = Modifier.fillMaxWidth(),
                                    minLines = 5,
                                    placeholder = { Text("Tulis ringkasan isi buku dengan kata-kata Anda sendiri…") }
                                )
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    TextButton(onClick = vm::batalTulis) { Text("Batal") }
                                    Spacer(Modifier.width(8.dp))
                                    Button(onClick = vm::simpanRangkuman) { Text("Simpan") }
                                }
                            }
                        } else {
                            if (buku.rangkuman.isBlank()) {
                                Text(
                                    "Belum ada rangkuman. Ketuk \"Tulis\" untuk mencatat isi buku ini.",
                                    style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Text(buku.rangkuman, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }
        }
    }

    // ===== Dialog konfirmasi hapus =====
    if (state.tampilDialogHapus && buku != null) {
        AlertDialog(
            onDismissRequest = { vm.tampilDialogHapus(false) },
            title = { Text("Hapus buku?") },
            text = { Text("\"${buku.judul}\" akan dihapus permanen dari lemari Anda.") },
            confirmButton = {
                TextButton(onClick = { vm.tampilDialogHapus(false); vm.hapus(onDihapus) }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { vm.tampilDialogHapus(false) }) { Text("Batal") } }
        )
    }
}
