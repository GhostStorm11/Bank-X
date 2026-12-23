package service;

import dao.YatirimDAO;
import model.Yatirim;
import java.util.List;

public class YatirimService {
    private final YatirimDAO yatirimDAO;

    public YatirimService() {
        this.yatirimDAO = new YatirimDAO();
    }

    public boolean yatirimEkle(Yatirim yatirim){
        return yatirim != null && yatirimDAO.save(yatirim);
    }

    public List<Yatirim> yatirimlariGetir(int kullaniciId){
        return yatirimDAO.findByKullaniciId(kullaniciId);
    }

    public Yatirim yatirimBul(int kullaniciId, String sembol) {
        for (Yatirim yatirim : yatirimDAO.findByKullaniciId(kullaniciId)) {
            if (yatirim.getSembol() != null &&
                    yatirim.getSembol().equalsIgnoreCase(sembol)) {
                return yatirim;
            }
        }
        return null;
    }

    public boolean miktarAzalt(Yatirim yatirim, double miktar) {
        if (yatirim == null || miktar <= 0 || miktar > yatirim.getMiktar()) {
            return false;
        }
        double yeniMiktar = yatirim.getMiktar() - miktar;
        if (yeniMiktar == 0) {
            return yatirimDAO.deleteById(yatirim.getId());
        }
        return yatirimDAO.updateMiktar(yatirim.getId(), yeniMiktar);
    }
}
