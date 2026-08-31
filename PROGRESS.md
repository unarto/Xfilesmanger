# Progress Laporan Migrasi Penyimpanan

1. **Implementasi MMKV untuk Preferensi dan Sesi (SELESAI)**
   - [x] Tambahkan dependensi `com.tencent.mmkv:mmkv`
   - [x] Hapus dependensi `androidx.datastore:datastore-preferences`
   - [x] Inisialisasi `MMKV.initialize` di `XFilesApp.kt`
   - [x] Refactor `SettingsRepo.kt` sepenuhnya ke MMKV.
   - [x] Ubah Flow map `DataStore` menjadi `MutableStateFlow` yang terhubung dengan `MMKV`.

2. **Implementasi Room Database untuk Struktur Data Kompleks (SELESAI)**
   - [x] Tambahkan dependensi `room-runtime`, `room-ktx`, `room-compiler` dan plugin `ksp`.
   - [x] Buat tabel `FavoriteEntity`, `SessionDirectoryEntity`, `SessionRenderNodeEntity`.
   - [x] Buat `SettingsDao` dan `AppDatabase`.
   - [x] Refactor `SettingsRepo` untuk menggunakan `SettingsDao` alih-alih *encode/decode* JSON.
   - [x] Hapus fungsi *encoding/decoding* JSON lama.

3. **Tahap 1: Eliminasi Hardcoded & Manajemen Konstanta Terpusat (SELESAI)**
   - [x] Buat `StorageKeys.kt` untuk menyimpan semua konstanta MMKV Key dan Nama Tabel Database.
   - [x] Refactor `SettingsRepo.kt` dan `db.kt` agar menggunakan `StorageKeys`.
   - [x] Perbaikan Bug KSP `unexpected jvm signature V` dan Name Clash pada DAO (berhasil diatasi dengan `@JvmSuppressWildcards` dan `LongArray/Int`).
   - [x] Build Passed.

4. **Tahap 2: Modularisasi Struktur Database & Pemisahan Entitas (SELESAI)**
   - [x] Pecah `db.kt` menjadi file terpisah untuk memenuhi Single Responsibility Principle.
   - [x] `Entities.kt`: Berisi tabel Room `FavoriteEntity`, `SessionDirectoryEntity`, `SessionRenderNodeEntity`.
   - [x] `Converters.kt`: Berisi kelas `Converters` untuk TypeConverters Room.
   - [x] `SettingsDao.kt`: Berisi DAO `SettingsDao` dengan query terpisah.
   - [x] `AppDatabase.kt`: Berisi konfigurasi utama Room database `AppDatabase`.
   - [x] Hapus file monolith `db.kt`.
   - [x] Validasi Build sukses, tidak ada ketergantungan (dependencies) yang putus.
5. **Tahap 3: Reaktivitas Otomatis via Room Flow (SELESAI)**
   - [x] Refactor `SettingsDao.kt` untuk mengembalikan `Flow<List<FavoriteEntity>>` untuk data favorit.
   - [x] Refactor `SettingsRepo.kt` untuk menggunakan stream Flow langsung dari database untuk status sinkronisasi UI.
   - [x] Hapus `MutableStateFlow` manual dan inisiasi `CoroutineScope` di blok `init` yang menyebabkan sinkronisasi ganda.
   - [x] Update logika penulisan `setFavorites` untuk membersihkan (clear) dan memasukkan (insert) data secara atomik yang akan otomatis merefleksikan perubahan ke stream Flow.
   - [x] Validasi struktur clean architecture, tidak ada duplikat logika sinkronisasi.
   - [x] Validasi Build sukses dan siap diimplementasikan lebih jauh ke modul Presentation.
6. **Tahap 4: Finalisasi Pembersihan Hardcoded (SELESAI)**
   - [x] Pindahkan seluruh *string literal* (misalnya `""`, `"auto"`, `"{}"`) yang digunakan sebagai *fallback/default value* dalam dekode MMKV ke dalam konstan global terpusat di `StorageKeys.kt` atau gunakan enumerasi default (`.name`, `.storedValue`).
   - [x] Perbaikan pemanggilan `MMKV.defaultMMKV()!!` yang redundan karena sudah dijamin *non-null* pada dependensi MMKV terbaru.
   - [x] Pastikan konsistensi *key-value* dan pencegahan kesalahan pengetikan (*typo*).
   - [x] Validasi Build `assembleDebug` sukses.

7. **Konfigurasi CI/CD Alur Kerja GitHub Actions (SELESAI)**
   - [x] Konfigurasi runner `ubuntu-latest` dan `actions/setup-java@v4` (JDK 17).
   - [x] Penambahan langkah pemberian izin eksekusi (`chmod +x gradlew`).
   - [x] Penambahan langkah upload artifact APK (`Upload APK as build artifact`) ke GitHub Actions runs.
   - [x] Penambahan upload file APK ke GitHub Releases otomatis.
   - [x] Validasi alur kerja dan build `compile_applet` PASS.

8. **Perbaikan Crash NoSuchMethodException Room & ProGuard R8 Optimization (SELESAI)**
   - [x] Menambahkan keep rules di `app/proguard-rules.pro` untuk kelas dan konstruktor implementasi `RoomDatabase` (`AppDatabase_Impl.<init>()`).
   - [x] Menambahkan `.fallbackToDestructiveMigration()` pada `Room.databaseBuilder` di `SettingsRepo.kt` untuk mencegah `IllegalStateException` saat terjadi perubahan skema entitas.
   - [x] Menambahkan `try-catch` dan degradasi aman pada `restoreSession()` di `MainViewModel.kt` untuk menangani potensi runtime error I/O storage / database saat cold start.
