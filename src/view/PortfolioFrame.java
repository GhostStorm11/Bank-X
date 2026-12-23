package view;

import javax.swing.*;
import java.awt.*;

public class PortfolioFrame extends JFrame {
    public PortfolioFrame() {
        setTitle("Bank-X | Portföyüm");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new PortfolioPanel());
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
    }
}
