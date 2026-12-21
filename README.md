# Muse Manager

Aplikasi Android pribadi untuk membuka beberapa akun Muse dari satu aplikasi. Profil awal: Joko dan Mamat. Profil lain bisa ditambah dari tombol Tambah profil, maksimal 12 profil.

Setiap profil memakai slot proses Android sendiri dan folder data WebView sendiri melalui `WebView.setDataDirectorySuffix`. Metadata nama profil disimpan di file JSON internal aplikasi. Password tidak disimpan oleh aplikasi ini. Login dilakukan user di halaman resmi `https://muse.ai` di dalam WebView.

## PP profil

PP tiap profil mengikuti akun Muse di profil itu. Caranya: buka profil, login di halaman Muse, ketuk tombol PP di header, lalu Sinkronkan PP dari Muse. Aplikasi mencari gambar avatar akun yang sedang tampil di halaman muse.ai, menyimpannya sebagai PNG kecil di penyimpanan internal per slot, lalu menampilkannya di daftar profil dan header. Sinkron hanya jalan atas ketukan user dan hanya dari halaman muse.ai. Password dan cookie tidak disalin keluar WebView.

Bila avatar tidak ditemukan atau gagal diunduh, aplikasi memberi pesan jujur dan user bisa memilih gambar PP manual dari galeri lewat tombol PP atau menu Atur profil. PP bisa dihapus dari menu yang sama, dan ikut terhapus saat profil dihapus. Belum ada PP tampil inisial nama.

## Pengaturan tampilan

Tombol Pengaturan di layar profil membuka pilihan yang tersimpan otomatis:

- Mode Ikuti sistem, Terang, atau Gelap.
- Warna aksen Oranye bakar, Hijau daun, Biru tinta, atau Merah bata. Teks putih di tombol aksen memenuhi kontras AA; garis aksen mode gelap memakai varian terang.
- Ukuran teks Kecil, Normal, atau Besar untuk aplikasi manager.
- Kepadatan Rapat, Nyaman, atau Lega. Target sentuh utama tetap minimal 48dp.
- Tata letak profil Daftar atau Grid dua kolom.
- Bentuk PP Lingkaran atau Kotak membulat, dan ukuran PP Kecil, Normal, atau Besar.
- Label status sesi ditampilkan atau disembunyikan.
- Gaya baris Berbingkai atau Datar.
- Sudut tampilan Tajam, Lembut, atau Membulat.
- Gerak Animasi hidup atau Kurangi gerak.

Pengaturan diterapkan ke daftar profil, panel update, dialog aplikasi, layar pengaturan, dan chrome WebView. Isi halaman Muse resmi tidak diubah.

## Update otomatis

Versi 1.1 ke atas mengecek `update.json` di repo ini setiap aplikasi dibuka. Bila `versionCode` manifest lebih tinggi, aplikasi menampilkan panel update. User tetap memilih sendiri kapan mengunduh dan memasang. Tidak ada update diam-diam.

APK diterbitkan sebagai file teks base64 di folder `releases/` karena jalur publikasi repo ini hanya menerima snapshot UTF-8. Aplikasi mengunduh file itu, mendekodenya, memeriksa SHA-256 dan package/version APK, lalu membuka installer Android. Android tetap meminta konfirmasi instal dan, bila perlu, izin instal dari Muse Manager.

Manifest saat ini:

- `versionCode`: 3
- `versionName`: 1.2
- APK base64: `releases/muse-multi-manager-1.2.apk.b64`
- SHA-256 APK hasil decode ada di `update.json`

## Instal manual

1. Unduh APK dari rilis yang dibagikan pemilik aplikasi, atau decode file `.apk.b64` menjadi file `.apk`.
2. Buka file APK di HP Android.
3. Izinkan instal dari sumber ini bila Android meminta.
4. Buka Muse Manager, pilih Joko atau Mamat, lalu login.

APK ditandatangani kunci sideload pribadi, bukan rilis Play Store. Update berikutnya harus memakai kunci tanda tangan yang sama agar Android mengizinkan pemasangan di atas versi lama.

## Build

Butuh JDK 17, Android SDK platform 35, build-tools 35.0.0, dan keystore penandatangan. Atur `JAVA_HOME`, `ANDROID_SDK_ROOT`, `KEYSTORE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, dan `KEY_PASSWORD`, lalu jalankan `./build.sh`. Keystore dan password tidak disimpan di repo.

## Batasan

- Belum dites di HP fisik atau emulator.
- Notifikasi push Muse resmi tidak tersedia dari WebView ini.
- Login Google atau penyedia lain bisa menolak WebView. Itu keputusan penyedia login dan tidak dibypass.
- Upload file memakai pemilih file Android, tetapi belum dites di perangkat.
- Kamera dan mikrofon diminta hanya saat halaman meminta izin. Voice belum dites di perangkat.
- Unduhan dari halaman dibuka lewat aplikasi lain yang bisa menangani tautan.
- Menghapus profil membersihkan cookie dan storage WebView slot tersebut sebelum metadata profil dihapus.
- Sinkron PP bergantung pada avatar akun yang tampil di halaman Muse. Bila halaman berubah atau avatar tidak tampil, sinkron bisa gagal dan pilihan gambar manual adalah cadangannya. Belum terverifikasi di HP fisik.
- Cek update butuh internet. Bila offline atau manifest gagal dibaca, daftar profil tetap bisa dipakai dan tombol Coba lagi tersedia.
