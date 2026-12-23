package dao;

import database.DatabaseConnection;
import model.Yatirim;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class YatirimDAO {

    public List<Yatirim> findByKullaniciId(int kullaniciId) {
        List<Yatirim> yatirimlar = new ArrayList<>();
        String sql = """
                SELECT id, kullanici_id, yatirim_turu, varlik_adi, miktar, alis_fiyati, guncel_fiyat
                FROM yatirimlar
                WHERE kullanici_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, kullaniciId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Yatirim y = new Yatirim();
                    y.setId(rs.getInt("id"));
                    y.setKullaniciId(rs.getInt("kullanici_id"));
                    y.setYatirimTuru(rs.getString("yatirim_turu"));
                    y.setSembol(rs.getString("varlik_adi"));
                    y.setMiktar(rs.getDouble("miktar"));
                    y.setAlisFiyati(rs.getDouble("alis_fiyati"));
                    y.setGuncelFiyat(rs.getDouble("guncel_fiyat"));
                    yatirimlar.add(y);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return yatirimlar;
    }

    public boolean save(Yatirim yatirim) {
        String sql = """
                INSERT INTO yatirimlar (kullanici_id, yatirim_turu, varlik_adi, miktar, alis_fiyati, guncel_fiyat)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, yatirim.getKullaniciId());
            pstmt.setString(2, yatirim.getYatirimTuru() != null ? yatirim.getYatirimTuru() : "GENEL");
            pstmt.setString(3, yatirim.getSembol());
            pstmt.setDouble(4, yatirim.getMiktar());
            pstmt.setDouble(5, yatirim.getAlisFiyati());
            pstmt.setDouble(6, yatirim.getGuncelFiyat());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateMiktar(int yatirimId, double yeniMiktar) {
        String sql = "UPDATE yatirimlar SET miktar = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, yeniMiktar);
            pstmt.setInt(2, yatirimId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteById(int yatirimId) {
        String sql = "DELETE FROM yatirimlar WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, yatirimId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
