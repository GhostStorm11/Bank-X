package model;

public class KayitliAlici {
    private int id;
    private int kullaniciId;
    private String adSoyad;
    private String iban;
    private String kayitAdi;

    public KayitliAlici() {
    }

    public KayitliAlici(String adSoyad, String iban, int id, String kayitAdi, int kullaniciId) {
        this.adSoyad = adSoyad;
        this.iban = iban;
        this.id = id;
        this.kayitAdi = kayitAdi;
        this.kullaniciId = kullaniciId;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public void setAdSoyad(String adSoyad) {
        this.adSoyad = adSoyad;
    }

    public String getIban() {
        return iban;
    }

    public void setIban(String iban) {
        this.iban = iban;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKayitAdi() {
        return kayitAdi;
    }

    public void setKayitAdi(String kayitAdi) {
        this.kayitAdi = kayitAdi;
    }

    public int getKullaniciId() {
        return kullaniciId;
    }

    public void setKullaniciId(int kullaniciId) {
        this.kullaniciId = kullaniciId;
    }
}
