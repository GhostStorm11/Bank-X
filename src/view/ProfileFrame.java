package view;

import javax.swing.*;
import java.awt.*;

public class ProfileFrame extends JFrame {
    public ProfileFrame(String activeTab) {
        setTitle("Bank-X | Profil - " + activeTab);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new ProfilePanel(activeTab));
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
    }
}
