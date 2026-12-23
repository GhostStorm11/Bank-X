package dao;

import database.DatabaseConnection;
import model.Kart;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KartDAO {

    public List<Kart> findByKullaniciId(int kullaniciId) {
        List<Kart> kartlar = new ArrayList<>();
        String sql = """
                SELECT id, kullanici_id, hesap_id, kart_no, kart_adi, skt, cvv,
                       limit_tutar, aktif, internet_alisveris, yurtdisi_odeme,
                       temassiz_odeme, gunluk_alisveris_limiti, kart_sifresi
                FROM kartlar
                WHERE kullanici_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, kullaniciId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    kartlar.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return kartlar;
    }

    public boolean save(Kart kart) {
        String sql = """
                INSERT INTO kartlar (kullanici_id, hesap_id, kart_no, kart_adi, skt, cvv, limit_tutar, aktif)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, kart.getKullaniciId());
            pstmt.setInt(2, kart.getHesapId());
            pstmt.setString(3, kart.getKartNo());
            pstmt.setString(4, kart.getKartTuru());
            pstmt.setString(5, kart.getSkt());
            pstmt.setString(6, kart.getCvv());
            pstmt.setDouble(7, kart.getLimit());
            pstmt.setInt(8, kart.isAktif() ? 1 : 0);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateFeature(int kartId, String feature, boolean enabled) {
        if (!feature.equals("internet_alisveris") &&
                !feature.equals("yurtdisi_odeme") &&
                !feature.equals("temassiz_odeme")) {
            return false;
        }
        String sql = "UPDATE kartlar SET " + feature + " = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, enabled ? 1 : 0);
            pstmt.setInt(2, kartId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateGunlukAlisverisLimiti(int kartId, double limit) {
        String sql = "UPDATE kartlar SET gunluk_alisveris_limiti = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, limit);
            pstmt.setInt(2, kartId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateKartSifresi(int kartId, String yeniSifre) {
        String sql = "UPDATE kartlar SET kart_sifresi = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, yeniSifre);
            pstmt.setInt(2, kartId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Kart mapRow(ResultSet rs) throws SQLException {
        Kart k = new Kart();
        k.setId(rs.getInt("id"));
        k.setKullaniciId(rs.getInt("kullanici_id"));
        k.setHesapId(rs.getInt("hesap_id"));
        k.setKartNo(rs.getString("kart_no"));
        k.setKartTuru(rs.getString("kart_adi"));
        k.setSkt(rs.getString("skt"));
        k.setCvv(rs.getString("cvv"));
        k.setLimit(rs.getDouble("limit_tutar"));
        k.setAktif(rs.getInt("aktif") == 1);
        k.setInternetAlisveris(rs.getInt("internet_alisveris") == 1);
        k.setYurtdisiOdeme(rs.getInt("yurtdisi_odeme") == 1);
        k.setTemassizOdeme(rs.getInt("temassiz_odeme") == 1);
        k.setGunlukAlisverisLimiti(rs.getDouble("gunluk_alisveris_limiti"));
        k.setKartSifresi(rs.getString("kart_sifresi"));
        return k;
    }
}
