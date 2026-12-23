package service;

import dao.IslemDAO;
import model.Islem;
import java.util.List;

public class IslemService {
    private final IslemDAO islemDAO;

    public IslemService() {
        this.islemDAO = new IslemDAO();
    }

    public boolean islemEkle(Islem islem){
        return islem != null && islemDAO.save(islem);
    }

    public List<Islem> islemleriGetir(int kullaniciId){
        return islemDAO.findByKullaniciId(kullaniciId);
    }
}
