package view;

import javax.swing.*;
import java.awt.*;

public class SavedTransfersFrame extends JFrame {
    public SavedTransfersFrame() {
        setTitle("Bank-X | Kayıtlı İşlemler");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new SavedTransfersPanel());
        setSize(1280, 800); setMinimumSize(new Dimension(1000,650)); setLocationRelativeTo(null);
    }
}
