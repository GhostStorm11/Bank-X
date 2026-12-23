package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class TransfersHeaderPanel extends JPanel {
    public TransfersHeaderPanel(String activeTab) {
        setLayout(new GridBagLayout());
        setPreferredSize(new Dimension(0, 80));
        setBackground(new Color(220, 220, 220));
        setBorder(new EmptyBorder(20, 40, 20, 32));

        JLabel title = new JLabel("Para Transferleri");
        title.setFont(new Font("Inter", Font.BOLD, 24));
        title.setForeground(new Color(34, 34, 34));
        GridBagConstraints titleC = gbc(0);
        titleC.insets = new Insets(0, 0, 0, 28);
        add(title, titleC);

        JPanel divider = new JPanel();
        divider.setBackground(new Color(110, 110, 110));
        divider.setPreferredSize(new Dimension(1, 44));
        divider.setMinimumSize(new Dimension(1, 44));
        divider.setMaximumSize(new Dimension(1, 44));
        GridBagConstraints dividerC = gbc(1);
        dividerC.fill = GridBagConstraints.VERTICAL;
        dividerC.weighty = 1;
        dividerC.insets = new Insets(0, 0, 0, 16);
        add(divider, dividerC);

        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        tabs.setOpaque(false);
        tabs.add(tab("Başka Hesaba Havale", activeTab));
        JSeparator separator = new JSeparator(SwingConstants.VERTICAL);
        separator.setPreferredSize(new Dimension(1, 20));
        separator.setForeground(new Color(110, 110, 110));
        tabs.add(separator);
        tabs.add(tab("Kayıtlı İşlemler", activeTab));
        GridBagConstraints tabsC = gbc(2);
        tabsC.weightx = 1;
        tabsC.anchor = GridBagConstraints.WEST;
        add(tabs, tabsC);

        JLabel user = new JLabel(NavigationManager.getUserInfoText());
        user.setFont(new Font("Inter", Font.PLAIN, 14));
        GridBagConstraints userC = gbc(3);
        userC.anchor = GridBagConstraints.EAST;
        add(user, userC);
    }

    private JLabel tab(String text, String activeTab) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Inter", Font.BOLD, 14));
        label.setForeground(text.equals(activeTab) ? new Color(180, 180, 180) : Color.BLACK);
        label.setCursor(new Cursor(Cursor.HAND_CURSOR));
        label.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (text.equals("Kayıtlı İşlemler")) {
                    NavigationManager.open(label, SavedTransfersFrame::new);
                } else {
                    NavigationManager.open(label, () -> new TransferFormFrame(false));
                }
            }
        });
        return label;
    }

    private GridBagConstraints gbc(int x) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x; c.gridy = 0; c.anchor = GridBagConstraints.CENTER;
        return c;
    }
}
