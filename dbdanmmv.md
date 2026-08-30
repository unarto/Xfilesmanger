# Rencana Implementasi Migrasi Penyimpanan (DataStore ke Room DB & MMKV)

Dokumen ini berisi rencana implementasi untuk mengganti `DataStore` dengan kombinasi **Room Database** dan **MMKV**, sesuai dengan karakteristik dan kebutuhan data yang disimpan.

## 1. Analisis Kebutuhan Penyimpanan

Saat ini, `SettingsRepo.kt` menyimpan preferensi aplikasi (boolean, string) serta data *state session* yang berukuran cukup besar (history direktori navigasi dan render snapshot `XEntry`). Menyimpan snapshot besar sebagai JSON Array di dalam `DataStore` (Preferences) kurang optimal karena pembacaan dan penulisannya memuat seluruh file berulang kali.

**Solusi:**
- **MMKV**: Digunakan untuk operasi I/O yang sangat cepat, cocok untuk tipe data primitif dan key-value preferensi pengguna.
- **Room Database**: Digunakan untuk mengelola list data terstruktur yang berpotensi membesar, sehingga dapat di-query, di-insert, dan di-delete secara spesifik (relasional).

## 2. Pembagian Alokasi Data

### A. MMKV (Preferensi Pengguna & Metadata Sederhana)
Semua state sederhana (boolean, string, dan primitives) akan dipindah ke MMKV:
- `show_hidden` (Boolean)
- `sort_by` (String)
- `sort_descending` (Boolean)
- `dirs_first` (Boolean)
- `collapse_sibling_folders` (Boolean)
- `theme_mode` (String)
- `dynamic_color` (Boolean)
- `text_wrap` (Boolean)
- `root_enabled` (Boolean)
- `root_read_only` (Boolean)
- `privileged_transport` (String)
- `saf_volume_trees` (Disimpan dalam bentuk plain JSON String karena ukurannya kecil)
- State Posisional Session:
  - `session_active_pane` (Int)
  - `session_expanded_0`, `session_expanded_1` (Set<String>)
  - `session_focused_0`, `session_focused_1` (String)
  - `session_initial_index_0`, `session_initial_index_1` (Int - Dipisahkan dari render snapshot)

### B. Room Database (Data Terstruktur & List)
Array kompleks yang sebelumnya di-encode menjadi JSON string akan dialihkan ke Room:

1. **Tabel `FavoriteEntity`**
   - Menggantikan `keyFavorites`.
   - Kolom: `id` (PK), `isDir`, `displayOrder` (untuk mempertahankan urutan manual pengguna).

2. **Tabel `SessionDirectoryEntity`**
   - Menggantikan `decodeSessionDirectories` / `encodeSessionDirectories`.
   - Kolom: `paneId` (PK part 1), `id` (PK part 2), `name`, `isDir`, `kind`, `localPath`, `displayOrder`.

3. **Tabel `SessionRenderNodeEntity`**
   - Menggantikan JSON array besar dari `SessionRenderSnapshot`.
   - Menyimpan seluruh parameter properti dari model `XEntry` yang ada pada snapshot, beserta state rendering.
   - Kolom: `paneId`, `entryId` (sebagai PK composite), `name`, `isDir`, `size`, `mtime`, `mime`, `hidden`, `canRead`, `canWrite`, `kind`, `childCountHint`, `badge`, `localPath`, `progress`, `pinned`, `key`, `depth`, `expanded`, `guides` (String), `isLastChild`, `displayOrder`.

## 3. Langkah-Langkah Implementasi

**Fase 1: Konfigurasi Dependensi**
1. Tambahkan dependensi `com.tencent:mmkv`.
2. Tambahkan dependensi Room (`room-runtime`, `room-ktx`, `room-compiler`) dengan konfig KSP pada `app/build.gradle.kts`.
3. Hapus dependensi `androidx.datastore:datastore-preferences`.

**Fase 2: Persiapan Infrastruktur Penyimpanan**
1. Inisialisasi `MMKV.initialize(this)` pada class `XFilesApp.kt` di `onCreate()`.
2. Buat struktur Room DB:
   - Definisikan ketiga Entity (Favorite, SessionDirectory, SessionRenderNode).
   - Buat `SettingsDao` dengan operasi CRUD (Insert, Query, Delete per `paneId`).
   - Buat file AppDatabase (misal: `AppDatabase.kt`).

**Fase 3: Refactoring `SettingsRepo.kt`**
1. Ubah konstruksi `SettingsRepo` agar menggunakan `MMKV` instance dan `SettingsDao`.
2. Hapus seluruh logic manual JSON Encoding & Decoding untuk *session*.
3. **Write Path:** Modifikasi fungsi penyimpanan (misal `setFavorites`, `saveSession`) untuk menulis primitives via `mmkv.encode()` dan menulis list/koleksi via fungsi *suspend* di `SettingsDao`.
4. **Read Path:** Modifikasi Flow dan fungsi load:
   - Karena MMKV sinkron, gunakan `MutableStateFlow` murni untuk menjaga reaktivitas data ke UI. (DILARANG KERAS menggunakan `SharedPreferences` atau melakukan binding MMKV ke SharedPreferences).
   - Modifikasi `loadSession()` agar mengambil data state session (active pane, tab id) dari MMKV dan *query* Room secara sekuensial untuk `SessionDirectory` dan `SessionRenderNode`.

**Fase 4: Pembersihan & Validasi**
1. Pastikan komentar wajib `[Jalur Class/Modul]` dan `[Penjelasan]` disisipkan pada setiap perubahan.
2. Compile project, jalankan pengecekan error & lint, lalu rekam hasilnya di `PROGRESS.md`.
3. Laporkan kembali kepada user setelah seluruh proses implementasi selesai untuk validasi build.
