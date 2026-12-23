package view;

import javax.swing.JDialog;
import javax.swing.JFrame;

public class BuyInvestmentDialog extends JDialog {

    public BuyInvestmentDialog(JFrame owner) {
        this(owner, "Amerikan Doları", "USD", 51.00);
    }

    public BuyInvestmentDialog(JFrame owner, String assetName,
                               String symbol, double price) {
        super(owner, "Yatırım Satın Al", true);
        setContentPane(new BuyInvestmentDialogPanel(assetName, symbol, price));
        setSize(895, 570);
        setResizable(false);
        setLocationRelativeTo(owner);
    }
}
