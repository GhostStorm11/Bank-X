package model;

public abstract class Hesap {
   private int kullaniciId;
   private int id;
   private String iban;
   private double bakiye;
   private String paraBirimi;
   private boolean donduruldu;

    public Hesap() {
    }

    public Hesap(double bakiye, String iban, int id, int kullaniciId, String paraBirimi) {
        this.bakiye = bakiye;
        this.iban = iban;
        this.id = id;
        this.kullaniciId = kullaniciId;
        this.paraBirimi = paraBirimi;
    }

    public abstract double transferUcreti(double tutar);

    public double getBakiye() {
        return bakiye;
    }

    public void setBakiye(double bakiye) {
        this.bakiye = bakiye;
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

    public int getKullaniciId() {
        return kullaniciId;
    }

    public void setKullaniciId(int kullaniciId) {
        this.kullaniciId = kullaniciId;
    }

    public String getParaBirimi() {
        return paraBirimi;
    }

    public void setParaBirimi(String paraBirimi) {
        this.paraBirimi = paraBirimi;
    }

    public boolean isDonduruldu() { return donduruldu; }
    public void setDonduruldu(boolean donduruldu) { this.donduruldu = donduruldu; }
}
