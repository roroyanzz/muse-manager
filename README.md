# Muse Manager

Aplikasi Android pribadi untuk membuka beberapa akun Muse dari satu aplikasi. Profil awal: Joko dan Mamat. Profil lain dapat ditambah melalui bilah aksi bawah Tambah profil yang tetap terlihat di layar akun, maksimal 12 profil.

Setiap profil memakai slot proses Android sendiri dan folder data WebView sendiri melalui `WebView.setDataDirectorySuffix`. Metadata nama profil disimpan dalam berkas JSON internal aplikasi. Kata sandi tidak disimpan oleh aplikasi ini. Pengguna masuk melalui halaman resmi `https://muse.ai` di dalam WebView.

## Foto profil

Foto profil tiap akun mengikuti akun Muse pada profil tersebut. Caranya: buka profil, masuk di halaman Muse, ketuk tombol Foto pada header, lalu pilih Sinkronkan dari Muse. Aplikasi mencari gambar avatar akun yang sedang tampil di halaman muse.ai, menyimpannya sebagai PNG kecil di penyimpanan internal per slot, lalu menampilkannya pada daftar akun dan header. Sinkronisasi hanya berjalan atas ketukan pengguna dan hanya dari halaman muse.ai. Kata sandi dan cookie tidak disalin keluar WebView.

Bila avatar tidak ditemukan atau gagal diunduh, aplikasi menampilkan pesan yang jelas. Pengguna dapat memilih foto dari galeri melalui tombol Foto atau menu profil. Foto profil dapat dihapus dari menu yang sama dan ikut terhapus saat profil dihapus. Bila belum ada foto, aplikasi menampilkan inisial nama.

## Pengaturan tampilan

Ikon pengaturan pada layar utama membuka pilihan yang tersimpan otomatis dan dikelompokkan per bagian:

- Mode Ikuti sistem, Terang, atau Gelap.
- Warna aksen Oranye bakar, Hijau daun, Biru tinta, atau Merah bata. Teks putih pada tombol aksen memenuhi kontras AA; garis aksen mode gelap memakai varian terang.
- Ukuran teks Kecil, Normal, atau Besar untuk aplikasi manager.
- Kepadatan Rapat, Nyaman, atau Lega. Target sentuh utama tetap minimal 48dp.
- Tata letak profil Daftar atau Grid dua kolom.
- Bentuk foto profil Lingkaran atau Kotak membulat, dan ukuran foto Kecil, Normal, atau Besar.
- Label status sesi ditampilkan atau disembunyikan.
- Gaya baris Berbingkai atau Datar.
- Sudut tampilan Tajam, Lembut, atau Membulat.
- Gerak Animasi hidup atau Kurangi gerak.

Pengaturan diterapkan pada daftar akun, panel pembaruan, dialog aplikasi, layar pengaturan, dan header WebView. Isi halaman Muse resmi tidak diubah.

## Audit anti-slop v1.4

Versi 1.4 diaudit dengan skill anti-slop mode AUDIT. Ringkasan temuan dan perbaikannya ada di `anti-slop/audit-001-2026-12-21.md`. Perbaikan utamanya: kontras inisial foto profil mode gelap, label tombol yang tidak terpotong pada teks besar, state tekan/fokus/nonaktif yang terlihat, label kolom yang terlihat, ikon vektor sendiri, Pengaturan tanpa kotak di dalam kotak, panel pembaruan yang hanya tampil saat ada aksi nyata, copy Bahasa Indonesia yang spesifik, status foto profil yang akurat, dan gerak yang dibatasi sesuai dial MOTION 1. Delivery Gate lulus pada pemeriksaan source kecuali R-35, karena belum ada click-through di HP fisik atau emulator untuk v1.4.

## Pembaruan otomatis

Versi 1.1 ke atas memeriksa `update.json` di repo ini setiap aplikasi dibuka. Sejak v1.5, setiap pemeriksaan dan unduhan memakai query anti-cache unik serta header `Cache-Control: no-cache, no-store, max-age=0` dan `Pragma: no-cache`, sehingga tombol Cek lagi tidak memakai manifest lama dari cache GitHub atau proxy. Bila `versionCode` manifest lebih tinggi, aplikasi menampilkan panel pembaruan. Pengguna tetap memilih sendiri kapan mengunduh dan memasang. Tidak ada pembaruan diam-diam.

APK diterbitkan sebagai berkas teks base64 di folder `releases/` karena jalur publikasi repo ini hanya menerima snapshot UTF-8. Aplikasi mengunduh berkas itu, mendekodenya, memeriksa SHA-256 serta package dan version APK, lalu membuka installer Android. Android tetap meminta konfirmasi instal dan, bila perlu, izin instal dari Muse Manager.

