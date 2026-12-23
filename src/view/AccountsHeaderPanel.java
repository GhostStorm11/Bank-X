package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AccountsHeaderPanel extends JPanel {

    private static final Color NAVY = new Color(14, 35, 63);

    public AccountsHeaderPanel(String activeTab) {
        setLayout(new GridBagLayout());
        setPreferredSize(new Dimension(0, 80));
        setBackground(new Color(220, 220, 220));
        setBorder(new EmptyBorder(20, 40, 20, 32));

        JLabel title = new JLabel("Hesaplarım");
        title.setFont(new Font("Inter", Font.BOLD, 24));
        title.setForeground(new Color(34, 34, 34));

        JPanel divider = new JPanel();
        divider.setBackground(new Color(110, 110, 110));
        divider.setPreferredSize(new Dimension(1, 44));
        divider.setMinimumSize(new Dimension(1, 44));
        divider.setMaximumSize(new Dimension(1, 44));

        JLabel userInfo = new JLabel(NavigationManager.getUserInfoText());
        userInfo.setFont(new Font("Inter", Font.PLAIN, 14));
        userInfo.setForeground(new Color(31, 28, 28));

        GridBagConstraints titleConstraints = new GridBagConstraints();
        titleConstraints.gridx = 0;
        titleConstraints.gridy = 0;
        titleConstraints.anchor = GridBagConstraints.CENTER;
        titleConstraints.insets = new Insets(0, 0, 0, 32);
        add(title, titleConstraints);

        GridBagConstraints dividerConstraints = new GridBagConstraints();
        dividerConstraints.gridx = 1;
        dividerConstraints.gridy = 0;
        dividerConstraints.weighty = 1;
        dividerConstraints.fill = GridBagConstraints.VERTICAL;
        dividerConstraints.insets = new Insets(0, 0, 0, 16);
        add(divider, dividerConstraints);

        GridBagConstraints tabsConstraints = new GridBagConstraints();
        tabsConstraints.gridx = 2;
        tabsConstraints.gridy = 0;
        tabsConstraints.weightx = 1;
        tabsConstraints.anchor = GridBagConstraints.WEST;
        add(createTabs(activeTab), tabsConstraints);

        GridBagConstraints userConstraints = new GridBagConstraints();
        userConstraints.gridx = 3;
        userConstraints.gridy = 0;
        userConstraints.anchor = GridBagConstraints.EAST;
        add(userInfo, userConstraints);
    }

    private JPanel createTabs(String activeTab) {
        JPanel tabs = new JPanel(new FlowLayout(
                FlowLayout.LEFT, 16, 0
        ));
        tabs.setOpaque(false);

        String[] tabNames = {
                "Vadesiz Hesaplarım",
                "Vadeli Mevduatlarım",
                "Vadeli Hesap Oluştur",
                "Vadesiz Hesap Oluştur"
        };

        for (int i = 0; i < tabNames.length; i++) {
            String tabName = tabNames[i];
            tabs.add(createTabLabel(tabName, tabName.equals(activeTab)));

            if (i < tabNames.length - 1) {
                JSeparator separator = new JSeparator(
                        SwingConstants.VERTICAL
                );
                separator.setForeground(new Color(110, 110, 110));
                separator.setPreferredSize(new Dimension(1, 20));
                tabs.add(separator);
            }
        }

        return tabs;
    }

    private JLabel createTabLabel(String text, boolean active) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Inter", Font.BOLD, 14));
        label.setForeground(
                active ? new Color(180, 180, 180) : Color.BLACK
        );
        label.setCursor(new Cursor(Cursor.HAND_CURSOR));
        label.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                switch (text) {
                    case "Vadesiz Hesaplarım":
                        NavigationManager.open(label, AccountsFrame::new); break;
                    case "Vadeli Mevduatlarım":
                        NavigationManager.open(label, TermDepositsFrame::new); break;
                    case "Vadeli Hesap Oluştur":
                        NavigationManager.open(label, () -> new AccountCreationFrame(true)); break;
                    case "Vadesiz Hesap Oluştur":
                        NavigationManager.open(label, () -> new AccountCreationFrame(false)); break;
                }
            }
        });
        return label;
    }
}
