package view;

import javax.swing.*;
import java.awt.*;

public class SellInvestmentDialog extends JDialog {
    public SellInvestmentDialog(JFrame owner) {
        this(owner, "Amerikan Doları", "USD", 51.00);
    }

    public SellInvestmentDialog(JFrame owner, String assetName,
                                String symbol, double price) {
        super(owner, "Yatırım Sat", true);
        setContentPane(new SellInvestmentDialogPanel(assetName, symbol, price));
        setSize(895, 570);
        setResizable(false);
        setLocationRelativeTo(owner);
    }
}
