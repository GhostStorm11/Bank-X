package model;

public class Yatirim {
    private int id;
    private int kullaniciId;
    private String yatirimTuru;
    private String sembol;
    private double miktar;
    private double alisFiyati;
    private double guncelFiyat;

    public Yatirim() {
    }

    public Yatirim(double alisFiyati, double guncelFiyat, int id, int kullaniciId, double miktar, String sembol, String yatirimTuru) {
        this.alisFiyati = alisFiyati;
        this.guncelFiyat = guncelFiyat;
        this.id = id;
        this.kullaniciId = kullaniciId;
        this.miktar = miktar;
        this.sembol = sembol;
        this.yatirimTuru = yatirimTuru;
    }

    public double getAlisFiyati() {
        return alisFiyati;
    }

    public void setAlisFiyati(double alisFiyati) {
        this.alisFiyati = alisFiyati;
    }

    public double getGuncelFiyat() {
        return guncelFiyat;
    }

    public void setGuncelFiyat(double guncelFiyat) {
        this.guncelFiyat = guncelFiyat;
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

    public double getMiktar() {
        return miktar;
    }

    public void setMiktar(double miktar) {
        this.miktar = miktar;
    }

    public String getSembol() {
        return sembol;
    }

    public void setSembol(String sembol) {
        this.sembol = sembol;
    }

    public String getYatirimTuru() {
        return yatirimTuru;
    }

    public void setYatirimTuru(String yatirimTuru) {
        this.yatirimTuru = yatirimTuru;
    }
}
