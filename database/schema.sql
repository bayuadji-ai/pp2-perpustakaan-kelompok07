CREATE TABLE `pengguna` (
  `id_pengguna` int PRIMARY KEY AUTO_INCREMENT,
  `username` varchar(50) UNIQUE NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `role` ENUM ('admin', 'petugas') NOT NULL
);

CREATE TABLE `anggota` (
  `id_anggota` int PRIMARY KEY AUTO_INCREMENT,
  `no_induk` varchar(30) UNIQUE NOT NULL COMMENT 'NIS untuk siswa, NIP untuk guru',
  `nama` varchar(100) NOT NULL,
  `tipe` ENUM ('siswa', 'guru') NOT NULL,
  `kelas` varchar(20) COMMENT 'diisi untuk siswa, kosong untuk guru',
  `status` ENUM ('aktif', 'diblokir', 'nonaktif') NOT NULL DEFAULT 'aktif',
  `tgl_daftar` date NOT NULL
);

CREATE TABLE `kategori` (
  `id_kategori` int PRIMARY KEY AUTO_INCREMENT,
  `nama_kategori` varchar(50) UNIQUE NOT NULL
);

CREATE TABLE `buku` (
  `id_buku` int PRIMARY KEY AUTO_INCREMENT,
  `judul` varchar(150) NOT NULL,
  `pengarang` varchar(100),
  `penerbit` varchar(100),
  `tahun_terbit` int,
  `id_kategori` int NOT NULL
);

CREATE TABLE `eksemplar` (
  `id_eksemplar` int PRIMARY KEY AUTO_INCREMENT,
  `id_buku` int NOT NULL,
  `kode_eksemplar` varchar(30) UNIQUE NOT NULL,
  `status` ENUM ('tersedia', 'dipinjam') NOT NULL DEFAULT 'tersedia'
);

CREATE TABLE `peminjaman` (
  `id_peminjaman` int PRIMARY KEY AUTO_INCREMENT,
  `id_anggota` int NOT NULL,
  `id_pengguna` int NOT NULL COMMENT 'petugas yang mencatat',
  `tgl_pinjam` date NOT NULL,
  `tgl_jatuh_tempo` date NOT NULL COMMENT 'tgl_pinjam + lama pinjam (siswa 2 hari, guru 3 hari)'
);

CREATE TABLE `detail_peminjaman` (
  `id_detail` int PRIMARY KEY AUTO_INCREMENT,
  `id_peminjaman` int NOT NULL,
  `id_eksemplar` int NOT NULL
);

CREATE TABLE `pengembalian` (
  `id_pengembalian` int PRIMARY KEY AUTO_INCREMENT,
  `id_peminjaman` int UNIQUE NOT NULL COMMENT '1:1, semua buku dikembalikan sekaligus',
  `id_pengguna` int NOT NULL COMMENT 'petugas penerima',
  `tgl_kembali` date NOT NULL
);

CREATE TABLE `denda` (
  `id_denda` int PRIMARY KEY AUTO_INCREMENT,
  `id_pengembalian` int UNIQUE NOT NULL COMMENT 'hanya dibuat kalau telat',
  `hari_telat` int NOT NULL,
  `jumlah` decimal(10,2) NOT NULL,
  `status` ENUM ('belum_lunas', 'lunas') NOT NULL DEFAULT 'belum_lunas',
  `tgl_bayar` date,
  `id_pengguna` int COMMENT 'petugas penerima bayar, kosong sebelum lunas'
);

ALTER TABLE `buku` ADD FOREIGN KEY (`id_kategori`) REFERENCES `kategori` (`id_kategori`);

ALTER TABLE `eksemplar` ADD FOREIGN KEY (`id_buku`) REFERENCES `buku` (`id_buku`);

ALTER TABLE `peminjaman` ADD FOREIGN KEY (`id_anggota`) REFERENCES `anggota` (`id_anggota`);

ALTER TABLE `peminjaman` ADD FOREIGN KEY (`id_pengguna`) REFERENCES `pengguna` (`id_pengguna`);

ALTER TABLE `detail_peminjaman` ADD FOREIGN KEY (`id_peminjaman`) REFERENCES `peminjaman` (`id_peminjaman`);

ALTER TABLE `detail_peminjaman` ADD FOREIGN KEY (`id_eksemplar`) REFERENCES `eksemplar` (`id_eksemplar`);

ALTER TABLE `peminjaman` ADD FOREIGN KEY (`id_peminjaman`) REFERENCES `pengembalian` (`id_peminjaman`);

ALTER TABLE `pengembalian` ADD FOREIGN KEY (`id_pengguna`) REFERENCES `pengguna` (`id_pengguna`);

ALTER TABLE `pengembalian` ADD FOREIGN KEY (`id_pengembalian`) REFERENCES `denda` (`id_pengembalian`);

ALTER TABLE `denda` ADD FOREIGN KEY (`id_pengguna`) REFERENCES `pengguna` (`id_pengguna`);
