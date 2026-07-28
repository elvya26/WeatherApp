# WeatherForecastApp

Aplikasi Prakiraan Cuaca menggunakan Jetpack Compose, Retrofit, dan Open-Meteo API.

## 1. Tampilan Aplikasi

Berikut adalah screenshot dari berbagai state aplikasi:

|                  Beranda                  |           Detail & Forecast 7 Hari            |             Pull to Refresh             |
|:-----------------------------------------:|:---------------------------------------------:|:---------------------------------------:|
| ![Loading State](screenshots/beranda.png) | ![Success State](screenshots/detailcuaca.png) | ![Error State](screenshots/refresh.png) |

## 2. Dokumentasi Pengembangan

### Prompt yang Digunakan
1. "Fix this issue" (untuk memperbaiki error `compileSdk` versi 36.1 ke 37).
2. "a) Pull-to-Refresh: Tambahkan fitur tarik untuk refresh data cuaca menggunakan Modifier.pullRefresh atau SwipeRefresh. b) Lokasi Dinamis: Tambahkan TextField untuk input nama kota, gunakan Geocoding API Open-Meteo untuk mendapatkan koordinat, lalu fetch prakiraan cuaca kota tersebut. c) Forecast 7 Hari: Ubah parameter forecast_days menjadi 7 dan tambahkan LazyColumn untuk menampilkan seluruh data. Tambahkan parameter hourly untuk data per jam."

### Kode yang Dihasilkan & Perubahan Manual

#### Perbaikan SDK (Manual/AI Assisted)
**Perubahan:** Mengubah `compileSdk` dan `targetSdk` di `app/build.gradle.kts` menjadi version 37.
**Alasan:** Dependency `androidx.lifecycle:lifecycle-runtime-compose-android:2.11.0` membutuhkan Android API level 37 atau lebih tinggi. Versi 36.1 yang digunakan sebelumnya tidak mencukupi.

#### Implementasi Pull-to-Refresh
**Perubahan:** Menggunakan `PullToRefreshBox` dari Material3 (Experimental API).
**Alasan:** Memberikan pengalaman pengguna yang modern sesuai standar Material Design 3 untuk memperbarui data cuaca.

#### Geocoding API (Lokasi Dinamis)
**Perubahan:** Menambahkan `GeocodingApiService` dan mengintegrasikannya ke `WeatherRepository`.
**Alasan:** Open-Meteo Weather API membutuhkan koordinat (lat/lon). Geocoding API digunakan untuk menerjemahkan nama kota input pengguna menjadi koordinat tersebut.

#### Forecast 7 Hari & Data Per Jam
**Perubahan:** 
- Menambahkan parameter `forecast_days=7` dan `hourly=temperature_2m` pada API request.
- Mengubah `WeatherCard` menjadi expandable menggunakan `AnimatedVisibility`.
- Menambahkan `LazyRow` di dalam card untuk menampilkan suhu per jam.
**Alasan:** Memenuhi requirement untuk menampilkan data yang lebih lengkap dan interaktif.

## Cara Menjalankan
1. Clone repository ini.
2. Buka di Android Studio Ladybug atau yang lebih baru.
3. Pastikan SDK 37 sudah terinstall.
4. Jalankan aplikasi pada Emulator atau Device fisik.
