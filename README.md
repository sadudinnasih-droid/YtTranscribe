# YouTube Speech-to-Text — Proyek APK Mandiri Android (Kotlin + GitHub Actions)

Kerangka proyek Android **mandiri (tanpa Termux)** yang menyatukan:
- **`youtubedl-android`** (Python + `yt-dlp` + FFmpeg tertanam di dalam APK)
- **`whisper.cpp`** (dikompilasi native via NDK/CMake khusus `arm64-v8a`)
- **Model default `base` (~145 MB)** dengan dua mode build:
  1. **`bundle_model = true` (Default di workflow):** File `ggml-base.bin` langsung ditanam di dalam APK. Unduhan besar terjadi **sekali saja saat mengunduh APK**; begitu selesai instal & dibuka, aplikasi hanya menyalin model secara lokal (~2 detik) dan langsung siap dipakai 100% tanpa unduhan tambahan.
  2. **`bundle_model = false`:** APK lebih ringkas (~150 MB lebih kecil). Begitu pertama kali dibuka, aplikasi otomatis mengunduh `ggml-base.bin` dari Hugging Face (lengkap dengan progress bar & dukungan *resume*).

> **Kenapa tidak benar-benar diunduh saat *Package Installer* berjalan?**
> Sistem operasi Android melarang aplikasi *sideload* (`.apk`) menjalankan kode atau mengunduh file selama proses instalasi berlangsung. Opsi `bundle_model = true` adalah cara paling dekat dengan pengalaman "install sekali, langsung siap tanpa tunggu unduhan lagi".

---

## Cara Build Jadi File `.apk` via GitHub Actions (Tanpa Android Studio)

1. Buat repositori baru (public/private) di **GitHub**.
2. Ekstrak file ZIP ini, lalu unggah seluruh **isi** foldernya (termasuk folder tersembunyi `.github/workflows/build-apk.yml`) ke repositori tersebut.
3. Buka tab **Actions** → pilih workflow **"Build Standalone Android APK"** → klik **Run workflow**.
4. Pilih opsi:
   - `bundle_model`: **`true`** *(direkomendasikan — langsung siap pakai setelah install)* atau **`false`** *(APK lebih kecil, unduh model otomatis saat pertama dibuka)*.
   - `model_name`: **`base`** *(default)*.
5. Tunggu proses kompilasi selesai (~10–15 menit), lalu unduh file **`.apk`** di bagian **Artifacts** paling bawah halaman build.
6. Salin ke HP Android dan pasang. *(Aktifkan izin "Instal aplikasi tidak dikenal" untuk pengelola file/browser bila diminta.)*

---

## Catatan Jujur & Penyesuaian Pertama

Kerangka ini disiapkan **tanpa akses kompilasi Android SDK/NDK dan tanpa pengecekan rilis Maven terbaru secara langsung**. Bila build pertama di GitHub Actions menampilkan error pada tahap dependency/CMake:
- **Error resolusi `youtubedl-android`:** Periksa nomor rilis terbaru di repositori `junkfood02/youtubedl-android`, lalu sesuaikan nilai `YTDLP_ANDROID_VERSION` di `gradle.properties`.
- **Error CMake pada `whisper.cpp`:** Karena workflow melakukan `git clone --depth 1` cabang utama `ggml-org/whisper.cpp`, flag CMake atau signature `whisper.h` bisa berubah sewaktu-waktu. Jika muncul error kompilasi di `whisper_jni.cpp` atau `CMakeLists.txt`, kirimkan potongan log error-nya untuk langsung disesuaikan.
- **Saat YouTube menolak unduhan di kemudian hari:** Tidak perlu *build* ulang APK — tekan tombol **Update** di pojok kanan atas aplikasi untuk memperbarui `yt-dlp` secara internal.
