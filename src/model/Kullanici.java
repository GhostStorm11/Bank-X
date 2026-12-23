package model;

public class Kullanici {
    private int id;
    private String adSoyad;
    private String musteriNo;
    private String sifre;
    private String telefon;
    private String email;
    private String adres;
    private String tcKimlikNo;
    private String kayitTarihi;
    private String musteriTipi;

    public Kullanici() {
    }

    public Kullanici(int id, String adSoyad, String musteriNo, String sifre, String telefon, String email, String adres) {
        this.id = id;
        this.adSoyad = adSoyad;
        this.musteriNo = musteriNo;
        this.sifre = sifre;
        this.telefon = telefon;
        this.email = email;
        this.adres = adres;
    }

    public Kullanici(String adres, String adSoyad, String email, String musteriNo, String sifre, String telefon) {
        this.adres = adres;
        this.adSoyad = adSoyad;
        this.email = email;
        this.musteriNo = musteriNo;
        this.sifre = sifre;
        this.telefon = telefon;
    }

    public String getAdres() {
        return adres;
    }

    public void setAdres(String adres) {
        this.adres = adres;
    }

    public String getTcKimlikNo() { return tcKimlikNo; }
    public void setTcKimlikNo(String tcKimlikNo) { this.tcKimlikNo = tcKimlikNo; }
    public String getKayitTarihi() { return kayitTarihi; }
    public void setKayitTarihi(String kayitTarihi) { this.kayitTarihi = kayitTarihi; }
    public String getMusteriTipi() { return musteriTipi; }
    public void setMusteriTipi(String musteriTipi) { this.musteriTipi = musteriTipi; }

    public String getAdSoyad() {
        return adSoyad;
    }

    public void setAdSoyad(String adSoyad) {
        this.adSoyad = adSoyad;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMusteriNo() {
        return musteriNo;
    }

    public void setMusteriNo(String musteriNo) {
        this.musteriNo = musteriNo;
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        this.sifre = sifre;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }
}
