package view;

import javax.swing.JDialog;
import javax.swing.JFrame;

public class TermDepositInfoDialog extends JDialog {

    public TermDepositInfoDialog(JFrame owner) {
        super(owner, "Vadeli Mevduat Bilgileri", true);
        setContentPane(new TermDepositInfoDialogPanel());
        setSize(700, 560);
        setResizable(false);
        setLocationRelativeTo(owner);
    }
}
