package view;

import javax.swing.*;
import java.awt.*;

public class TransferFormFrame extends JFrame {
    public TransferFormFrame(boolean repeat) {
        setTitle("Bank-X | " + (repeat ? "Tekrar Gönder" : "Başka Hesaba Havale"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new TransferFormPanel(repeat));
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
    }

    public TransferFormFrame(String aliciAdSoyad, String iban) {
        setTitle("Bank-X | Başka Hesaba Havale");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new TransferFormPanel(aliciAdSoyad, iban));
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
    }
}
