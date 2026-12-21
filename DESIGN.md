# Muse Manager design read

Reading this as: aplikasi utilitas pribadi Android untuk memilih akun Muse Joko, Mamat, dan akun tambahan, dengan bahasa visual segar hijau tinta dan kertas mint, dial ENERGY 2 / RHYTHM 2 / MOTION 1.

- Panel identitas hijau tinta di layar utama memberi titik fokus dan membedakan aplikasi dari panel tombol mentah.
- Kertas mint dan permukaan putih membuat daftar akun terasa ringan. Mode gelap memakai hijau arang dengan teks terang berkontras AA.
- Warna aksen pilihan pengguna hanya dipakai untuk aksi utama, status muat, pilihan aktif, dan garis header WebView.
- Motif kucing hitam sederhana merujuk avatar Joko pilihan pengguna, bukan logo resmi Muse.
- Baris akun memakai foto profil, nama satu baris, status singkat, penanda buka, dan ikon menu 48dp. Grid dua kolom tetap pilihan pengguna.
- Header halaman Muse ringkas: tombol kembali ikon, foto profil, nama dan status satu baris, tombol Foto, dan ikon muat ulang. Semua target sentuh minimal 48dp.
- Pengaturan dikelompokkan per bagian dengan baris pilihan datar dan garis pemisah, bukan kotak di dalam kotak, supaya mudah dipindai di layar sempit dan teks besar.
- Dialog aksi menampilkan penjelasan singkat dan tombol penuh yang dapat digulir. Tidak ada aksi yang tersembunyi di bawah penjelasan. Tombol dialog mengikuti aksen dan mode pilihan pengguna.
- Foto profil adalah gambar akun Muse hasil sinkronisasi atas aksi pengguna, atau pilihan galeri pengguna. Bila belum ada foto, inisial nama tampil di atas hijau tinta gelap dengan kontras AA di mode terang dan gelap.
- Panel pembaruan hanya tampil saat ada aksi nyata: pembaruan tersedia, unduhan berjalan, siap dipasang, atau pemeriksaan gagal dengan tombol coba lagi.
- Ikon pengaturan, kembali, muat ulang, menu profil, dan foto profil adalah vektor sendiri dengan nama aksesibel, bukan glyph teks.
- Tombol dan baris yang dapat diketuk punya state tekan, fokus, dan nonaktif yang terlihat. Label tombol boleh dua baris agar tidak terpotong pada teks besar.
- Gerak dibatasi pada panel identitas dan panel pembaruan saat muncul, tanpa animasi bertahap pada baris akun atau grup pengaturan. Pengaturan Kurangi gerak mematikannya.
- Audit anti-slop v1.4 tercatat di `anti-slop/audit-001-2026-12-21.md`. R-35 belum lulus sampai ada click-through di HP fisik atau emulator.
- Radius mengikuti pilihan pengguna, dengan panel identitas dan grup pengaturan sedikit lebih membulat untuk hierarki.
- Tipografi sans bawaan Android dipakai untuk keterbacaan dan ukuran berkas kecil.
- Pemeriksa pembaruan v1.5 memakai alamat anti-cache unik untuk manifest dan unduhan APK. Panel pembaruan tetap hanya tampil saat ada aksi nyata, dan validasi host, SHA-256, ukuran, package, serta versionCode tidak berubah.
- Aksi Tambah profil v1.6 berada pada bilah bawah tetap di layar akun, di atas area navigasi/gestur, dengan padding konten agar akun terakhir tidak tertutup.
