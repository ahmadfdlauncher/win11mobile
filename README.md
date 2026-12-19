# Win11 Fluent Launcher (Kotlin + Jetpack Compose)

Launcher Android minimalis bergaya **Windows 11 Fluent Design (Acrylic / Mica)** dengan layout portrait, 6 tile kaca buram (2x3), widget kontrol musik terintegrasi `MediaSession`, App Drawer dengan pencarian alfabetis, wallpaper Bloom kustom, dan floating taskbar Windows 11.

## Fitur Utama
- **Header Jam & Tanggal Minimalis** (`12:45 • Saturday, December 19`)
- **6 Acrylic Frosted-Glass Tiles (2x3 Grid):**
  1. `Aplikasi Sistem` — utilitas inti (Telepon, Kamera, File, Kontak, Kalkulator, Jam, dll.)
  2. `Aplikasi Instalan` — drawer pencarian & daftar alfabetis semua aplikasi
  3. `Pengaturan` — Pengaturan Android + kustomisasi wallpaper, aksen, opasitas, blur, radius sudut, dan dark/light glass
  4. `Media Sosial` — grup aplikasi sosial (Instagram, TikTok, Facebook, X, Threads, dll.)
  5. `Chat & Pesan` — grup aplikasi pesan (WhatsApp, Telegram, Signal, SMS, dll.)
  6. `Pemutar Musik` — judul lagu, artis, album art, progress bar, Play/Pause, Next/Prev via `MediaSession` / `NotificationListenerService`
- **Taskbar Windows 11:** tombol Start (biru), Search, Task View (Recent Apps), 3 aplikasi tersemat (Telepon, Browser, Kamera), dan system tray (Wi-Fi/Data, Volume, Baterai, Jam)
- **Wallpaper Kustom:** default Windows 11 Bloom (dirender secara programatik) + dukungan ganti dari galeri via Android Photo Picker (`PickVisualMedia`)

## Cara Build APK di GitHub Actions (Tanpa Android Studio)
1. Ekstrak file ZIP ini, lalu upload seluruh isinya ke repository baru di GitHub (pastikan folder `.github/workflows/build-apk.yml` ikut terupload).
2. Buka tab **Actions** di repository GitHub Anda.
3. Workflow **Build Android APK** akan berjalan otomatis (atau klik **Run workflow** secara manual).
4. Setelah selesai (tanda centang hijau), buka run tersebut lalu unduh artifact **Win11FluentLauncher-debug-apk**.
5. Ekstrak dan instal `app-debug.apk` di perangkat Android Anda (Android 8.0 / API 26 atau lebih baru).

> Catatan: Workflow ini menggunakan `gradle/actions/setup-gradle@v4` (Gradle 8.9) langsung sehingga Anda tidak perlu membuat `gradlew` atau `gradle-wrapper.jar` secara lokal.

## Pengaturan Setelah Instalasi
1. **Default Launcher:** Buka *Pengaturan* tile -> **Jadikan Launcher Default**. (Di HyperOS/MIUI/One UI, Anda juga bisa mengaturnya lewat *Setelan -> Aplikasi -> Aplikasi default -> Aplikasi layar utama*.)
2. **Pemutar Musik:** Ketuk **Izinkan Akses** pada tile musik (atau lewat menu Pengaturan -> **Akses Pemutar Musik**) lalu aktifkan izin akses notifikasi untuk **Fluent 11 Media Control**.
3. **Task View (Opsional):** Aktifkan layanan **Fluent 11 Task View** di menu *Aksesibilitas* agar tombol Layers di taskbar bisa membuka layar *Recent Apps* sistem.

## Opsional: Font Inter / Segoe UI
Tambahkan file `inter_regular.ttf` dan `inter_semibold.ttf` (atau font Segoe UI berlisensi) ke `app/src/main/res/font/`, lalu ubah `FluentFontFamily` di `app/src/main/java/com/fluentlauncher/win11/ui/theme/Theme.kt`.
