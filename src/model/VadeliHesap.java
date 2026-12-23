package model;

public class VadeliHesap extends Hesap {
    private double faizOrani;
    private int vadeSuresi;
    public VadeliHesap() {
    }
    public VadeliHesap(double bakiye, String iban, int id, int kullaniciId, String paraBirimi, double faizOrani, int vadeSuresi){
        super(bakiye, iban, id, kullaniciId, paraBirimi);
        this.faizOrani = faizOrani;
        this.vadeSuresi = vadeSuresi;
    }
    @Override
    public double transferUcreti(double tutar){return tutar * 0.01;}
    public double getFaizOrani(){return faizOrani;}
    public void setFaizOrani(double faizOrani){this.faizOrani = faizOrani;}

    public int getVadeSuresi(){return vadeSuresi;}
    public void setVadeSuresi(int vadeSuresi){this.vadeSuresi = vadeSuresi;}
}







