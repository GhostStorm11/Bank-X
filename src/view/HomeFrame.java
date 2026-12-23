package view;

import javax.swing.JFrame;
import java.awt.Dimension;

public class HomeFrame extends JFrame {

    public HomeFrame() {
        setTitle("Bank-X | Ana Sayfa");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new HomePanel());
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
    }
}