Manifest saat ini:

- `versionCode`: 10
- `versionName`: 1.9
- APK base64: `releases/muse-multi-manager-1.9.apk.b64`
- SHA-256 APK hasil decode ada di `update.json`

## Unduh dan instal di HP

Pengguna HP mengunduh berkas **APK** dari lampiran chat atau rilis yang disediakan pemilik aplikasi, lalu membukanya di HP Android. Berkas `releases/*.apk.b64` di repo ini bukan APK yang bisa langsung dipasang; berkas itu hanya format teks untuk pemeriksa pembaruan di dalam aplikasi. Repo ini tidak menerbitkan APK binary sebagai unduhan langsung GitHub.

1. Unduh lampiran `muse-multi-manager.apk` dari chat atau rilis yang disediakan ke HP.
2. Buka berkas APK tersebut di HP Android.
3. Izinkan instal dari sumber ini bila Android meminta, lalu konfirmasi instal atau pembaruan.
4. Buka Muse Manager, pilih Joko atau Mamat, lalu masuk.

APK ditandatangani kunci sideload pribadi, bukan rilis Play Store. Update berikutnya harus memakai kunci tanda tangan yang sama agar Android mengizinkan pemasangan di atas versi lama.

## Build

Butuh JDK 17, Android SDK platform 35, build-tools 35.0.0, dan keystore penandatangan. Atur `JAVA_HOME`, `ANDROID_SDK_ROOT`, `KEYSTORE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, dan `KEY_PASSWORD`, lalu jalankan `./build.sh`. Keystore dan kata sandi tidak disimpan di repo.

## Batasan

- Belum dites di HP fisik atau emulator untuk versi ini.
- Notifikasi push Muse resmi tidak tersedia dari WebView ini.
- Masuk melalui Google atau penyedia lain dapat ditolak WebView. Itu keputusan penyedia login dan tidak dibypass.
- Unggah berkas memakai pemilih berkas Android, tetapi belum dites di perangkat.
- Kamera dan mikrofon diminta hanya saat halaman meminta izin. Voice belum dites di perangkat.
- Unduhan dari halaman dibuka melalui aplikasi lain yang dapat menangani tautan.
- Menghapus profil membersihkan cookie dan storage WebView slot tersebut sebelum metadata profil dihapus.
- Sinkronisasi foto profil bergantung pada avatar akun yang tampil di halaman Muse. Bila halaman berubah atau avatar tidak tampil, sinkronisasi dapat gagal dan pilihan foto dari galeri adalah cadangannya.
- Pemeriksaan update membutuhkan internet. Bila offline atau manifest gagal dibaca, daftar akun tetap dapat dipakai dan tombol Coba lagi tersedia.


## Tampilan v1.7

Versi 1.7 menerapkan rangkaian skill antarmuka jakubkrehel, emilkowalski, ibelick/ui-skills, dan anti-slop: header ringan tanpa panel gelap besar, daftar akun berkelompok dengan chevron dan titik status, tombol Tambah profil pill melayang, Pengaturan berkelompok inset dengan pilihan aktif bertint aksen, dialog destruktif yang jelas, dan gerak masuk 180ms yang menghormati Kurangi gerak. Pratinjau sebelum/sesudah ada di `preview/ui-v17-sebelum-sesudah.png` (mock dari layout kode, bukan tangkapan layar HP).

## Pengaturan v1.8
Versi 1.8 merapikan menu Pengaturan: pilihan dikelompokkan ke Tampilan, Keterbacaan, Profil, Gerak, dan Pratinjau, ada ringkasan pilihan aktif di atas, radio konsisten di kanan, dan garis pemisah tidak lagi menggantung di akhir grup. Semua fungsi pengaturan v1.7 dipertahankan. Pratinjau sebelum/sesudah ada di `preview/pengaturan-v18-sebelum-sesudah.png` (mock dari layout kode, bukan tangkapan layar HP).

## Pengaturan v1.9
Versi 1.9 merombak menu Pengaturan jadi daftar ringkas: satu baris per pengaturan dengan nilai aktif di kanan, ketuk baris membuka lembar pemilih di bawah layar untuk pengaturan itu saja. Warna aksen memakai swatch, pilihan aktif bertanda centang. Semua fungsi pengaturan sebelumnya dipertahankan. Pratinjau ada di `preview/pengaturan-v19.png` (mock dari layout kode, bukan tangkapan layar HP).
