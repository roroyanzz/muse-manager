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

## Redesign v1.7 — seluruh rangkaian skill antarmuka

Audit memakai lensa jakubkrehel (better-ui/layout/colors/typography/accessibility/motion/writing/interface), emilkowalski (apple-design, emil-design-eng, animate, gestures, mobile-native, animation-performance, interrupt-ui, prototype/variant sebagai pembanding arah), ibelick/ui-skills (baseline-ui, improve-ui, fixing-accessibility, fixing-motion-performance, ui-skills-root), dan anti-slop. Skill yang tidak relevan untuk APK Android native dilewati: write-swift, ask-sonner, animate-expo, pick-ui-library, filming/photographing-software, session-reels, fixing-metadata web.

- Panel identitas gelap besar dihapus. Header kini mark kucing kecil, tombol pengaturan ghost, judul besar 32sp di atas kertas, subjudul, dan pill kepercayaan satu baris dengan titik status.
- Daftar akun menjadi daftar berkelompok satu permukaan radius 18dp dengan pemisah inset, chevron buka, titik status sesi, dan menu ghost. Grid tetap pilihan pengguna.
- Tombol Tambah profil menjadi pill melayang berelevasi di bilah bawah transparan, label "+ Tambah profil".
- Pengaturan: judul bagian eyebrow di luar kartu, deskripsi singkat, kartu inset radius 18dp, pemisah inset, pilihan aktif bertint aksen lembut.
- Palet kertas lebih netral, garis lebih lembut, radius lembut 16/14dp, tipografi sans-serif-medium, line-height 1,18. Kontras terhitung: teks utama 15,44:1, teks sekunder 5,84:1, putih di aksen 5,92:1, mode gelap 17,38:1 dan 10,49:1.
- Gerak masuk 180ms ease-out satu titik fokus, menghormati Kurangi gerak. Target sentuh minimal 48dp, tombol 52dp, nama aksesibel dipertahankan.
- Aksi destruktif Hapus pada dialog berwarna merah dengan latar lembut. Keadaan kosong punya satu aksi jelas. Panel pembaruan bertint aksen lembut.
- Header akun memakai kertas dan ikon ghost, progress 3dp, pill memuat gelap. R-35 tetap belum lulus sampai click-through HP fisik/emulator.

## Pengaturan v1.8
- Menu Pengaturan dikelompokkan ke Tampilan, Keterbacaan, Profil, Gerak, dan Pratinjau; judul grup eyebrow di luar kartu, judul sub-bagian di dalam kartu.
- Ringkasan pilihan aktif (Mode, Aksen, Teks) di atas dengan tint aksen lembut.
- Radio konsisten di kanan untuk semua pilihan termasuk warna aksen; pemisah hanya di antara baris, tidak menggantung di akhir sub-bagian; catatan hanya pada sub-bagian yang perlu penjelasan.
- Target sentuh baris minimal 52dp, padding menghormati inset status bar dan gestur. Pratinjau `preview/pengaturan-v18-sebelum-sesudah.png` adalah mock dari layout kode, bukan tangkapan layar HP. R-35 belum lulus.

## Pengaturan v1.9
- Redesign total menu Pengaturan: layar awal ringkas satu baris per pengaturan (nama kiri, nilai aktif + chevron kanan, swatch untuk warna aksen), dikelompokkan Tampilan/Keterbacaan/Profil/Gerak, pratinjau profil satu baris di atas.
- Ketuk baris membuka lembar pemilih bawah (bottom sheet) untuk satu pengaturan: judul, catatan, pilihan dengan tint aksen + centang untuk yang aktif, swatch warna untuk aksen, tombol Batal. Tidak ada lagi radio bertumpuk memenuhi layar.
- Semua 11 pengaturan dan nilai tersimpan dipertahankan; baris 52dp, pilihan lembar 56dp. Pratinjau `preview/pengaturan-v19.png` mock dari layout kode, bukan tangkapan layar HP. R-35 belum lulus.
