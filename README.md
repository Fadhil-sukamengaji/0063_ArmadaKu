# ArmadaKu — Aplikasi Manajemen Status dan Penugasan Armada Bus

Aplikasi mobile berbasis Android (Kotlin & Jetpack Compose) untuk mendigitalisasi pengelolaan data armada bus, penugasan pengemudi (`DRIVER`), pencatatan riwayat perawatan berkala, serta penyimpanan catatan operasional lokal (`.txt`).

- **Nama:** Fadhil Mudzaki Hartono Putra
- **NIM:** 20240140063
- **Program Studi:** Teknologi Informasi — Universitas Muhammadiyah Yogyakarta
- **Mata Kuliah:** Pengembangan Aplikasi Mobile
- **Repositori Backend API:** [`0063_API_ArmadaKu`](https://github.com/Fadhil-sukamengaji/0063_API_ArmadaKu)

## Akun Demo
| Peran | Email | Password |
| :--- | :--- | :--- |
| **ADMIN (Dispatcher)** | `admin@armadaku.id` | `Password123!` |
| **DRIVER (Pengemudi 1)** | `driver1@armadaku.id` | `Password123!` |
| **DRIVER (Pengemudi 2)** | `driver2@armadaku.id` | `Password123!` |

## Progress Mingguan (Weekly Progress)

### 📅 Minggu 1 (1 Desember 2026 – 7 Desember 2026)
- **Inisialisasi & Dokumentasi Proyek (`0063_ArmadaKu`)**: *Initial commit* struktur Android Studio, penyusunan dokumen SRS final (`docs/SRS_ArmadaKu_0063-v4.docx`), konfigurasi `.gitignore`, dan dokumentasi `README.md`.
- **Database MySQL & Backend REST API (`0063_API_ArmadaKu`)**: Pembuatan skema relasional 4 entitas (`schema.sql`, `seed.sql`), implementasi server Node.js/Express, autentikasi JWT + *refresh token*, middleware otorisasi peran (`ADMIN` & `DRIVER`), serta endpoint CRUDS (`/api/buses`, `/api/users`, `/api/assignments`, `/api/maintenances`).
- **Fondasi Android MVVM & Autentikasi UI (`0063_ArmadaKu`)**: Konfigurasi dependensi Retrofit, OkHttp JWT Interceptor + Authenticator, DataStore `TokenManager`, `ArmadaRepository`, `AuthViewModel`, komponen UI global Compose, serta layar `Login` dan `Register`.

### 📅 Minggu 2 (8 Desember 2026 – 14 Desember 2026)
- **Modul CRUDS Armada Bus (`BUS`)**: Implementasi `BusViewModel` dan `BusListScreen` dengan pencarian real-time, kartu status operasional (`Tersedia`, `Beroperasi`, `Servis`), serta form Tambah/Ubah/Hapus khusus peran `ADMIN`.
- **Modul CRUDS Penugasan Pengemudi (`ASG`)**: Implementasi `AssignmentViewModel` dan `AssignmentListScreen` dengan pemilihan armada & driver untuk `ADMIN`, serta tombol pembaruan status perjalanan (`Berjalan` & `Selesai`) untuk `DRIVER`.
- **Navigasi Dashboard & Otorisasi UI**: Integrasi `MainDashboardScreen` dengan `TopAppBar` informasi sesi pengguna dan `NavigationBar` dinamis berbasis peran.

### 📅 Minggu 3 (15 Desember 2026 – 21 Desember 2026)
- **Modul Riwayat Perawatan (`MNT`)**: Implementasi `MaintenanceViewModel` dan `MaintenanceListScreen` dengan pencarian *real-time*, pencatatan odometer, status servis (`Dijadwalkan`, `Proses`, `Selesai`), serta dialog Tambah/Ubah/Hapus untuk `ADMIN`.
- **Modul Manajemen Pengguna (`USR`)**: Implementasi `UserViewModel` dan `UserListScreen` khusus `ADMIN` untuk pengelolaan akun `ADMIN` dan `DRIVER`.
- **Penyimpanan Catatan Operasional Lokal (`.txt`)**: Implementasi `LocalNotesManager`, `NotesViewModel`, dan `NotesListScreen` berbasis *internal file storage* (`filesDir`) untuk `ADMIN` dan `DRIVER`, dilengkapi fitur ubah judul file (*rename* otomatis) dan konfirmasi hapus.
- **Fitur Edit Profil Sendiri (`REQ-USR-02`)**: Penambahan fungsi `updateProfile` pada `AuthViewModel` dan dialog profil pengguna pada `TopAppBar` agar `ADMIN` maupun `DRIVER` dapat memperbarui nama lengkap dan nomor telepon.
- **Integrasi Navigasi & Perbaikan UI**: Penyempurnaan `MainDashboardScreen` dengan navigasi `BottomBar` dinamis berbasis peran (5 tab `ADMIN`, 4 tab `DRIVER`), perbaikan jarak *padding* berlebih akibat `Scaffold` bersarang (`contentWindowInsets = WindowInsets(0.dp)`), serta pengujian akhir menyeluruh.
