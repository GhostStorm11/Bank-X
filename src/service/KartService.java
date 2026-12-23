package service;

import dao.KartDAO;
import model.Kart;
import java.util.List;

public class KartService {
    private final KartDAO kartDAO;

    public KartService() {
        this.kartDAO = new KartDAO();
    }

    public boolean kartEkle(Kart kart){
        return kart != null && kartDAO.save(kart);
    }

    public List<Kart> kartlariGetir(int kullaniciId){
        return kartDAO.findByKullaniciId(kullaniciId);
    }
}
