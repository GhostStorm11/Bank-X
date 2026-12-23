package view;

import model.Hesap;

import javax.swing.JDialog;
import javax.swing.JFrame;

public class AccountSettingsDialog extends JDialog {

    public AccountSettingsDialog(JFrame owner) {
        this(owner, null);
    }

    public AccountSettingsDialog(JFrame owner, Hesap hesap) {
        super(owner, "Vadesiz Hesap Ayarları", true);

        setContentPane(new AccountSettingsDialogPanel(hesap));
        setSize(860, 740);
        setMinimumSize(new java.awt.Dimension(780, 680));
        setResizable(true);
        setLocationRelativeTo(owner);
    }
}
