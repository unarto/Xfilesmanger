# Laporan Audit Penyimpanan & Analisis Force Close (Verified)

Berdasarkan hasil penelusuran *source code* secara *evidence-based*, berikut adalah koreksi dan hasil verifikasi dari laporan sebelumnya. Setiap temuan diklasifikasikan berdasarkan bukti langsung pada *call chain* dan *runtime*.

## 1. Alur Kerja GitHub Actions (`release.yml`) & Keystore
*   **Status: BUKAN PENYEBAB FORCE CLOSE**
*   **Bukti Code**: Masalah hilangnya `debug.keystore` hanya memengaruhi proses kompilasi (*build-time*) pada mesin lokal atau CI/CD (GitHub Actions). Hal ini tidak dapat menyebabkan *force close* (crash runtime) pada aplikasi yang sudah berjalan di perangkat pengguna.

## 2. Room Database Skema & Migrasi (`AppDatabase.kt`, `SettingsRepo.kt`)
*   **Status: POTENSI BUG (Crash di Masa Depan)**
*   **Bukti Code**: `Room.databaseBuilder` di baris 97 `SettingsRepo.kt` tidak mencantumkan `.fallbackToDestructiveMigration()`. Karena aplikasi masih pada `version = 1`, crash *belum terjadi saat ini*. Namun, setiap penambahan kolom baru di masa mendatang tanpa *Migration Class* akan langsung memicu `IllegalStateException` dan menyebabkan *Force Close*.

## 3. Urutan Inisialisasi MMKV (`XFilesApp.kt`, `SettingsRepo.kt`)
*   **Status: ASUMSI / TIDAK TERBUKTI**
*   **Bukti Code**: Asumsi bahwa `MMKV.defaultMMKV()` dipanggil secara prematur oleh *ContentProvider* tidak terbukti. Pengecekan pada `AndroidManifest.xml` menunjukkan hanya ada `ShizukuProvider` dan `FileProvider`. Keduanya tidak memiliki instruksi *static initialization* yang memanggil `Graph` atau `SettingsRepo`. Dalam alur normal, `MMKV.initialize(this)` di `XFilesApp.onCreate()` selalu sukses dieksekusi sebelum `GraphInit.init()` (yang pada akhirnya memanggil `MMKV.defaultMMKV()`). Tidak ada bukti *crash* pada inisialisasi ini.

## 4. Shizuku / Su IPC (*Inter-Process Communication*)
*   **Status: BUKAN PENYEBAB FORCE CLOSE (Telah Ter-Handle)**
*   **Bukti Code**: Pemeriksaan pada `ShizukuTransport.kt` (baris 330, 343) dan `SuTransport.kt` (baris 103, 121, 147) membuktikan bahwa setiap `RemoteException` atau *broken pipe* (kematian proses root/Shizuku) ditangkap secara eksplisit menggunakan `catch` atau `runCatching`, lalu dengan aman diterjemahkan menjadi `IOException` yang dapat ditangani oleh `OperationEngine` dan UI.

## 5. Duplicate EntryId pada `SessionRenderNodeEntity`
*   **Status: BUKAN PENYEBAB FORCE CLOSE**
*   **Bukti Code**: Kunci primer komposit pada `SessionRenderNodeEntity` menggunakan `@Insert(onConflict = OnConflictStrategy.REPLACE)`. Jika terdapat entri dengan ID duplikat, satu data akan menimpa data yang lain. Ini hanya berpotensi menyebabkan ketidaksempurnaan rendering (*UI glitch* ringan), bukan *crash* / *force close*.

## 6. Coroutine Exception Propagation di `MainViewModel.kt`
*   **Status: POTENSI BUG & TELAH DIPERBAIKI**
*   **Bukti Code & Perbaikan**: Menambahkan `try-catch` di dalam `restoreSession()` di `MainViewModel.kt` agar I/O error atau SQLite error tidak menjadi unhandled exception yang mematikan proses utama.

## 7. Akar Crash Release (Logcat: NoSuchMethodException AppDatabase_Impl)
*   **Status: BUG TERBUKTI (Akar Penyebab Utama Force Close pada Release Build)**
*   **Bukti Logcat**: 
    ```text
    FATAL EXCEPTION: DefaultDispatcher-worker-X
    Process: app.local1st.lrtuby, PID: 27461
    java.lang.NoSuchMethodException: app.local1st.files.core.prefs.AppDatabase_Impl.<init> []
        at java.lang.Class.getConstructor0(Class.java:2332)
        at java.lang.Class.getDeclaredConstructor(Class.java:2170)
    ```
*   **Akar Masalah**: R8/ProGuard pada build release menghapus (*strip*) konstruktor tanpa argumen `<init>()` milik kelas `AppDatabase_Impl` yang diinstansiasi oleh Room secara reflektif.
*   **Perbaikan (SELESAI)**:
    1. Menambahkan aturan keep pada `app/proguard-rules.pro` untuk mempertahankan konstruktor `RoomDatabase` dan `AppDatabase_Impl`.
    2. Menambahkan `.fallbackToDestructiveMigration()` pada `SettingsRepo.kt`.

