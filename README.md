# Assistive Buttons

Aplikasi Android sederhana dengan tombol mengambang untuk:

- volume naik
- volume turun
- lock screen

## Cara pakai

1. Buka proyek ini di Android Studio.
2. Tunggu Gradle sync selesai.
3. Jalankan ke HP Android.
4. Buka aplikasinya lalu aktifkan:
   - izin tampilan mengambang
   - izin lock screen
5. Tekan `Mulai tombol mengambang`.

## Build APK via GitHub

1. Buat repository baru di GitHub.
2. Upload semua isi proyek ini ke repository tersebut.
3. Buka tab `Actions`.
4. Jalankan workflow `Build APK`, atau cukup push ke branch `main`.
5. Tunggu proses selesai.
6. Buka hasil workflow lalu download artifact `AssistiveButtons-debug-apk`.
7. Di dalam artifact akan ada file `app-debug.apk`.

## Upload dari HP

1. Download file ZIP proyek ini.
2. Ekstrak.
3. Upload isi folder `AssistiveButtons` ke repository GitHub.
4. Setelah workflow selesai, download artifact APK dari halaman Actions GitHub.

## Catatan

- Fungsi lock screen memakai `DevicePolicyManager`, jadi izin admin perangkat harus diaktifkan satu kali.
- Panel tombol mengambang bisa digeser.
- Tombol `×` pada panel dipakai untuk menutup panel.
- APK yang dihasilkan oleh workflow adalah `debug APK`, jadi biasanya saat install pertama kali Android akan meminta izin instalasi dari browser/file manager.
