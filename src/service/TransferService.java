package service;

import dao.TransferDAO;
import model.Transfer;
import java.util.List;

public class TransferService {
    private final TransferDAO transferDAO;

    public TransferService() {
        this.transferDAO = new TransferDAO();
    }

    public boolean transferYap(Transfer transfer)throws GecersizTutarException{
        if (transfer.getTutar() <= 0) throw new GecersizTutarException("Geçersiz Tutar");
        return transferDAO.save(transfer);
    }

    public List<Transfer> transferleriGetir(int kullaniciId){
        return transferDAO.findByKullaniciId(kullaniciId);
    }
}
