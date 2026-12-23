package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class CardsHeaderPanel extends JPanel {

    private static final Color NAVY = new Color(14, 35, 63);

    public CardsHeaderPanel(String activeTab) {
        setLayout(new GridBagLayout());
        setPreferredSize(new Dimension(0, 80));
        setBackground(new Color(220, 220, 220));
        setBorder(new EmptyBorder(20, 40, 20, 32));

        JLabel title = new JLabel("Kartlarım");
        title.setFont(new Font("Inter", Font.BOLD, 24));
        title.setForeground(new Color(34, 34, 34));

        JPanel divider = new JPanel();
        divider.setBackground(new Color(110, 110, 110));
        divider.setPreferredSize(new Dimension(1, 44));
        divider.setMinimumSize(new Dimension(1, 44));
        divider.setMaximumSize(new Dimension(1, 44));

        GridBagConstraints titleC = new GridBagConstraints();
        titleC.gridx = 0;
        titleC.gridy = 0;
        titleC.anchor = GridBagConstraints.CENTER;
        titleC.insets = new Insets(0, 0, 0, 32);
        add(title, titleC);

        GridBagConstraints dividerC = new GridBagConstraints();
        dividerC.gridx = 1;
        dividerC.gridy = 0;
        dividerC.weighty = 1;
        dividerC.fill = GridBagConstraints.VERTICAL;
        dividerC.anchor = GridBagConstraints.CENTER;
        dividerC.insets = new Insets(0, 0, 0, 16);
        add(divider, dividerC);

        GridBagConstraints tabsC = new GridBagConstraints();
        tabsC.gridx = 2;
        tabsC.gridy = 0;
        tabsC.weightx = 1;
        tabsC.anchor = GridBagConstraints.WEST;
        add(createTabs(activeTab), tabsC);

        JLabel userInfo = new JLabel(NavigationManager.getUserInfoText());
        userInfo.setFont(new Font("Inter", Font.PLAIN, 14));
        userInfo.setForeground(new Color(31, 28, 28));

        GridBagConstraints userC = new GridBagConstraints();
        userC.gridx = 3;
        userC.gridy = 0;
        userC.anchor = GridBagConstraints.EAST;
        add(userInfo, userC);
    }

    private JPanel createTabs(String activeTab) {
        JPanel tabs = new JPanel(new FlowLayout(
                FlowLayout.LEFT, 16, 0
        ));
        tabs.setOpaque(false);

        String[] names = {"Kredi Kartlarım", "Banka Kartlarım"};
        for (int i = 0; i < names.length; i++) {
            String tabName = names[i];
            JLabel label = new JLabel(tabName);
            label.setFont(new Font("Inter", Font.BOLD, 14));
            label.setForeground(names[i].equals(activeTab)
                    ? new Color(180, 180, 180)
                    : Color.BLACK);
            label.setCursor(new Cursor(Cursor.HAND_CURSOR));
            label.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                    NavigationManager.open(label, () -> new CardsFrame(tabName.equals("Kredi Kartlarım")));
                }
            });
            tabs.add(label);

            if (i == 0) {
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
}
