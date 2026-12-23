package view;

import javax.swing.JFrame;
import java.awt.Dimension;

public class InvestmentsFrame extends JFrame {

    public InvestmentsFrame() {
        setTitle("Bank-X | Yatırımlar");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new MarketsPanel());
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
    }
}
