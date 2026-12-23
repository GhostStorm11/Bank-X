package service;
import model.Hesap;

public interface IBankaislemleri{
    void paraYatir(double tutar, Hesap hesap) throws GecersizTutarException;
    void paraCek(double tutar, Hesap hesap) throws GecersizTutarException, YetersizBakiyeException;
    void paraTransferi(double tutar, Hesap gonderen, Hesap alici) throws GecersizTutarException, YetersizBakiyeException;
    void paraTransferi(double tutar, Hesap gonderen, Hesap alici,String aciklama) throws GecersizTutarException, YetersizBakiyeException;
}
