package view;

import javax.swing.JDialog;
import javax.swing.JFrame;

public class DailyLimitsDialog extends JDialog {

    public DailyLimitsDialog(JFrame owner) {
        super(owner, "Günlük Limitler", true);
        setContentPane(new DailyLimitsDialogPanel());
        setSize(700, 560);
        setResizable(false);
        setLocationRelativeTo(owner);
    }
}
