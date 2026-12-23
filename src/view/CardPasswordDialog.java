package view;

import javax.swing.JDialog;
import javax.swing.JFrame;

public class CardPasswordDialog extends JDialog {

    public CardPasswordDialog(JFrame owner) {
        super(owner, "Kart Şifresini Değiştir", true);
        setContentPane(new CardPasswordDialogPanel());
        setSize(700, 540);
        setResizable(false);
        setLocationRelativeTo(owner);
    }
}
