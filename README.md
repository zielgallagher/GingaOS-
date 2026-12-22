# GingaOS — fresh Android launcher starter

Project baru dari nol menggunakan Kotlin + Jetpack Compose. UI mengambil arah visual dari referensi: latar navy-biru, kartu translucent/frosted-glass, outline tipis, sudut besar, dan aksen cyan.

## Fitur yang sudah ada
- Activity terdaftar sebagai HOME launcher dan bisa dipilih sebagai aplikasi Home default Android.
- Jam/tanggal di halaman Home.
- App drawer yang membaca aplikasi berikon launcher dan pencarian nama aplikasi.
- Menjalankan aplikasi saat ikonnya ditekan.
- Halaman Pengaturan baru berbahasa Indonesia: pengaturan kisi, ukuran ikon, Liquid Glass, blur, warna dinamis, pilihan preset wallpaper.

## Build APK di GitHub
1. Buat repository baru atau upload seluruh isi folder ini ke root repository (jangan upload folder pembungkus `GingaOS-Fresh`).
2. Commit ke branch `main` atau `master`.
3. Buka tab **Actions** → workflow **Build GingaOS APK**.
4. Setelah selesai, unduh artifact **GingaOS-debug-apk**.

## Build lokal
Butuh JDK 17, Android SDK, dan Gradle 8.9.
- Linux/macOS: `./build.sh`
- Windows: `build.bat`
- Atau jalankan `gradle assembleDebug`.

APK debug berada di `app/build/outputs/apk/debug/app-debug.apk`.

## Catatan
Ini implementasi awal launcher baru, bukan patch ke project lama. Pengaturan tampilan saat ini adalah UI prototype/state lokal; kontrol wallpaper, kisi, ukuran ikon dan efek belum diterapkan ke seluruh launcher. Efek kaca dibuat dengan transparansi, gradient, dan border Compose, bukan shader blur sistem penuh. Uji build final melalui GitHub Actions sebelum memasang APK di perangkat.
