INSERT INTO pengguna (id_pengguna, username, password_hash, nama, role) VALUES
(1, 'admin',    'DUMMY_GANTI_DENGAN_HASH', 'Admin Perpustakaan', 'admin'),
(2, 'petugas1', 'DUMMY_GANTI_DENGAN_HASH', 'Petugas Satu',       'petugas');

INSERT INTO kategori (id_kategori, nama_kategori) VALUES
(1, 'Fiksi'), (2, 'Sains'), (3, 'Sejarah'), (4, 'Pelajaran');

INSERT INTO buku (id_buku, judul, pengarang, penerbit, tahun_terbit, id_kategori) VALUES
(1, 'Belajar Java Dasar',         'Penulis Contoh A', 'Penerbit Contoh', 2020, 4),
(2, 'Ilmu Alam Populer',          'Penulis Contoh B', 'Penerbit Contoh', 2018, 2),
(3, 'Sejarah Nusantara Ringkas',  'Penulis Contoh C', 'Penerbit Contoh', 2015, 3),
(4, 'Kumpulan Cerpen Remaja',     'Penulis Contoh D', 'Penerbit Contoh', 2021, 1);

INSERT INTO anggota (id_anggota, no_induk, nama, tipe, kelas, status, tgl_daftar) VALUES
(1, '243040901',          'Rina Contoh',  'siswa', 'XI IPA 1', 'diblokir', '2026-07-15'),
(2, '243040902',          'Dimas Contoh', 'siswa', 'X IPS 2',  'aktif',    '2026-07-15'),
(3, '198001012005011001', 'Budi Contoh',  'guru',  NULL,       'aktif',    '2026-07-16'),
(4, '243040903',          'Sari Contoh',  'siswa', 'XII IPA 3','aktif',    '2026-07-16'),
(5, '243040904',          'Tono Contoh',  'siswa', 'X IPA 2',  'nonaktif', '2026-07-17');

INSERT INTO eksemplar (id_eksemplar, id_buku, kode_eksemplar, status) VALUES
(1, 1, 'BK001-01', 'tersedia'),
(2, 1, 'BK001-02', 'dipinjam'),
(3, 2, 'BK002-01', 'tersedia'),
(4, 2, 'BK002-02', 'dipinjam'),
(5, 3, 'BK003-01', 'dipinjam'),
(6, 4, 'BK004-01', 'tersedia'),
(7, 4, 'BK004-02', 'tersedia');

-- P1: sudah dikembalikan, telat 3 hari, denda belum lunas (Rina)
-- P2: belum kembali, sudah lewat jatuh tempo (Budi, 2 buku)
-- P3: belum kembali, belum jatuh tempo (Dimas)
INSERT INTO peminjaman (id_peminjaman, id_anggota, id_pengguna, tgl_pinjam, tgl_jatuh_tempo) VALUES
(1, 1, 2, '2026-12-01', '2026-12-08'),
(2, 3, 2, '2026-12-05', '2026-12-12'),
(3, 2, 2, '2026-12-15', '2026-12-22');

INSERT INTO detail_peminjaman (id_detail, id_peminjaman, id_eksemplar) VALUES
(1, 1, 1), (2, 2, 2), (3, 2, 5), (4, 3, 4);

INSERT INTO pengembalian (id_pengembalian, id_peminjaman, id_pengguna, tgl_kembali) VALUES
(1, 1, 2, '2026-12-11');

INSERT INTO denda (id_denda, id_pengembalian, hari_telat, jumlah, status, tgl_bayar, id_pengguna) VALUES
(1, 1, 3, 1500.00, 'belum_lunas', NULL, NULL);

INSERT INTO pengguna (id_pengguna, username, password_hash, nama, role) VALUES
(1, 'admin',    '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Admin Perpustakaan', 'admin'),
(2, 'petugas1', '2dad904f71aa0dcf6ea1addaa084a5865ffe448e4d3f900668e1cc7e7b6153d7', 'Petugas Satu',       'petugas');