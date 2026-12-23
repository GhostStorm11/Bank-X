package view;

import javax.swing.JFrame;
import java.awt.Dimension;

public class CardsFrame extends JFrame {

    public CardsFrame(boolean creditCards) {
        setTitle(creditCards
                ? "Bank-X | Kredi Kartlarım"
                : "Bank-X | Banka Kartlarım");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new CardsPanel(creditCards));
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
    }
}
