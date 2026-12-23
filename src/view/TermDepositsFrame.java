package view;

import javax.swing.JFrame;
import java.awt.Dimension;

public class TermDepositsFrame extends JFrame {

    public TermDepositsFrame() {
        setTitle("Bank-X | Vadeli Mevduatlarım");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new TermDepositsPanel());
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
    }
}
