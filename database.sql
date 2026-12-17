-- =====================================================================
--  SISTEM MANAJEMEN STUDIO FOTO  -  Skema PostgreSQL (versi perbaikan)
--  Kelompok Println pbo x sbd
--  Jalankan:  psql -U postgres -d studio_foto -f studio_foto.sql
--  PERINGATAN: skrip ini DROP semua tabel lama lalu membuat ulang.
-- =====================================================================
\set ON_ERROR_STOP on
SET client_min_messages TO WARNING;

CREATE EXTENSION IF NOT EXISTS btree_gist;  -- untuk anti-bentrok jadwal
CREATE EXTENSION IF NOT EXISTS pgcrypto;    -- untuk hash password (bcrypt)

DROP VIEW  IF EXISTS v_daftar_booking CASCADE;
DROP TABLE IF EXISTS pembayaran, pemakaian_properti, booking, jadwal_sesi,
                     properti, paket_foto, studio, fotografer, admin, pelanggan CASCADE;
DROP FUNCTION IF EXISTS fn_batal_booking() CASCADE;

-- ---------------------------------------------------------------------
-- 1. TABEL MASTER
-- ---------------------------------------------------------------------
CREATE TABLE pelanggan (
    id_pelanggan SERIAL       PRIMARY KEY,
    nama         VARCHAR(100) NOT NULL CHECK (length(trim(nama)) > 0),
    no_telepon   VARCHAR(20)  NOT NULL,
    email        VARCHAR(100)
);

CREATE TABLE admin (
    id_admin      SERIAL       PRIMARY KEY,
    nama          VARCHAR(100) NOT NULL,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    no_telepon    VARCHAR(20)
);

