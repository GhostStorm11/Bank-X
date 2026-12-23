package dao;

import database.DatabaseConnection;
import model.Hesap;
import model.VadeliHesap;
import model.VadesizHesap;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HesapDAO {

    public List<Hesap> findByKullaniciId(int kullaniciId) {
        List<Hesap> hesaplar = new ArrayList<>();
        String sql = """
                SELECT id, kullanici_id, iban, bakiye, para_birimi, hesap_turu,
                       faiz_orani, vade_suresi, gunluk_cekim_limiti, hesap_donduruldu
                FROM hesaplar
                WHERE kullanici_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, kullaniciId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    hesaplar.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return hesaplar;
    }

    public boolean updateBakiye(int hesapId, double yeniBakiye) {
        String sql = "UPDATE hesaplar SET bakiye = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, yeniBakiye);
            pstmt.setInt(2, hesapId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateGunlukCekimLimiti(int hesapId, double limit) {
        String sql = "UPDATE hesaplar SET gunluk_cekim_limiti = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, limit);
            pstmt.setInt(2, hesapId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateDonduruldu(int hesapId, boolean donduruldu) {
        String sql = "UPDATE hesaplar SET hesap_donduruldu = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, donduruldu ? 1 : 0);
            pstmt.setInt(2, hesapId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean save(Hesap hesap) {
        String sql = """
                INSERT INTO hesaplar
                    (kullanici_id, iban, bakiye, para_birimi, hesap_turu,
                     faiz_orani, vade_suresi, gunluk_cekim_limiti)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            boolean vadeli = hesap instanceof VadeliHesap;
            double faizOrani = vadeli ? ((VadeliHesap) hesap).getFaizOrani() : 0;
            int vadeSuresi = vadeli ? ((VadeliHesap) hesap).getVadeSuresi() : 0;
            double gunlukLimit = hesap instanceof VadesizHesap
                    ? ((VadesizHesap) hesap).getGunlukCekimLimiti()
                    : 0;

            pstmt.setInt(1, hesap.getKullaniciId());
            pstmt.setString(2, hesap.getIban());
            pstmt.setDouble(3, hesap.getBakiye());
            pstmt.setString(4, hesap.getParaBirimi());
            pstmt.setString(5, vadeli ? "VADELI" : "VADESIZ");
            pstmt.setDouble(6, faizOrani);
            pstmt.setInt(7, vadeSuresi);
            pstmt.setDouble(8, gunlukLimit);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Hesap mapRow(ResultSet rs) throws SQLException {
        String tur = rs.getString("hesap_turu");
        Hesap h;
        if ("VADELI".equalsIgnoreCase(tur)) {
            VadeliHesap vadeli = new VadeliHesap();
            vadeli.setFaizOrani(rs.getDouble("faiz_orani"));
            vadeli.setVadeSuresi(rs.getInt("vade_suresi"));
            h = vadeli;
        } else {
            VadesizHesap vadesiz = new VadesizHesap();
            vadesiz.setGunlukCekimLimiti(rs.getDouble("gunluk_cekim_limiti"));
            h = vadesiz;
        }
        h.setId(rs.getInt("id"));
        h.setKullaniciId(rs.getInt("kullanici_id"));
        h.setIban(rs.getString("iban"));
        h.setBakiye(rs.getDouble("bakiye"));
        h.setParaBirimi(rs.getString("para_birimi"));
        h.setDonduruldu(rs.getInt("hesap_donduruldu") == 1);
        return h;
    }
}
