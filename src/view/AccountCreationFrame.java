package view;

import javax.swing.JFrame;
import java.awt.Dimension;

public class AccountCreationFrame extends JFrame {

    public AccountCreationFrame(boolean termAccount) {
        setTitle(termAccount
                ? "Bank-X | Vadeli Hesap Oluştur"
                : "Bank-X | Vadesiz Hesap Oluştur");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new AccountCreationPanel(termAccount));
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
    }
}
