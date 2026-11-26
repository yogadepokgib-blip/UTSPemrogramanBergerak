package com.example.lemaribukudigital.ui.form

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lemaribukudigital.ui.AppViewModelProvider

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FormBukuScreen(
    onBack: () -> Unit,
    onSelesai: (String) -> Unit,
    vm: FormBukuViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val fokusJudul = remember { FocusRequester() }

    // Fokus otomatis ke field Judul saat buka layar tambah
    LaunchedEffect(Unit) {
        if (!state.isEdit) runCatching { fokusJudul.requestFocus() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEdit) "Ubah buku" else "Tambah buku") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ===== Field Judul (wajib, max 100 karakter) =====
            OutlinedTextField(
                value = state.judul,
                onValueChange = vm::onJudulChange,
                modifier = Modifier.fillMaxWidth().focusRequester(fokusJudul),
                label = { Text("Judul *") },
                isError = state.judulError != null,
                // Tampilkan pesan error ATAU penghitung karakter
                supportingText = { Text(state.judulError ?: "${state.judul.length}/100") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next)
            )

            // ===== Field Penulis =====
            OutlinedTextField(
                value = state.penulis,
                onValueChange = vm::onPenulisChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Penulis") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next)
            )

            // ===== Field Kategori + chip saran =====
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.kategori,
                    onValueChange = vm::onKategoriChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Kategori") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                    // Tekan Done = langsung simpan
                    keyboardActions = KeyboardActions(onDone = { vm.simpan(onSelesai) })
                )
                Text("Saran kategori", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                // Chip saran: ketuk sekali untuk mengisi field kategori
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.kategoriSaran.forEach { saran ->
                        val terpilih = state.kategori.trim().equals(saran, ignoreCase = true)
                        FilterChip(
                            selected = terpilih,
                            onClick = { vm.onKategoriChange(saran) },
                            label = { Text(saran) },
                            leadingIcon = if (terpilih) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                            } else null
                        )
                    }
                }
            }

            // ===== Switch Sudah Dibaca =====
            Card(
                Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Sudah dibaca", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (state.sudahDibaca) "Buku ini sudah selesai dibaca" else "Buku ini belum dibaca",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = state.sudahDibaca, onCheckedChange = vm::onStatusChange)
                }
            }

            // ===== Tombol Simpan =====
            Button(
                onClick = { vm.simpan(onSelesai) },
                enabled = !state.sedangMenyimpan,
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                Text(if (state.isEdit) "Simpan perubahan" else "Simpan buku")
            }
        }
    }
}
