package view;

import javax.swing.JFrame;
import java.awt.Dimension;

public class AccountsFrame extends JFrame {

    public AccountsFrame() {
        setTitle("Bank-X | Hesaplarım");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new AccountsPanel());
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
    }
}
