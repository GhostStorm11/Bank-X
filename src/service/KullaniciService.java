package service;
import dao.KullaniciDAO;
import model.Kullanici;

public class KullaniciService {
    private final KullaniciDAO kullaniciDAO;

    public KullaniciService() {
        this.kullaniciDAO = new KullaniciDAO();
    }

    public boolean kullaniciEkle(Kullanici kullanici) {
        return kullanici != null && kullaniciDAO.save(kullanici);
    }

    public Kullanici girisYap(String musteriNo, String sifre){
        if (musteriNo == null || sifre == null ||
                musteriNo.isBlank() || sifre.isBlank()) {
            return null;
        }
        return kullaniciDAO.findByMusteriNoAndSifre(musteriNo, sifre);
    }

    public boolean sifreGuncelle(Kullanici kullanici, String mevcutSifre,
                                 String yeniSifre, String yeniSifreTekrar) {
        if (kullanici == null || mevcutSifre == null || yeniSifre == null ||
                yeniSifreTekrar == null ||
                !kullanici.getSifre().equals(mevcutSifre) ||
                yeniSifre.isBlank() || !yeniSifre.equals(yeniSifreTekrar)) {
            return false;
        }

        boolean updated = kullaniciDAO.updateSifre(kullanici.getId(), yeniSifre);
        if (updated) {
            kullanici.setSifre(yeniSifre);
        }
        return updated;
    }

    public boolean kisiselBilgileriGuncelle(Kullanici kullanici, String adSoyad,
                                            String telefon, String email, String adres) {
        if (kullanici == null || adSoyad == null || adSoyad.isBlank()) {
            return false;
        }

        boolean updated = kullaniciDAO.updateKisiselBilgiler(
                kullanici.getId(), adSoyad, telefon, email, adres);
        if (updated) {
            kullanici.setAdSoyad(adSoyad);
            kullanici.setTelefon(telefon);
            kullanici.setEmail(email);
            kullanici.setAdres(adres);
        }
        return updated;
    }
}
