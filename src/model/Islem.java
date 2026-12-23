package model;
import java.time.LocalDateTime;
public class Islem {
    private int id;
    private int kullaniciId;
    private int hesapId;
    private String islemTuru;
    private String aciklama;
    private double tutar;
    private LocalDateTime tarih;

    public Islem() {
    }

     public Islem (int id, int kullaniciId, int hesapId, String aciklama, String islemTuru, double tutar){
         this.id = id;
         this.kullaniciId = kullaniciId;
         this.hesapId = hesapId;
         this.islemTuru = islemTuru;
         this.aciklama = aciklama;
         this.tutar= tutar;
         this.tarih = LocalDateTime.now();
     }
    public int getId(){return id;}
    public void setId(int id){this.id = id;}
    public int getKullaniciId(){return kullaniciId;}
    public void setKullaniciId(int kullaniciId){this.kullaniciId = kullaniciId;}
    public int getHesapId(){return hesapId;}
    public void setHesapId(int hesapId){this.hesapId = hesapId;}
    public String getAciklama(){return aciklama;}
    public void setAciklama(String aciklama){this.aciklama = aciklama;}
    public String getIslemTuru(){return islemTuru;}
    public void setIslemTuru(String islemTuru){this.islemTuru = islemTuru;}
    public double getTutar(){return tutar;}
    public void setTutar(double tutar){this.tutar = tutar;}
    public LocalDateTime getTarih() {return tarih;}
    public void setTarih(LocalDateTime tarih) {this.tarih = tarih;}

    public class Makbuz{
         private String bankaAdi;
         public Makbuz(String bankaAdi){
             this.bankaAdi = bankaAdi;
         }
         public String dekontOlustur(){
             return"=== " + bankaAdi + "DEKONT ===\n"
                  + "IslemNo: " + id + "\n"
                  + "HesapNo: " + hesapId + "\n"
                  + "Tür: " + islemTuru + "\n"
                     + "Tutar: " + tutar + "Tl\n"
                     + "Açıklama: " + aciklama + "\n"
                     + "Tarih: " + tarih + "\n";
         }
    }
}
