SISTEM MANAJEMEN STUDIO FOTO (Java Swing + JDBC + PostgreSQL)
Kelompok Println pbo x sbd

ISI FOLDER
  database.sql         skrip database (sama dengan studio_foto.sql)
  db.properties        URL/user/password database  <-- WAJIB diubah password-nya
  lib\                 driver JDBC PostgreSQL (postgresql-42.7.2.jar)
  src\studiofoto\...   kode sumber Java
  compile.bat          kompilasi
  uji-koneksi.bat      cek koneksi tanpa GUI
  run.bat              jalankan aplikasi

LANGKAH (butuh JDK 11 atau lebih baru)
  1. psql -U postgres -c "CREATE DATABASE studio_foto;"
  2. psql -U postgres -d studio_foto -f database.sql
  3. Edit db.properties -> isi db.password
  4. compile.bat
  5. uji-koneksi.bat      (harus muncul "BERHASIL terhubung")
  6. run.bat              (login: admin / admin123)
