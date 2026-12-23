package model;

public class VadesizHesap extends Hesap {
    private double gunlukCekimLimiti;

    public VadesizHesap() {
    }

    public VadesizHesap(double bakiye, String iban, int id, int kullaniciId, String paraBirimi, double gunlukCekimLimiti)
    {
        super(bakiye, iban, id, kullaniciId, paraBirimi);
        this.gunlukCekimLimiti =gunlukCekimLimiti;
     }
     @Override
    public double transferUcreti(double tutar) {return 5.0;}

    public double getGunlukCekimLimiti(){return gunlukCekimLimiti;}
    public void setGunlukCekimLimiti(double gunlukCekimLimiti){this.gunlukCekimLimiti = gunlukCekimLimiti;}
}
