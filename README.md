# SiPerpus - Sistem Informasi Perpustakaan Sekolah

Proyek Akhir Praktikum Pemrograman II (IF21W0508), Universitas Pasundan.
Dosen: Wanda Gusdya Purnama. Kelompok 7, kasus **SK-02 Perpustakaan Sekolah**.

## Anggota Kelompok

| Nama                             | NRP       | Akun GitHub                          |
| -------------------------------- | --------- | ------------------------------------ |
| Bayu Adji Prakoso (ketua)        | 243040040 | https://github.com/bayuadji-ai       |
| Rayhan Faiz Adzikra              | 243040041 | https://github.com/RayhanFaizAdzikra |
| Muhammad Rafi Fathurrahman Hamid | 243040056 | https://github.com/rafihamid644      |

## Deskripsi Kasus

Sebuah perpustakaan SMA masih mencatat peminjaman buku di buku besar. SiPerpus
menggantikannya dengan aplikasi desktop yang mencatat anggota, buku, peminjaman,
pengembalian, dan denda dalam satu basis data.

Proses bisnis yang dicakup:

1. **Pendaftaran anggota.** Anggota berupa siswa atau guru dengan batas pinjam berbeda
   (siswa 2 buku, guru 3 buku).
2. **Peminjaman.** Eksemplar berstatus dipinjam. Peminjaman ditolak bila kuota habis atau
   anggota masih punya denda belum lunas.
3. **Pengembalian.** Eksemplar kembali tersedia dan keterlambatan dihitung.
4. **Denda.** Denda tercatat, dilunasi, lalu status anggota kembali aktif.
5. **Laporan.** Peminjaman per periode dan keterlambatan per kelas, lengkap dengan pratinjau
   dan cetak.

Aturan bisnis yang dipakai: lama pinjam 7 hari untuk semua anggota, denda Rp1.000 per hari
untuk siswa dan guru, satu denda per pengembalian, denda dilunasi sekaligus, dan riwayat
transaksi tidak dihapus.

## Fitur (F1-F6)

| Kode | Fitur                                                                                          | Lokasi                                                                                       |
| ---- | ---------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------- |
| F1   | Login dengan kata sandi ter-hash (SHA-256)                                                     | `FormLogin`, `AuthService`                                                                   |
| F2   | Pendaftaran anggota, pengelolaan buku dan eksemplar, peminjaman, pengembalian, pelunasan denda | `FormAnggota`, `FormBuku`, `FormKategori`, `FormPeminjaman`, `FormPengembalian`, `FormDenda` |
| F3   | Basis data relasional MySQL (9 tabel, 10 kunci asing)                                          | `database/schema.sql`                                                                        |
| F4   | Validasi masukan dengan pesan yang jelas                                                       | model, service, dan form                                                                     |
| F5   | Pencarian buku berdasarkan judul atau pengarang                                                | `FormBuku`, `BukuDaoJdbc.cari()`                                                             |
| F6   | Laporan berparameter dengan pratinjau dan cetak                                                | `FormLaporan`, `LaporanDaoJdbc`                                                              |

## Lingkungan Pengembangan

| Komponen          | Versi                                                              |
| ----------------- | ------------------------------------------------------------------ |
| JDK               | 25 (kompilasi ke target Java 17 lewat `maven.compiler.release=17`) |
| IDE               | Visual Studio Code dengan Extension Pack for Java                  |
| Build             | Apache Maven                                                       |
| Laragon           | 7.0.6                                                              |
| MySQL             | 8.4.3                                                              |
| MySQL Connector/J | 26.10.0                                                            |

Library yang dipakai hanya Java Swing dan MySQL Connector/J. JUnit 3.8.1 ada di `pom.xml`
sebagai dependensi pengujian bawaan template Maven dan tidak dipakai oleh aplikasi.

## Struktur Repositori

```
source/perpustakaan-sekolah/   proyek Maven (kode sumber Java)
database/schema.sql            skema basis data
database/data_uji.sql          data uji sintetis
config/db.properties.example   contoh konfigurasi koneksi
dokumen/                       laporan, proposal desain, backlog, log kontribusi, refleksi
```

Kode sumber berada di paket `perpustakaan` dengan lima lapisan: `model`, `dao`
(interface `XxxDao` dan implementasi `XxxDaoJdbc`), `service`, `view` (form Swing), dan `util`.
Alurnya GUI -> Service -> DAO -> Database.

## Cara Menyiapkan dan Menjalankan

### 1. Siapkan basis data

1. Jalankan Laragon, lalu klik **Start All** sampai Apache dan MySQL aktif.
2. Buka phpMyAdmin (menu Laragon -> MySQL -> phpMyAdmin, atau `http://localhost/phpmyadmin`).
   Pada Laragon bawaan, pengguna `root` dengan kata sandi kosong.
