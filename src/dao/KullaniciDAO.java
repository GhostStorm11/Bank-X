package dao;

import database.DatabaseConnection;
import model.Kullanici;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class KullaniciDAO {

    public Kullanici findByMusteriNoAndSifre(String musteriNo, String sifre) {
        String sql = """
                SELECT id, musteri_no, ad_soyad, telefon, email, sifre, adres,
                       tc_kimlik_no, kayit_tarihi, musteri_tipi
                FROM kullanicilar
                WHERE musteri_no = ? AND sifre = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, musteriNo);
            pstmt.setString(2, sifre);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean save(Kullanici kullanici) {
        String sql = """
                INSERT INTO kullanicilar (musteri_no, ad_soyad, telefon, email, sifre, adres)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, kullanici.getMusteriNo());
            pstmt.setString(2, kullanici.getAdSoyad());
            pstmt.setString(3, kullanici.getTelefon());
            pstmt.setString(4, kullanici.getEmail());
            pstmt.setString(5, kullanici.getSifre());
            pstmt.setString(6, kullanici.getAdres());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateSifre(int kullaniciId, String yeniSifre) {
        String sql = "UPDATE kullanicilar SET sifre = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, yeniSifre);
            pstmt.setInt(2, kullaniciId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateKisiselBilgiler(int kullaniciId, String adSoyad,
                                         String telefon, String email, String adres) {
        String sql = """
                UPDATE kullanicilar
                SET ad_soyad = ?, telefon = ?, email = ?, adres = ?
                WHERE id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, adSoyad);
            pstmt.setString(2, telefon);
            pstmt.setString(3, email);
            pstmt.setString(4, adres);
            pstmt.setInt(5, kullaniciId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Kullanici mapRow(ResultSet rs) throws SQLException {
        Kullanici k = new Kullanici();
        k.setId(rs.getInt("id"));
        k.setMusteriNo(rs.getString("musteri_no"));
        k.setAdSoyad(rs.getString("ad_soyad"));
        k.setTelefon(rs.getString("telefon"));
        k.setEmail(rs.getString("email"));
        k.setSifre(rs.getString("sifre"));
        k.setAdres(rs.getString("adres"));
        k.setTcKimlikNo(rs.getString("tc_kimlik_no"));
        k.setKayitTarihi(rs.getString("kayit_tarihi"));
        k.setMusteriTipi(rs.getString("musteri_tipi"));
        return k;
    }
}
