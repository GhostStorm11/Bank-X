package dao;

import database.DatabaseConnection;
import model.KayitliAlici;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KayitliAliciDAO {

    public List<KayitliAlici> findByKullaniciId(int kullaniciId) {
        List<KayitliAlici> alicilar = new ArrayList<>();
        String sql = """
                SELECT id, kullanici_id, ad_soyad, iban, kayit_adi
                FROM kayitli_alicilar
                WHERE kullanici_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, kullaniciId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    KayitliAlici a = new KayitliAlici();
                    a.setId(rs.getInt("id"));
                    a.setKullaniciId(rs.getInt("kullanici_id"));
                    a.setAdSoyad(rs.getString("ad_soyad"));
                    a.setIban(rs.getString("iban"));
                    a.setKayitAdi(rs.getString("kayit_adi"));
                    alicilar.add(a);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return alicilar;
    }

    public boolean save(KayitliAlici alici) {
        String sql = """
                INSERT INTO kayitli_alicilar (kullanici_id, ad_soyad, iban, kayit_adi)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, alici.getKullaniciId());
            pstmt.setString(2, alici.getAdSoyad());
            pstmt.setString(3, alici.getIban());
            pstmt.setString(4, alici.getKayitAdi());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteById(int id) {
        String sql = "DELETE FROM kayitli_alicilar WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}