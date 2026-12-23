package view;

import javax.swing.*;
import java.awt.*;

public class SavedRecipientsDialog extends JDialog {
    public SavedRecipientsDialog(JFrame owner) {
        super(owner, "Kayıtlı Alıcılar", true);
        setContentPane(new SavedRecipientsDialogPanel());
        setSize(760, 520);
        setResizable(false);
        setLocationRelativeTo(owner);
    }
}
