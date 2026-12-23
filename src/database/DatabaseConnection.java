package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:bankx.db";

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS kullanicilar (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    musteri_no TEXT UNIQUE NOT NULL,
                    ad_soyad TEXT NOT NULL,
                    telefon TEXT,
                    email TEXT,
                    sifre TEXT NOT NULL,
                    adres TEXT,
                    tc_kimlik_no TEXT,
                    kayit_tarihi TEXT,
                    musteri_tipi TEXT NOT NULL DEFAULT 'BİREYSEL'
                );
                """);

            ensureUserColumns(conn);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS hesaplar (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    kullanici_id INTEGER NOT NULL,
                    iban TEXT UNIQUE NOT NULL,
                    bakiye REAL NOT NULL DEFAULT 0,
                    para_birimi TEXT NOT NULL DEFAULT 'TRY',
                    hesap_turu TEXT NOT NULL DEFAULT 'VADESIZ',
                    faiz_orani REAL NOT NULL DEFAULT 0,
                    vade_suresi INTEGER NOT NULL DEFAULT 0,
                    gunluk_cekim_limiti REAL NOT NULL DEFAULT 5000,
                    hesap_donduruldu INTEGER NOT NULL DEFAULT 0,
                    FOREIGN KEY (kullanici_id) REFERENCES kullanicilar(id)
                );
                """);

            ensureAccountColumns(conn);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS kartlar (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    kullanici_id INTEGER NOT NULL,
                    hesap_id INTEGER,
                    kart_no TEXT NOT NULL,
                    kart_adi TEXT,
                    skt TEXT,
                    cvv TEXT,
                    limit_tutar REAL DEFAULT 0,
                    aktif INTEGER NOT NULL DEFAULT 1,
                    internet_alisveris INTEGER NOT NULL DEFAULT 0,
                    yurtdisi_odeme INTEGER NOT NULL DEFAULT 0,
                    temassiz_odeme INTEGER NOT NULL DEFAULT 0,
                    gunluk_alisveris_limiti REAL NOT NULL DEFAULT 0,
                    kart_sifresi TEXT,
                    FOREIGN KEY (kullanici_id) REFERENCES kullanicilar(id),
                    FOREIGN KEY (hesap_id) REFERENCES hesaplar(id)
                );
                """);

            ensureKartColumns(conn);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS islemler (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    kullanici_id INTEGER NOT NULL,
                    hesap_id INTEGER,
                    tur TEXT NOT NULL,
                    tutar REAL NOT NULL,
                    aciklama TEXT,
                    tarih TEXT NOT NULL,
                    FOREIGN KEY (kullanici_id) REFERENCES kullanicilar(id),
                    FOREIGN KEY (hesap_id) REFERENCES hesaplar(id)
                );
                """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS transferler (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    kullanici_id INTEGER NOT NULL,
                    gonderen_hesap_id INTEGER,
                    gonderen_iban TEXT NOT NULL,
                    alici_iban TEXT NOT NULL,
                    alici_ad_soyad TEXT,
                    tutar REAL NOT NULL,
                    aciklama TEXT,
                    tarih TEXT NOT NULL,
                    FOREIGN KEY (kullanici_id) REFERENCES kullanicilar(id)
                );
                """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS yatirimlar (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    kullanici_id INTEGER NOT NULL,
                    yatirim_turu TEXT NOT NULL DEFAULT 'GENEL',
                    varlik_adi TEXT NOT NULL,
                    miktar REAL NOT NULL,
                    alis_fiyati REAL NOT NULL,
                    guncel_fiyat REAL NOT NULL DEFAULT 0,
                    FOREIGN KEY (kullanici_id) REFERENCES kullanicilar(id)
                );
                """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS kayitli_alicilar (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    kullanici_id INTEGER NOT NULL,
                    ad_soyad TEXT NOT NULL,
                    iban TEXT NOT NULL,
                    kayit_adi TEXT,
                    FOREIGN KEY (kullanici_id) REFERENCES kullanicilar(id)
                );
                """);

            seedSampleData(conn);
            ensureSampleRecipients(conn);
            backfillTransferRecipientNames(conn);
            shortenSampleCustomerNo(conn);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void ensureKartColumns(Connection conn) throws SQLException {
        String[] columns = {
                "internet_alisveris INTEGER NOT NULL DEFAULT 0",
                "yurtdisi_odeme INTEGER NOT NULL DEFAULT 0",
                "temassiz_odeme INTEGER NOT NULL DEFAULT 0",
                "gunluk_alisveris_limiti REAL NOT NULL DEFAULT 0",
                "kart_sifresi TEXT"
        };
        for (String column : columns) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE kartlar ADD COLUMN " + column);
            } catch (SQLException ignored) {
                // Kolon mevcutsa SQLite hata verir; bu durumda devam edilir.
            }
        }
    }

    private static void ensureAccountColumns(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            try {
                stmt.execute("ALTER TABLE hesaplar ADD COLUMN hesap_donduruldu INTEGER NOT NULL DEFAULT 0");
            } catch (SQLException ignored) {
                // Kolon mevcutsa devam edilir.
            }
        }
    }

    private static void ensureUserColumns(Connection conn) throws SQLException {
        String[] columns = {
                "tc_kimlik_no TEXT",
                "kayit_tarihi TEXT",
                "musteri_tipi TEXT NOT NULL DEFAULT 'BİREYSEL'"
        };
        for (String column : columns) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE kullanicilar ADD COLUMN " + column);
            } catch (SQLException ignored) {
                // Kolon mevcutsa devam edilir.
            }
        }
    }

    private static void seedSampleData(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM kullanicilar")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        try (Statement stmt = conn.createStatement()) {
            stmt.execute("""
                INSERT INTO kullanicilar
                    (musteri_no, ad_soyad, telefon, email, sifre, adres,
                     tc_kimlik_no, kayit_tarihi, musteri_tipi)
                VALUES
                    ('1', 'Deniz Kaya', '0555 111 22 33',
                     'deniz@bankx.com', '1234', 'Manisa / Yunusemre',
                     '11111111111', '22.12.2026', 'BİREYSEL');
                """);

            stmt.execute("""
                INSERT INTO hesaplar (kullanici_id, iban, bakiye, para_birimi, hesap_turu)
                VALUES
                    (1, 'TR100001000100010001000001', 25450.75, 'TRY', 'VADESIZ'),
                    (1, 'TR100001000100010001000002', 1200.00, 'USD', 'VADESIZ');
                """);

            stmt.execute("""
                INSERT INTO kartlar (kullanici_id, hesap_id, kart_no, kart_adi, limit_tutar, aktif)
                VALUES (1, 1, '4543 **** **** 1234', 'Bank-X Platinum', 50000.00, 1);
                """);

            stmt.execute("""
                INSERT INTO islemler (kullanici_id, hesap_id, tur, tutar, aciklama, tarih)
                VALUES
                    (1, 1, 'GELEN', 15000.00, 'Burs / Maaş Ödemesi', '2026-12-20 10:15'),
                    (1, 1, 'GIDEN', 450.50, 'Market Alışverişi', '2026-12-21 18:40');
                """);

            stmt.execute("""
                INSERT INTO transferler (kullanici_id, gonderen_iban, alici_iban, alici_ad_soyad, tutar, aciklama, tarih)
                VALUES (1, 'TR100001000100010001000001', 'TR990002000200020002000099', 'Ahmet Yılmaz', 750.00, 'Kira Payı', '2026-12-21 14:20');
                """);
        }
    }

    private static void ensureSampleRecipients(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM kayitli_alicilar")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        try (Statement stmt = conn.createStatement()) {
            stmt.execute("""
                INSERT INTO kayitli_alicilar (kullanici_id, ad_soyad, iban, kayit_adi)
                VALUES
                    (1, 'Ahmet Yılmaz', 'TR990002000200020002000099', 'Ev Sahibi'),
                    (1, 'Ayşe Demir', 'TR540003000300030003000012', 'Kardeşim'),
                    (1, 'Mehmet Kaya', 'TR780004000400040004000045', 'İş Ortağı');
                """);
        }
    }

    private static void backfillTransferRecipientNames(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("""
                UPDATE transferler
                SET alici_ad_soyad = COALESCE(
                    (SELECT k.ad_soyad FROM kayitli_alicilar k WHERE k.iban = transferler.alici_iban LIMIT 1),
                    'Kayıtlı Alıcı'
                )
                WHERE alici_ad_soyad IS NULL OR TRIM(alici_ad_soyad) = '';
                """);
        }
    }

    private static void shortenSampleCustomerNo(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("""
                UPDATE kullanicilar
                SET musteri_no = '1'
                WHERE musteri_no IN ('10001', '11')
                  AND NOT EXISTS (SELECT 1 FROM kullanicilar WHERE musteri_no = '1');
                """);
        }
    }
}
