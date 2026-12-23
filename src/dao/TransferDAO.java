package dao;

import database.DatabaseConnection;
import model.Transfer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class TransferDAO {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public boolean save(Transfer transfer) {
        String sql = """
                INSERT INTO transferler (kullanici_id, gonderen_hesap_id, gonderen_iban, alici_iban, alici_ad_soyad, tutar, aciklama, tarih)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, transfer.getKullaniciId());
            pstmt.setInt(2, transfer.getGonderenHesapId());
            pstmt.setString(3, transfer.getGonderenIban() != null ? transfer.getGonderenIban() : "");
            pstmt.setString(4, transfer.getAliciIban());
            pstmt.setString(5, transfer.getAliciAdSoyad());
            pstmt.setDouble(6, transfer.getTutar());
            pstmt.setString(7, transfer.getAciklama());
            LocalDateTime tarih = transfer.getTarih() != null ? transfer.getTarih() : LocalDateTime.now();
            pstmt.setString(8, tarih.format(FORMATTER));
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Transfer> findByKullaniciId(int kullaniciId) {
        List<Transfer> transferler = new ArrayList<>();
        String sql = """
                SELECT id, kullanici_id, gonderen_hesap_id, gonderen_iban, alici_iban, alici_ad_soyad, tutar, aciklama, tarih
                FROM transferler
                WHERE kullanici_id = ?
                ORDER BY id DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, kullaniciId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Transfer t = new Transfer();
                    t.setId(rs.getInt("id"));
                    t.setKullaniciId(rs.getInt("kullanici_id"));
                    t.setGonderenHesapId(rs.getInt("gonderen_hesap_id"));
                    t.setGonderenIban(rs.getString("gonderen_iban"));
                    t.setAliciIban(rs.getString("alici_iban"));
                    t.setAliciAdSoyad(rs.getString("alici_ad_soyad"));
                    t.setTutar(rs.getDouble("tutar"));
                    t.setAciklama(rs.getString("aciklama"));
                    t.setTarih(parseTarih(rs.getString("tarih")));
                    transferler.add(t);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transferler;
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