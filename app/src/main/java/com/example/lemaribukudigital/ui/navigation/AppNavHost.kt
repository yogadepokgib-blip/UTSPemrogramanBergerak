package com.example.lemaribukudigital.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lemaribukudigital.ui.daftar.DaftarBukuScreen
import com.example.lemaribukudigital.ui.detail.DetailBukuScreen
import com.example.lemaribukudigital.ui.form.FormBukuScreen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull

// Definisi route navigasi (3 layar sesuai spesifikasi)
object Routes {
    const val DAFTAR = "daftar"
    const val DETAIL = "detail/{bukuId}"
    const val FORM = "form?bukuId={bukuId}"

    fun detail(id: Long) = "detail/$id"
    fun form(id: Long? = null) = if (id == null) "form" else "form?bukuId=$id"
}

private const val KUNCI_PESAN = "pesan"
private const val DURASI = 320

/**
 * Alirkan pesan sekali-tampil dari layar lain lewat SavedStateHandle.
 * filterNotNull: hanya emit nilai yang bukan null (pesan baru)
 */
@Composable
private fun rememberPesanMasuk(entry: NavBackStackEntry): Flow<String> =
    remember(entry) { entry.savedStateHandle.getStateFlow<String?>(KUNCI_PESAN, null).filterNotNull() }

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(
        navController = navController,
        startDestination = Routes.DAFTAR,
        // Transisi layar: slide + fade (maju)
        enterTransition = { slideInHorizontally(tween(DURASI)) { it / 4 } + fadeIn(tween(DURASI)) },
        exitTransition = { slideOutHorizontally(tween(DURASI)) { -it / 6 } + fadeOut(tween(DURASI)) },
        // Transisi layar: slide + fade (mundur/pop)
        popEnterTransition = { slideInHorizontally(tween(DURASI)) { -it / 6 } + fadeIn(tween(DURASI)) },
        popExitTransition = { slideOutHorizontally(tween(DURASI)) { it / 4 } + fadeOut(tween(DURASI)) }
    ) {
        // ===== Layar Daftar Buku =====
        composable(Routes.DAFTAR) { entry ->
            DaftarBukuScreen(
                pesanMasuk = rememberPesanMasuk(entry),
                onPesanSelesai = { entry.savedStateHandle[KUNCI_PESAN] = null },
                onTambah = { navController.navigate(Routes.form()) },
                onBukaDetail = { id -> navController.navigate(Routes.detail(id)) }
            )
        }

        // ===== Layar Detail Buku =====
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("bukuId") { type = NavType.LongType })
        ) { entry ->
            DetailBukuScreen(
                pesanMasuk = rememberPesanMasuk(entry),
                onPesanSelesai = { entry.savedStateHandle[KUNCI_PESAN] = null },
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate(Routes.form(id)) },
                onDihapus = {
                    // Kirim pesan ke layar Daftar lewat SavedStateHandle
                    navController.previousBackStackEntry?.savedStateHandle?.set(KUNCI_PESAN, "Buku dihapus")
                    navController.popBackStack()
                }
            )
        }

        // ===== Layar Form Tambah/Ubah =====
        // bukuId default -1 = mode tambah; nilai lain = mode ubah
        composable(
            route = Routes.FORM,
            arguments = listOf(navArgument("bukuId") { type = NavType.LongType; defaultValue = -1L })
        ) {
            FormBukuScreen(
                onBack = { navController.popBackStack() },
                onSelesai = { pesan ->
                    // Kirim pesan ke layar sebelumnya (Daftar atau Detail)
                    navController.previousBackStackEntry?.savedStateHandle?.set(KUNCI_PESAN, pesan)
                    navController.popBackStack()
                }
            )
        }
    }
}
