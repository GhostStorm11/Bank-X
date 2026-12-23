package model;

public class Kart {
    private int id;
    private int kullaniciId;
    private int hesapId;
    private String kartNo;
    private String kartTuru;
    private String skt;
    private String cvv;
    private double limit;
    private boolean aktif;
    private boolean internetAlisveris;
    private boolean yurtdisiOdeme;
    private boolean temassizOdeme;
    private double gunlukAlisverisLimiti;
    private String kartSifresi;

    public Kart() {
    }

    public Kart(boolean aktif, String cvv, int hesapId, int id, String kartNo, String kartTuru, int kullaniciId, double limit, String skt) {
        this.aktif = aktif;
        this.cvv = cvv;
        this.hesapId = hesapId;
        this.id = id;
        this.kartNo = kartNo;
        this.kartTuru = kartTuru;
        this.kullaniciId = kullaniciId;
        this.limit = limit;
        this.skt = skt;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public boolean isInternetAlisveris() { return internetAlisveris; }
    public void setInternetAlisveris(boolean value) { this.internetAlisveris = value; }
    public boolean isYurtdisiOdeme() { return yurtdisiOdeme; }
    public void setYurtdisiOdeme(boolean value) { this.yurtdisiOdeme = value; }
    public boolean isTemassizOdeme() { return temassizOdeme; }
    public void setTemassizOdeme(boolean value) { this.temassizOdeme = value; }
    public double getGunlukAlisverisLimiti() { return gunlukAlisverisLimiti; }
    public void setGunlukAlisverisLimiti(double value) { this.gunlukAlisverisLimiti = value; }
    public String getKartSifresi() { return kartSifresi; }
    public void setKartSifresi(String value) { this.kartSifresi = value; }

    public String getCvv() {
        return cvv;
    }

    public void setCvv(String cvv) {
        this.cvv = cvv;
    }

    public int getHesapId() {
        return hesapId;
    }

    public void setHesapId(int hesapId) {
        this.hesapId = hesapId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKartNo() {
        return kartNo;
    }

    public void setKartNo(String kartNo) {
        this.kartNo = kartNo;
    }

    public String getKartTuru() {
        return kartTuru;
    }

    public void setKartTuru(String kartTuru) {
        this.kartTuru = kartTuru;
    }

    public int getKullaniciId() {
        return kullaniciId;
    }

    public void setKullaniciId(int kullaniciId) {
        this.kullaniciId = kullaniciId;
    }

    public double getLimit() {
        return limit;
    }

    public void setLimit(double limit) {
        this.limit = limit;
    }

    public String getSkt() {
        return skt;
    }

    public void setSkt(String skt) {
        this.skt = skt;
    }
}
