# Tugas Thread & Database Java — RuangSiswa

Implementasi requirement `tugas.png` (Thread dan Database di Java) menggunakan MariaDB database `RuangSiswa`.

## Requirement & Implementasi

1. **Database & Connector**
   - Driver: `lib/mysql-connector-j.jar` (sudah disalin ke folder proyek).
   - Referensi VS Code diatur di `.vscode/settings.json` (`java.project.referencedLibraries`).
2. **CRUD dengan DAO** — `src/dao/SiswaDAO.java`
   - `Connection`, `PreparedStatement`, `ResultSet`.
   - Transaksi (`setAutoCommit(false)`, `commit()`, `rollback()`) pada CREATE, UPDATE, DELETE.
   - READ memakai `JOIN` tabel `siswa` dan `pengguna`.
3. **Pola Thread → `invokeLater` → UI** — `src/gui/SiswaGUI.java`
   - Operasi database dijalankan di background thread (`db-worker` / `db-loader`).
   - Update komponen Swing dilakukan lewat `SwingUtilities.invokeLater`.
4. **GUI + Thread**
   - Klik tombol → semua tombol di-disable → label status berubah menjadi
     `"Saving..."` / `"Memuat..."` / `"Menghapus..."` → operasi DB selesai →
     tabel dimuat ulang dan tombol aktif kembali.

## Struktur Proyek

```
thread-db-assignment/
├── .gitignore
├── .vscode/settings.json
├── db.properties              (tidak ikut ke git)
├── lib/mysql-connector-j.jar
├── run.sh
├── run.bat
└── src/
    ├── model/Siswa.java
    ├── dao/DBUtil.java
    ├── dao/SiswaDAO.java
    └── gui/SiswaGUI.java
```

## Database

- Server: MariaDB, database `RuangSiswa`.
- Tabel yang dipakai:
  - `pengguna`: `id_pengguna` (PK), `nama_lengkap`, `email` (UNIQUE), `tgl_lahir`, `no_tlp`, `alamat`.
  - `siswa`: `id_siswa` (PK, FK ke `pengguna.id_pengguna`), `tingkat_sekolah`, `nama_sekolah`.
- Koneksi diatur di `db.properties` (format `db.url`, `db.user`, `db.password`).
  Bisa juga dioverride lewat environment variable `DB_URL`, `DB_USER`, `DB_PASSWORD`.
- File `db.properties` sudah masuk `.gitignore` dan permission-nya `600`.

## Cara Menjalankan

**Lewat terminal:**

```bash
cd /home/fyze/Projects/thread-db-assignment
./run.sh
```

**Lewat Windows (cmd):**

```bat
run.bat
```

atau klik dua kali `run.bat` di File Explorer. Pastikan JDK (`javac` dan `java`) sudah ada di `PATH`.

**Lewat VS Code:**
1. Buka folder `thread-db-assignment`.
2. Pastikan Java extension terpasang; referensi jar sudah dibaca dari `.vscode/settings.json`.
   Jika perlu, cek di sidebar **JAVA PROJECTS → Referenced Libraries**.
3. Buka `src/gui/SiswaGUI.java`, lalu jalankan `main`.

## Fitur GUI

- Tabel daftar siswa (JOIN `pengguna` + `siswa`).
- Form input: nama, email, tanggal lahir, no HP, alamat, tingkat sekolah (SD/SMP/SMA), nama sekolah.
- Tombol: **Muat**, **Simpan** (CREATE), **Update**, **Hapus** (dengan konfirmasi).
- Validasi field wajib, format email, tanggal `yyyy-MM-dd`, dan panjang kolom.
- ID siswa baru dibuat otomatis (`PGNxxx`).

## Catatan Pengujian

- CRUD dan rollback sudah diuji langsung ke `RuangSiswa`.
- Rollback diuji dengan insert yang gagal `Data too long` → tidak ada baris tersisa.
- GUI diuji otomatis: tombol disable + label `"Saving..."` saat Update, lalu
  kembali aktif setelah data dimuat ulang.
- Backup database sebelum pengujian: `/tmp/ruangsiswa_backup_20261219_220423.sql`.
