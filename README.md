# PMI Hadir

Aplikasi Android mandiri dengan antarmuka web responsif yang dibuka di dalam
WebView. Halaman HTML, CSS, dan JavaScript dikemas bersama APK; tidak ada situs
atau server eksternal yang perlu dibuka. Data anggota dan absensi disimpan lokal
di SQLite sehingga aplikasi tetap berfungsi tanpa koneksi internet. Rekap hari
ini dapat dibagikan melalui aplikasi lain di ponsel.

## Fitur

- Tambah anggota dengan nama, NIM/NPM, dan divisi.
- Cari anggota berdasarkan nama atau NIM/NPM.
- Catat status harian: Hadir, Izin, Sakit, atau Alpa; status dapat dikembalikan
  ke Belum diisi.
- Ringkasan jumlah anggota, hadir, izin, sakit, alpa, dan belum diisi.
- Bagikan rekap absensi sebagai teks.
- Data tetap tersimpan di perangkat; aplikasi tidak meminta izin internet.

## Pilar PBO pada aplikasi

- **Abstraksi:** `Person` dan kontrak `AttendanceRepository` menyembunyikan detail
  implementasi dari layar aplikasi.
- **Enkapsulasi:** properti model bersifat privat dan diakses melalui method;
  `AttendanceService` memvalidasi data anggota dan absensi.
- **Pewarisan:** `Member` mewarisi identitas dasar dari `Person`.
- **Polimorfisme:** `Member` mengimplementasikan `getIdentityLabel()` dan tiap
  nilai `AttendanceStatus` menyediakan deskripsi yang sesuai dengan statusnya.

## Membuka dan membangun APK

1. Buka folder proyek ini di Android Studio.
2. Pastikan Android SDK Platform 35 terpasang dan sinkronkan proyek Gradle.
3. Jika diminta, izinkan Android Studio mengunduh Gradle Plugin dan komponen SDK
   untuk proses build pertama.
4. Pilih **Build > Build APK(s)**. APK debug berada di
   `app/build/outputs/apk/debug/app-debug.apk`.

Konfigurasi minimum aplikasi adalah Android 6.0 (API 23). APK tidak meminta
izin internet dan tidak membutuhkan layanan server atau kredensial eksternal.
