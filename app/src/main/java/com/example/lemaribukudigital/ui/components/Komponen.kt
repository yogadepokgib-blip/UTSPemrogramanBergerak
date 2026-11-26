package com.example.lemaribukudigital.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.lemaribukudigital.data.local.Buku

// Palet warna punggung buku per kategori
private val PaletKategori = listOf(
    Color(0xFF2F5D62), Color(0xFFB9722B), Color(0xFF6B4E8C),
    Color(0xFFA23E48), Color(0xFF3C7A4D), Color(0xFF3B6EA5)
)

/** Warna "punggung buku" konsisten untuk setiap kategori (hash index). */
fun warnaKategori(kategori: String): Color {
    if (kategori.isBlank()) return Color(0xFF8D8A80)
    val idx = (kategori.trim().lowercase().hashCode() and Int.MAX_VALUE) % PaletKategori.size
    return PaletKategori[idx]
}

/** Lingkaran centang beranimasi (spring bounce) untuk menandai sudah/belum dibaca. */
@Composable
fun ReadToggle(checked: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    // Warna berubah halus antara primary (sudah) dan surfaceVariant (belum)
    val warna by animateColorAsState(
        if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        label = "warnaToggle"
    )
    // Skala "pop" saat dicentang
    val skala by animateFloatAsState(
        if (checked) 1f else 0.92f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "skalaToggle"
    )
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(
                onClickLabel = if (checked) "Tandai belum dibaca" else "Tandai sudah dibaca",
                role = Role.Checkbox,
                onClick = onToggle
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.size(30.dp).scale(skala).clip(CircleShape).background(warna),
            contentAlignment = Alignment.Center
        ) {
            // Ikon centang muncul dengan animasi scale + fade
            AnimatedVisibility(
                visible = checked,
                enter = scaleIn(spring(Spring.DampingRatioMediumBouncy)) + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                Icon(
                    Icons.Default.Check, contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/** Chip kecil bergaya "pill" untuk menampilkan kategori buku. */
@Composable
fun KategoriPill(kategori: String, modifier: Modifier = Modifier) {
    if (kategori.isBlank()) return
    val warna = warnaKategori(kategori)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = warna.copy(alpha = 0.14f)
    ) {
        Text(
            kategori,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelMedium,
            color = warna
        )
    }
}

/**
 * BukuCard: kartu buku dengan punggung berwarna per kategori.
 * Mode ringkas = 1 baris padat; mode normal = info lengkap + pratinjau rangkuman.
 * animateContentSize: transisi halus saat mode berubah.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BukuCard(
    buku: Buku,
    ringkas: Boolean,
    onClick: () -> Unit,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().animateContentSize(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            // Garis "punggung buku" di sisi kiri kartu
            Box(Modifier.width(8.dp).fillMaxHeight().background(warnaKategori(buku.kategori)))
            Row(
                Modifier
                    .weight(1f)
                    .padding(
                        start = 14.dp, end = 4.dp,
                        top = if (ringkas) 6.dp else 14.dp,
                        bottom = if (ringkas) 6.dp else 14.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        buku.judul,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = if (ringkas) 1 else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (ringkas) {
                        // Mode ringkas: penulis • kategori dalam satu baris
                        val info = listOf(buku.penulis, buku.kategori).filter { it.isNotBlank() }.joinToString(" • ")
                        if (info.isNotEmpty()) {
                            Text(
                                info, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        // Mode normal: detail lengkap + pratinjau rangkuman
                        if (buku.penulis.isNotBlank()) {
                            Text(
                                "oleh ${buku.penulis}", style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KategoriPill(buku.kategori)
                            Text(
                                if (buku.sudahDibaca) "Sudah dibaca" else "Belum dibaca",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (buku.sudahDibaca) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (buku.rangkuman.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                buku.rangkuman, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                // Toggle status baca di sisi kanan kartu
                ReadToggle(checked = buku.sudahDibaca, onToggle = onToggle)
            }
        }
    }
}

/** ProgressHeader: kartu kemajuan membaca dengan LinearProgressIndicator beranimasi. */
@Composable
fun ProgressHeader(total: Int, dibaca: Int, modifier: Modifier = Modifier) {
    val target = if (total == 0) 0f else dibaca.toFloat() / total
    // animateFloatAsState: progress bar beranimasi halus saat status berubah
    val progress by animateFloatAsState(target, tween(600), label = "progressBaca")
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Kemajuan membaca", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Spacer(Modifier.height(4.dp))
            Text(
                "$dibaca dari $total buku selesai dibaca",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
            )
        }
    }
}

/** Ilustrasi rak buku digambar dengan Canvas. Buku terakhir bergoyang infinite. */
@Composable
fun RakBukuIlustrasi(modifier: Modifier = Modifier.size(180.dp, 130.dp)) {
    val c1 = MaterialTheme.colorScheme.primary
    val c2 = MaterialTheme.colorScheme.secondary
    val c3 = MaterialTheme.colorScheme.tertiary
    val rak = MaterialTheme.colorScheme.outline
    // Infinite transition: buku terakhir bergoyang halus (miring bolak-balik)
    val transisi = rememberInfiniteTransition(label = "goyang")
    val miring by transisi.animateFloat(
        initialValue = -14f, targetValue = -4f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse), label = "miring"
    )
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val bw = w * 0.17f
        val dasar = h * 0.86f
        fun buku(x: Float, tinggi: Float, warna: Color, sudut: Float = 0f) {
            rotate(sudut, pivot = Offset(x + bw / 2, dasar)) {
                drawRoundRect(warna, Offset(x, dasar - tinggi), Size(bw, tinggi), CornerRadius(8f, 8f))
            }
        }
        buku(w * 0.14f, h * 0.62f, c1)
        buku(w * 0.34f, h * 0.78f, c2)
        buku(w * 0.54f, h * 0.55f, c3)
        // Buku terakhir diputar dengan sudut animasi (bergoyang)
        buku(w * 0.74f, h * 0.70f, c1.copy(alpha = 0.7f), miring)
        drawRoundRect(rak, Offset(0f, dasar), Size(w, h * 0.06f), CornerRadius(6f, 6f))
    }
}

/** EmptyState: ditampilkan saat daftar kosong atau hasil pencarian nihil. */
@Composable
fun EmptyState(
    judul: String,
    pesan: String,
    labelAksi: String? = null,
    onAksi: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RakBukuIlustrasi()
        Spacer(Modifier.height(20.dp))
        Text(judul, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            pesan, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (labelAksi != null && onAksi != null) {
            Spacer(Modifier.height(20.dp))
            FilledTonalButton(onClick = onAksi) { Text(labelAksi) }
        }
    }
}
