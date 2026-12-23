package view;

import javax.swing.*;
import java.awt.*;

public class TransactionsFrame extends JFrame {

    public TransactionsFrame() {
        setTitle("Bank-X | Son İşlemler");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new TransactionsPanel());
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
    }
}
