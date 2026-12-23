package dao;

import database.DatabaseConnection;
import model.Islem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class IslemDAO {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public List<Islem> findByKullaniciId(int kullaniciId) {
        List<Islem> islemler = new ArrayList<>();
        String sql = """
                SELECT id, kullanici_id, hesap_id, tur, tutar, aciklama, tarih
                FROM islemler
                WHERE kullanici_id = ?
                ORDER BY id DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, kullaniciId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    islemler.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return islemler;
    }

    public boolean save(Islem islem) {
        String sql = """
                INSERT INTO islemler (kullanici_id, hesap_id, tur, tutar, aciklama, tarih)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, islem.getKullaniciId());
            pstmt.setInt(2, islem.getHesapId());
            pstmt.setString(3, islem.getIslemTuru());
            pstmt.setDouble(4, islem.getTutar());
            pstmt.setString(5, islem.getAciklama());
            LocalDateTime tarih = islem.getTarih() != null ? islem.getTarih() : LocalDateTime.now();
            pstmt.setString(6, tarih.format(FORMATTER));
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Islem mapRow(ResultSet rs) throws SQLException {
        Islem i = new Islem();
        i.setId(rs.getInt("id"));
        i.setKullaniciId(rs.getInt("kullanici_id"));
        i.setHesapId(rs.getInt("hesap_id"));
        i.setIslemTuru(rs.getString("tur"));
        i.setTutar(rs.getDouble("tutar"));
        i.setAciklama(rs.getString("aciklama"));
        i.setTarih(parseTarih(rs.getString("tarih")));
        return i;
    }

    private LocalDateTime parseTarih(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value, FORMATTER);
        } catch (DateTimeParseException e) {
            return LocalDateTime.parse(value);
        }
    }
}