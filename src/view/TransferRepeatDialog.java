package view;

import javax.swing.*;
import java.awt.*;
import model.Transfer;

public class TransferRepeatDialog extends JDialog {
    public TransferRepeatDialog(JFrame owner) {
        this(owner, null);
    }

    public TransferRepeatDialog(JFrame owner, Transfer transfer) {
        super(owner, "Tekrar Gönder", true);
        setContentPane(new TransferRepeatDialogPanel(transfer));
        setSize(820, 620);
        setMinimumSize(new Dimension(760, 580));
        setResizable(true);
        setLocationRelativeTo(owner);
    }
}
