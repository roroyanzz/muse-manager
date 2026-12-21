# Muse Manager design read

Reading this as: aplikasi utilitas pribadi Android untuk roroyanz memilih akun Muse Joko, Mamat, dan akun tambahan, dengan bahasa visual alat teman sendiri, dial ENERGY 2 / RHYTHM 1 / MOTION 1.

- Warna kertas hangat dan tinta hitam dipilih supaya terasa personal, bukan dashboard SaaS.
- Oranye bakar dipakai hanya untuk aksi tambah profil dan status muat, supaya aksen punya tugas jelas.
- Motif kucing hitam sederhana merujuk avatar Joko pilihan user, bukan logo resmi Muse.
- Daftar profil memakai baris besar, bukan grid kartu, karena tugas utama layar adalah memilih satu akun dengan cepat.
- Radius kecil dan bervariasi: baris 8dp, tombol 6dp, penanda inisial 4dp.
- Tipografi sans bawaan Android dipakai untuk keterbacaan dan ukuran file kecil.
- Gerak hanya progress muat WebView dan progress unduhan update. Tidak ada animasi dekoratif.
- Panel update memakai permukaan kertas yang sama dengan baris profil, bukan kartu promosi. Teksnya menyebut versi, ukuran, hash yang cocok, dan langkah Android berikutnya supaya keputusan instal jelas.
- Error cek update tidak menutup daftar profil. Panel hanya memberi pesan jujur dan tombol Coba lagi.
- Pengaturan memberi mode sistem/terang/gelap, empat aksen terbatas, ukuran teks, kepadatan, tata letak daftar/grid, bentuk dan ukuran PP, label status, gaya baris, sudut tampilan, dan gerak. Pilihan memakai baris radio besar dengan label Dipilih, bukan swatch tanpa nama.
- PP profil adalah gambar akun Muse hasil sinkron atas aksi user, atau pilihan galeri user. Belum ada PP tampil inisial nama di tinta hitam, bukan avatar stok.
- Grid dua kolom hanya pilihan user; bawaan tetap daftar baris karena memilih akun adalah tugas utama.
- Animasi hanya transisi masuk daftar dan panel, dan bisa dimatikan lewat Kurangi gerak.
- Aksen tombol tetap gelap supaya teks putih kontras AA. Di mode gelap, garis pilihan dan progress memakai varian aksen terang supaya tetap terlihat.