3. Buat basis data baru bernama **`db_perpustakaan`** (collation `utf8mb4_general_ci`).
4. Pilih basis data itu, buka tab **Import**, impor `database/schema.sql`, lalu impor
   `database/data_uji.sql`.

`schema.sql` tidak membuat basis datanya sendiri, jadi langkah 3 wajib dilakukan lebih dulu.

### 2. Atur konfigurasi koneksi

Salin `config/db.properties.example` menjadi `config/db.properties`, lalu sesuaikan:

```properties
db.url=jdbc:mysql://localhost:3306/db_perpustakaan
db.user=root
db.password=
```

Berkas `config/db.properties` berisi kredensial lokal dan tidak ikut di repositori.
Aplikasi mencari berkas ini dari folder kerja ke atas, jadi jalankan dari dalam
`source/perpustakaan-sekolah`.

### 3. Build dan jalankan

**Lewat VS Code:** buka folder `source/perpustakaan-sekolah`, tunggu Maven selesai mengunduh
dependensi, lalu jalankan `src/main/java/perpustakaan/App.java` (tombol Run di atas
`main`).

**Lewat terminal:**

```powershell
cd source/perpustakaan-sekolah
mvn -q compile dependency:copy-dependencies
java -cp "target/classes;target/dependency/*" perpustakaan.App
```

### 4. Akun dummy untuk pengujian

| Username | Kata sandi | Peran   |
| -------- | ---------- | ------- |
| admin    | admin123   | admin   |
| petugas1 | petugas123 | petugas |

Kata sandi disimpan di tabel `pengguna` sebagai hash SHA-256. Data anggota, buku, dan
transaksi pada `data_uji.sql` bersifat sintetis. Data uji juga memuat anggota dengan status
diblokir dan denda belum lunas untuk menguji penolakan peminjaman.

Untuk menambah akun, hitung SHA-256 dari kata sandinya, lalu tambahkan baris pada tabel
`pengguna`:

```sql
INSERT INTO pengguna (username, password_hash, nama, role)
VALUES ('petugas2', SHA2('kata_sandi_baru', 256), 'Petugas Dua', 'petugas');
```

## Alur Demo Singkat

Urutan ini menjalankan alur inti dari awal sampai akhir (gunakan data uji bawaan):

1. Login sebagai `admin` / `admin123`.
2. **Anggota:** daftarkan anggota baru (siswa atau guru). Coba nomor induk yang sudah ada untuk
   melihat pesan validasi.
3. **Buku:** cari buku lewat kolom "Judul / pengarang", atau tambahkan buku dan eksemplarnya.
4. **Peminjaman:** cari anggota lewat nomor induk, pilih eksemplar tersedia, lalu pinjam.
   Coba anggota yang kuotanya habis atau masih punya denda untuk melihat penolakannya.
5. **Pengembalian:** isi ID peminjaman dengan tanggal kembali yang melewati jatuh tempo.
   Denda tercatat otomatis.
6. **Denda:** lunasi denda yang tercatat.
7. **Laporan:** pilih "Peminjaman per Periode", isi rentang tanggal, lalu "Muat Laporan".
   Buka "Pratinjau & Cetak..." untuk melihat hasil cetak.

## Pemecahan Masalah

| Pesan atau gejala                                       | Penyebab dan solusi                                                                                                                             |
| ------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------- |
| `File config/db.properties tidak ditemukan`             | Berkas konfigurasi belum dibuat. Salin `db.properties.example` menjadi `db.properties`, lalu jalankan dari dalam `source/perpustakaan-sekolah`. |
| `Access denied for user 'root'`                         | Kata sandi MySQL tidak kosong. Isi `db.password` sesuai kata sandi MySQL Anda.                                                                  |
| `Communications link failure` atau `Connection refused` | MySQL belum aktif. Klik **Start All** di Laragon.                                                                                               |
| `Unknown database 'db_perpustakaan'`                    | Basis data belum dibuat. Buat `db_perpustakaan` di phpMyAdmin, lalu impor kedua berkas SQL.                                                     |
| `Table ... doesn't exist`                               | `schema.sql` belum diimpor ke basis data yang benar.                                                                                            |

## Pembagian Tugas

| Anggota             | Tanggung jawab                                                                             |
| ------------------- | ------------------------------------------------------------------------------------------ |
| Bayu Adji Prakoso   | Skema basis data, model, login dan menu utama, Form Anggota, Form Buku, tampilan antarmuka |
| Rafi                | Peminjaman (service dan form), pengelolaan kategori & Eksemplar                            |
| Rayhan Faiz Adzikra | Pengembalian dan denda (service dan form), Form Laporan, laporan di lapisan DAO            |