CREATE TABLE fotografer (
    id_fotografer SERIAL       PRIMARY KEY,
    nama          VARCHAR(100) NOT NULL,
    no_telepon    VARCHAR(20),
    spesialisasi  VARCHAR(50),
    status_aktif  BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE studio (
    id_studio   SERIAL      PRIMARY KEY,
    nama_studio VARCHAR(50) NOT NULL UNIQUE,
    kapasitas   INT         NOT NULL CHECK (kapasitas > 0)
);

CREATE TABLE paket_foto (
    id_paket             SERIAL       PRIMARY KEY,
    nama_paket           VARCHAR(100) NOT NULL,
    jenis_paket          VARCHAR(20)  NOT NULL
        CHECK (jenis_paket IN ('PREWEDDING','WISUDA','KELUARGA','PRODUK')),
    durasi_jam           INT          NOT NULL CHECK (durasi_jam > 0),
    tarif_dasar          NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (tarif_dasar >= 0),
    biaya_lokasi         NUMERIC(12,2) CHECK (biaya_lokasi >= 0),
    tarif_per_orang      NUMERIC(12,2) CHECK (tarif_per_orang >= 0),
    tarif_per_jam        NUMERIC(12,2) CHECK (tarif_per_jam >= 0),
    biaya_tambahan_orang NUMERIC(12,2) CHECK (biaya_tambahan_orang >= 0),
    tarif_per_item       NUMERIC(12,2) CHECK (tarif_per_item >= 0),
    -- kolom tarif wajib terisi sesuai jenis, dan wajib NULL bila tidak berlaku
    CONSTRAINT ck_tarif_sesuai_jenis CHECK (
        (jenis_paket = 'PREWEDDING' AND biaya_lokasi IS NOT NULL
            AND tarif_per_orang IS NULL AND tarif_per_jam IS NULL
            AND biaya_tambahan_orang IS NULL AND tarif_per_item IS NULL)
     OR (jenis_paket = 'WISUDA' AND tarif_per_orang IS NOT NULL
            AND biaya_lokasi IS NULL AND tarif_per_jam IS NULL
            AND biaya_tambahan_orang IS NULL AND tarif_per_item IS NULL)
     OR (jenis_paket = 'KELUARGA' AND tarif_per_jam IS NOT NULL
            AND biaya_tambahan_orang IS NOT NULL
            AND biaya_lokasi IS NULL AND tarif_per_orang IS NULL
            AND tarif_per_item IS NULL)
     OR (jenis_paket = 'PRODUK' AND tarif_per_item IS NOT NULL
            AND biaya_lokasi IS NULL AND tarif_per_orang IS NULL
            AND tarif_per_jam IS NULL AND biaya_tambahan_orang IS NULL)
    )
);

CREATE TABLE properti (
    id_properti   SERIAL       PRIMARY KEY,
    nama_properti VARCHAR(100) NOT NULL,
    kategori      VARCHAR(20)  NOT NULL CHECK (kategori IN ('BACKDROP','PROPERTI')),
    stok_total    INT          NOT NULL CHECK (stok_total >= 0),
    stok_tersedia INT          NOT NULL,
    CONSTRAINT ck_stok CHECK (stok_tersedia >= 0 AND stok_tersedia <= stok_total)
);

-- ---------------------------------------------------------------------
-- 2. JADWAL (anti-bentrok dijaga langsung oleh database)
-- ---------------------------------------------------------------------
CREATE TABLE jadwal_sesi (
    id_jadwal     SERIAL  PRIMARY KEY,
    id_fotografer INT     NOT NULL REFERENCES fotografer(id_fotografer),
    id_studio     INT     NOT NULL REFERENCES studio(id_studio),
    tanggal       DATE    NOT NULL,
    jam_mulai     TIME    NOT NULL,
    jam_selesai   TIME    NOT NULL,
    aktif         BOOLEAN NOT NULL DEFAULT TRUE,  -- FALSE bila booking dibatalkan
    CONSTRAINT ck_jam CHECK (jam_selesai > jam_mulai),
    -- fotografer tidak boleh dobel pada rentang waktu yang beririsan
    CONSTRAINT ex_bentrok_fotografer EXCLUDE USING gist (
        id_fotografer WITH =,
        tsrange(tanggal + jam_mulai, tanggal + jam_selesai) WITH &&
    ) WHERE (aktif),
    -- ruang studio tidak boleh dobel pada rentang waktu yang beririsan
    CONSTRAINT ex_bentrok_studio EXCLUDE USING gist (
        id_studio WITH =,
        tsrange(tanggal + jam_mulai, tanggal + jam_selesai) WITH &&
    ) WHERE (aktif)
);

-- ---------------------------------------------------------------------
-- 3. TRANSAKSI
-- ---------------------------------------------------------------------
CREATE TABLE booking (
    id_booking     SERIAL PRIMARY KEY,
    id_pelanggan   INT    NOT NULL REFERENCES pelanggan(id_pelanggan),
    id_paket       INT    NOT NULL REFERENCES paket_foto(id_paket),
    id_jadwal      INT    NOT NULL UNIQUE REFERENCES jadwal_sesi(id_jadwal),
    id_admin       INT    NOT NULL REFERENCES admin(id_admin),
    jumlah_orang   INT    NOT NULL DEFAULT 0 CHECK (jumlah_orang >= 0),
    jumlah_item    INT    NOT NULL DEFAULT 0 CHECK (jumlah_item >= 0),
    jam_tambahan   INT    NOT NULL DEFAULT 0 CHECK (jam_tambahan >= 0),
    total_biaya    NUMERIC(12,2) NOT NULL CHECK (total_biaya >= 0),
    nominal_dp     NUMERIC(12,2) NOT NULL DEFAULT 0,
    status         VARCHAR(20)   NOT NULL DEFAULT 'DIPESAN'
        CHECK (status IN ('DIPESAN','DP_DIBAYAR','SESI_BERLANGSUNG',
                          'EDITING','LUNAS','SELESAI','DIBATALKAN')),
    batas_bayar_dp TIMESTAMP,
    dibuat_pada    TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT ck_dp CHECK (nominal_dp >= 0 AND nominal_dp <= total_biaya)
);

CREATE TABLE pemakaian_properti (
    id_booking    INT NOT NULL REFERENCES booking(id_booking),
    id_properti   INT NOT NULL REFERENCES properti(id_properti),
    jumlah        INT NOT NULL CHECK (jumlah > 0),
    waktu_kembali TIMESTAMP,                      -- NULL = belum kembali
    PRIMARY KEY (id_booking, id_properti)
);

CREATE TABLE pembayaran (
    id_pembayaran    SERIAL PRIMARY KEY,
    id_booking       INT    NOT NULL REFERENCES booking(id_booking),
    id_admin         INT    NOT NULL REFERENCES admin(id_admin),   -- admin pencatat
    jenis_pembayaran VARCHAR(10) NOT NULL CHECK (jenis_pembayaran IN ('DP','PELUNASAN')),
    jumlah           NUMERIC(12,2) NOT NULL CHECK (jumlah > 0),
    metode           VARCHAR(20)   NOT NULL
        CHECK (metode IN ('TUNAI','TRANSFER','QRIS','DEBIT')),
    tanggal_bayar    TIMESTAMP     NOT NULL DEFAULT now(),
    status_verifikasi VARCHAR(15)  NOT NULL DEFAULT 'MENUNGGU'
        CHECK (status_verifikasi IN ('MENUNGGU','TERVERIFIKASI','DITOLAK')),
    id_verifikator   INT REFERENCES admin(id_admin),               -- admin yang memverifikasi
    CONSTRAINT ck_verifikator CHECK (status_verifikasi = 'MENUNGGU' OR id_verifikator IS NOT NULL)
);

-- satu booking hanya boleh punya satu DP dan satu PELUNASAN yang masih sah
CREATE UNIQUE INDEX uq_pembayaran_jenis
    ON pembayaran (id_booking, jenis_pembayaran)
    WHERE status_verifikasi <> 'DITOLAK';

-- ---------------------------------------------------------------------
-- 4. INDEKS PENDUKUNG
-- ---------------------------------------------------------------------
CREATE INDEX idx_booking_pelanggan  ON booking (id_pelanggan);
CREATE INDEX idx_booking_status     ON booking (status);
CREATE INDEX idx_jadwal_tanggal     ON jadwal_sesi (tanggal);
CREATE INDEX idx_pembayaran_booking ON pembayaran (id_booking);
CREATE INDEX idx_pembayaran_status  ON pembayaran (status_verifikasi);

-- ---------------------------------------------------------------------
-- 5. TRIGGER: booking dibatalkan -> jadwal dibebaskan
-- ---------------------------------------------------------------------
CREATE FUNCTION fn_batal_booking() RETURNS trigger AS $$
BEGIN
    IF NEW.status = 'DIBATALKAN' AND OLD.status <> 'DIBATALKAN' THEN
        UPDATE jadwal_sesi SET aktif = FALSE WHERE id_jadwal = NEW.id_jadwal;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_batal_booking
AFTER UPDATE OF status ON booking
FOR EACH ROW EXECUTE FUNCTION fn_batal_booking();

-- ---------------------------------------------------------------------
-- 6. VIEW untuk layar Daftar Booking
-- ---------------------------------------------------------------------
CREATE VIEW v_daftar_booking AS
SELECT b.id_booking,
       p.nama           AS pelanggan,
       pk.jenis_paket   AS paket,
       j.tanggal, j.jam_mulai, j.jam_selesai,
       f.nama           AS fotografer,
       s.nama_studio    AS studio,
       b.total_biaya, b.nominal_dp, b.status,
       CASE b.status
            WHEN 'DIPESAN'          THEN 'Menunggu DP'
            WHEN 'DP_DIBAYAR'       THEN 'DP dibayar'
            WHEN 'SESI_BERLANGSUNG' THEN 'Sesi berlangsung'
            WHEN 'EDITING'          THEN 'Editing'
            WHEN 'LUNAS'            THEN 'Lunas'
            WHEN 'SELESAI'          THEN 'Selesai'
            WHEN 'DIBATALKAN'       THEN 'Dibatalkan'
       END AS label_status
FROM booking b
JOIN pelanggan   p  ON p.id_pelanggan = b.id_pelanggan
JOIN paket_foto  pk ON pk.id_paket    = b.id_paket
JOIN jadwal_sesi j  ON j.id_jadwal    = b.id_jadwal
JOIN fotografer  f  ON f.id_fotografer = j.id_fotografer
JOIN studio      s  ON s.id_studio    = j.id_studio;

-- ---------------------------------------------------------------------
-- 7. DATA CONTOH
-- ---------------------------------------------------------------------
-- login: admin / admin123  (diverifikasi di Java lewat:
--   SELECT ... FROM admin WHERE username=? AND password_hash = crypt(?, password_hash) )
INSERT INTO admin (nama, username, password_hash, email, no_telepon) VALUES
 ('Administrator', 'admin', crypt('admin123', gen_salt('bf')), 'admin@studiofoto.local', '081200000001'),
 ('Admin Kedua',   'admin2', crypt('admin123', gen_salt('bf')), 'admin2@studiofoto.local', '081200000002');

INSERT INTO pelanggan (nama, no_telepon, email) VALUES
 ('Rina Putri',  '081311110001', 'rina@mail.com'),
 ('Budi Santoso','081311110002', 'budi@mail.com'),
 ('Ani Kartika', '081311110003', 'ani@mail.com'),
 ('Dika Aditya', '081311110004', 'dika@mail.com');

INSERT INTO fotografer (nama, no_telepon, spesialisasi, status_aktif) VALUES
 ('Fajar Pratama', '081400000001', 'prewedding', TRUE),
 ('Sinta Maharani','081400000002', 'wisuda',     TRUE),
 ('Yusuf Hakim',   '081400000003', 'produk',     TRUE);

INSERT INTO studio (nama_studio, kapasitas) VALUES
 ('Studio A', 10),
 ('Studio B', 20);

INSERT INTO paket_foto (nama_paket, jenis_paket, durasi_jam, tarif_dasar,
                        biaya_lokasi, tarif_per_orang, tarif_per_jam, biaya_tambahan_orang, tarif_per_item) VALUES
 ('Prewedding Outdoor', 'PREWEDDING', 4, 1000000, 500000, NULL,   NULL,   NULL,  NULL),
 ('Wisuda Berkelompok', 'WISUDA',     2,  400000, NULL,   200000, NULL,   NULL,  NULL),
 ('Foto Keluarga',      'KELUARGA',   1,  500000, NULL,   NULL,   150000, 50000, NULL),
 ('Foto Produk UMKM',   'PRODUK',     2,  100000, NULL,   NULL,   NULL,   NULL,  25000);

INSERT INTO properti (nama_properti, kategori, stok_total, stok_tersedia) VALUES
 ('Backdrop Putih', 'BACKDROP', 5, 5),
 ('Backdrop Hitam', 'BACKDROP', 3, 3),
 ('Lampu Ring',     'PROPERTI', 4, 4),
 ('Reflektor',      'PROPERTI', 1, 1);

INSERT INTO jadwal_sesi (id_fotografer, id_studio, tanggal, jam_mulai, jam_selesai) VALUES
 (1, 1, CURRENT_DATE,     '09:00', '13:00'),
 (2, 2, CURRENT_DATE,     '14:00', '16:00'),
 (2, 1, CURRENT_DATE + 1, '10:00', '13:00'),
 (3, 2, CURRENT_DATE - 1, '10:00', '12:00');

-- rumus biaya contoh:
--  BK1 Prewedding = 1.000.000 + 500.000                         = 1.500.000
--  BK2 Wisuda     = 400.000 + 200.000 x 4 orang                 = 1.200.000
--  BK3 Keluarga   = 500.000 + 150.000 x 2 jam + 0 (<= 4 orang)  =   800.000
--  BK4 Produk     = 100.000 + 25.000 x 20 item                  =   600.000
INSERT INTO booking (id_pelanggan, id_paket, id_jadwal, id_admin,
                     jumlah_orang, jumlah_item, jam_tambahan,
                     total_biaya, nominal_dp, status, batas_bayar_dp) VALUES
 (1, 1, 1, 1,  2,  0, 0, 1500000, 750000, 'DIPESAN',    now() + interval '1 day'),
 (2, 2, 2, 1,  4,  0, 0, 1200000, 600000, 'DP_DIBAYAR', NULL),
 (3, 3, 3, 2,  4,  0, 2,  800000, 400000, 'LUNAS',      NULL),
 (4, 4, 4, 2,  0, 20, 0,  600000, 300000, 'SELESAI',    NULL);

INSERT INTO pembayaran (id_booking, id_admin, jenis_pembayaran, jumlah, metode,
                        status_verifikasi, id_verifikator) VALUES
 (2, 1, 'DP',        600000, 'TRANSFER', 'MENUNGGU',      NULL),
 (3, 2, 'DP',        400000, 'TUNAI',    'TERVERIFIKASI', 2),
 (3, 2, 'PELUNASAN', 400000, 'QRIS',     'TERVERIFIKASI', 2),
 (4, 2, 'DP',        300000, 'TUNAI',    'TERVERIFIKASI', 2),
 (4, 2, 'PELUNASAN', 300000, 'TRANSFER', 'TERVERIFIKASI', 2);

INSERT INTO pemakaian_properti (id_booking, id_properti, jumlah, waktu_kembali) VALUES
 (3, 1, 1, now()),
 (4, 2, 1, now());

-- ---------------------------------------------------------------------
-- 8. CEK HASIL
-- ---------------------------------------------------------------------
SELECT id_booking, pelanggan, paket, tanggal, total_biaya, nominal_dp, label_status
FROM v_daftar_booking ORDER BY id_booking;
