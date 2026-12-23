package service;

import dao.KayitliAliciDAO;
import model.KayitliAlici;

import java.util.List;

public class KayitliAliciService {
    private final KayitliAliciDAO kayitliAliciDAO;

    public KayitliAliciService() {
        this.kayitliAliciDAO = new KayitliAliciDAO();
    }

    public List<KayitliAlici> alicilariGetir(int kullaniciId) {
        return kayitliAliciDAO.findByKullaniciId(kullaniciId);
    }

    public boolean aliciEkle(KayitliAlici alici) {
        return alici != null && kayitliAliciDAO.save(alici);
    }

    public boolean aliciSil(int aliciId) {
        return kayitliAliciDAO.deleteById(aliciId);
    }
}
