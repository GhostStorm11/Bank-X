package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class TermDepositInfoDialogPanel extends JPanel {

    private static final Color NAVY = new Color(14, 35, 63);

    public TermDepositInfoDialogPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(250, 249, 243));
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(createHeader(), BorderLayout.NORTH);
        add(createInfo(), BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel back = new JLabel("‹ Geri");
        back.setFont(new Font("Inter", Font.PLAIN, 15));
        back.setForeground(NAVY);

        JLabel title = new JLabel("Vadeli Mevduat Bilgileri");
        title.setFont(new Font("Inter", Font.BOLD, 22));
        title.setForeground(new Color(34, 34, 34));

        JLabel subtitle = new JLabel(
                "Vadeli hesabınıza ait güncel bilgileri görüntüleyin"
        );
        subtitle.setFont(new Font("Inter", Font.PLAIN, 13));
        subtitle.setForeground(new Color(95, 107, 102));

        header.add(back);
        header.add(Box.createVerticalStrut(12));
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        return header;
    }

    private JPanel createInfo() {
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setBorder(new EmptyBorder(28, 0, 0, 0));
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        info.add(createInfoRow("Hesap adı", "Veri bekleniyor"));
        info.add(createInfoRow("IBAN", "Veri bekleniyor"));
        info.add(createInfoRow("Faiz oranı", "Veri bekleniyor"));
        info.add(createInfoRow("Vade süresi", "Veri bekleniyor"));
        info.add(createInfoRow("Vade başlangıcı", "Veri bekleniyor"));
        info.add(createInfoRow("Vade bitişi", "Veri bekleniyor"));
        info.add(createInfoRow("Vade sonu tutarı", "Veri bekleniyor"));
        return info;
    }

    private JPanel createInfoRow(String titleText, String valueText) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 42));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        row.setBorder(BorderFactory.createMatteBorder(
                0, 0, 1, 0, new Color(225, 225, 225)
        ));

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Inter", Font.PLAIN, 14));
        title.setForeground(new Color(95, 107, 102));

        JLabel value = new JLabel(valueText);
        value.setFont(new Font("Inter", Font.BOLD, 14));
        value.setForeground(new Color(34, 34, 34));

        row.add(title, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        return row;
    }
}
