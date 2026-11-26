
# Identitas

Nama: Yoga Putra Yudistira, 
NIM: 0112524039
Kelompok topik:  A — Buku Bacaan


# Lemari Buku Digital

Aplikasi Android untuk menyimpan daftar buku, menandai status baca, dan mencatat rangkuman.  
UTS Pemrograman Bergerak 

## Fitur

- 📚 CRUD buku (Tambah, Lihat, Ubah, Hapus)
- ✅ Status sudah/belum dibaca (toggle dari daftar maupun detail)
- 📝 Rangkuman buku (edit inline di layar detail)
- 🔍 Pencarian (judul, penulis, kategori) + filter status
- 🗜️ Mode tampilan ringkas (DataStore Preferences, persisten)
- 👈 Swipe hapus + Urungkan (Snackbar)
- 🌙 Mode gelap (mengikuti sistem)
- 📊 Header kemajuan membaca (progress bar beranimasi)

## Teknologi

| Teknologi | Peran |
|---|---|
| Kotlin | Bahasa pemrograman utama |
| Jetpack Compose (Material 3) | UI deklaratif |
| Navigation Compose | Navigasi antar layar |
| ViewModel + StateFlow | State management |
| Room | Database lokal (data buku) |
| Preferences DataStore | Preferensi ringan (mode ringkas) |

## Arsitektur

```
Compose UI → ViewModel (StateFlow) → Repository → Room / DataStore
```

DI manual lewat `AppContainer` (tanpa Hilt).

## Layar

1. **Daftar Buku** — daftar dengan pencarian, filter chip, progress header, FAB, swipe delete
2. **Detail Buku** — info lengkap, toggle status, edit rangkuman, hapus dengan konfirmasi
3. **Form Tambah/Ubah** — validasi judul, penghitung karakter, chip saran kategori

## Cara Menjalankan

1. Buka folder proyek di Android Studio
2. Klik **Sync Project with Gradle Files**
3. Pilih emulator atau perangkat fisik (minSdk 24)
4. Tekan **Run ▶**

## Struktur Proyek

```
app/src/main/java/com/example/lemaribukudigital/
├── LemariBukuApp.kt         ← Application + AppContainer (DI manual)
├── MainActivity.kt
├── data/
│   ├── local/
│   │   ├── Buku.kt          ← Entity Room
│   │   ├── BukuDao.kt       ← DAO (CRUD + query pencarian)
│   │   └── BukuDatabase.kt  ← Database singleton
│   ├── pref/
│   │   └── SettingsRepository.kt  ← DataStore (mode_ringkas)
│   └── repository/
│       └── BukuRepository.kt
├── ui/
│   ├── AppViewModelProvider.kt
│   ├── theme/ (Color.kt, Type.kt, Theme.kt)
│   ├── navigation/AppNavHost.kt
│   ├── components/Komponen.kt  ← BukuCard, ReadToggle, ProgressHeader, EmptyState
│   ├── daftar/ (DaftarBukuScreen.kt, DaftarBukuViewModel.kt)
│   ├── detail/ (DetailBukuScreen.kt, DetailBukuViewModel.kt)
│   └── form/   (FormBukuScreen.kt, FormBukuViewModel.kt)
```

## Screenshot
![layar1.jpg](images/layar1.jpg)
![layar2.jpg](images/layar2.jpg)
![layar3.jpg](images/layar3.jpg)