package model;
import java.time.LocalDateTime;

public class Transfer {
    private int id;
    private int kullaniciId;
    private int gonderenHesapId;
    private String gonderenIban;
    private String aliciIban;
    private String aliciAdSoyad;
    private String aciklama;
    private double tutar;
    private LocalDateTime tarih;

    public Transfer() {
    }

    public Transfer(String aciklama, String aliciAdSoyad, String aliciIban, int gonderenHesapId, int id, int kullaniciId, LocalDateTime tarih, double tutar) {
        this.aciklama = aciklama;
        this.aliciAdSoyad = aliciAdSoyad;
        this.aliciIban = aliciIban;
        this.gonderenHesapId = gonderenHesapId;
        this.id = id;
        this.kullaniciId = kullaniciId;
        this.tarih = tarih;
        this.tutar = tutar;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public String getAliciAdSoyad() {
        return aliciAdSoyad;
    }

    public void setAliciAdSoyad(String aliciAdSoyad) {
        this.aliciAdSoyad = aliciAdSoyad;
    }

    public String getAliciIban() {
        return aliciIban;
    }

    public void setAliciIban(String aliciIban) {
        this.aliciIban = aliciIban;
    }

    public int getGonderenHesapId() {
        return gonderenHesapId;
    }

    public void setGonderenHesapId(int gonderenHesapId) {
        this.gonderenHesapId = gonderenHesapId;
    }

    public String getGonderenIban() {
        return gonderenIban;
    }

    public void setGonderenIban(String gonderenIban) {
        this.gonderenIban = gonderenIban;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getKullaniciId() {
        return kullaniciId;
    }

    public void setKullaniciId(int kullaniciId) {
        this.kullaniciId = kullaniciId;
    }

    public LocalDateTime getTarih() {
        return tarih;
    }

    public void setTarih(LocalDateTime tarih) {
        this.tarih = tarih;
    }

    public double getTutar() {
        return tutar;
    }

    public void setTutar(double tutar) {
        this.tutar = tutar;
    }
}
