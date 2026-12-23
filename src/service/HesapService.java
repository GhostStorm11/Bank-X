package service;

import dao.HesapDAO;
import model.Hesap;
import model.VadesizHesap;

import java.util.List;

public class HesapService implements IBankaislemleri {
    private final HesapDAO hesapDAO;

    public HesapService() {
        this.hesapDAO = new HesapDAO();
    }

    public boolean hesapEkle(Hesap hesap) {
        return hesap != null && hesapDAO.save(hesap);
    }

    public void vadeliHesapAc(model.VadeliHesap yeniHesap, Hesap kaynakHesap)
            throws GecersizTutarException, YetersizBakiyeException {
        if (yeniHesap == null || kaynakHesap == null) {
            throw new IllegalArgumentException("Hesap bilgisi boş olamaz.");
        }
        double tutar = yeniHesap.getBakiye();
        validateAmount(tutar);
        if (kaynakHesap.isDonduruldu()) {
            throw new GecersizTutarException("Seçili kaynak hesap dondurulmuş.");
        }
        if (tutar > kaynakHesap.getBakiye()) {
            throw new YetersizBakiyeException("Kaynak hesapta yeterli bakiye yok.");
        }

        double eskiBakiye = kaynakHesap.getBakiye();
        double yeniBakiye = eskiBakiye - tutar;
        if (!hesapDAO.updateBakiye(kaynakHesap.getId(), yeniBakiye)) {
            throw new IllegalStateException("Kaynak hesap bakiyesi güncellenemedi.");
        }
        kaynakHesap.setBakiye(yeniBakiye);

        if (!hesapDAO.save(yeniHesap)) {
            hesapDAO.updateBakiye(kaynakHesap.getId(), eskiBakiye);
            kaynakHesap.setBakiye(eskiBakiye);
            throw new IllegalStateException("Vadeli hesap oluşturulamadı.");
        }
    }

    @Override
    public void paraYatir(double tutar, Hesap hesap)
            throws GecersizTutarException {
        validateAmount(tutar);
        requireAccount(hesap);
        double yeniBakiye = hesap.getBakiye() + tutar;
        if (!hesapDAO.updateBakiye(hesap.getId(), yeniBakiye)) {
            throw new IllegalStateException("Bakiye güncellenemedi.");
        }
        hesap.setBakiye(yeniBakiye);
    }

    @Override
    public void paraCek(double tutar, Hesap hesap)
            throws GecersizTutarException, YetersizBakiyeException {
        validateAmount(tutar);
        requireAccount(hesap);

        if (hesap instanceof VadesizHesap vadesiz &&
                tutar > vadesiz.getGunlukCekimLimiti()) {
            throw new GecersizTutarException("Günlük çekim limiti aşılamaz.");
        }
        if (tutar > hesap.getBakiye()) {
            throw new YetersizBakiyeException("Yetersiz Bakiye");
        }

        double yeniBakiye = hesap.getBakiye() - tutar;
        if (!hesapDAO.updateBakiye(hesap.getId(), yeniBakiye)) {
            throw new IllegalStateException("Bakiye güncellenemedi.");
        }
        hesap.setBakiye(yeniBakiye);
    }

    @Override
    public void paraTransferi(double tutar, Hesap gonderen, Hesap alici)
            throws GecersizTutarException, YetersizBakiyeException {
        validateAmount(tutar);
        requireAccount(gonderen);
        requireAccount(alici);

        double transferUcreti = gonderen.transferUcreti(tutar);
        double toplamKesinti = tutar + transferUcreti;
        paraCek(toplamKesinti, gonderen);
        paraYatir(tutar, alici);
    }

    @Override
    public void paraTransferi(double tutar, Hesap gonderen, Hesap alici,
                              String aciklama)
            throws GecersizTutarException, YetersizBakiyeException {
        paraTransferi(tutar, gonderen, alici);
    }

    public List<Hesap> hesaplariGetir(int kullaniciId) {
        return hesapDAO.findByKullaniciId(kullaniciId);
    }

    private void validateAmount(double tutar) throws GecersizTutarException {
        if (tutar <= 0) {
            throw new GecersizTutarException("Geçersiz Tutar");
        }
    }

    private void requireAccount(Hesap hesap) {
        if (hesap == null) {
            throw new IllegalArgumentException("Hesap boş olamaz.");
        }
    }
}
