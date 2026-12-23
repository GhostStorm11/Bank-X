package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.io.InputStream;

public class SidebarPanel extends JPanel {

    private static final Color DARK_BLUE = new Color(9, 43, 86);
    private static final Color SELECTED_BLUE = new Color(48, 72, 105);
    private static final Color GOLD = new Color(212, 175, 106);

    public SidebarPanel() {
        this("Ana Sayfa");
    }

    public SidebarPanel(String activeMenu) {
        setPreferredSize(new Dimension(344, 0));
        setLayout(new BorderLayout());
        setOpaque(false);

        add(createTopPanel(), BorderLayout.NORTH);
        add(createMenuPanel(activeMenu), BorderLayout.CENTER);
        add(createExitPanel(), BorderLayout.SOUTH);
    }

    private JPanel createLogoPanel() {
        JPanel logoPanel = new JPanel();
        logoPanel.setOpaque(false);
        logoPanel.setPreferredSize(new Dimension(344, 193));
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));

        JLabel bankLabel = new JLabel("BANK");
        bankLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        bankLabel.setForeground(GOLD);
        bankLabel.setFont(loadFont(
                "/fonts/Cormorant-VariableFont_wght.ttf",
                Font.BOLD,
                48
        ));

        JLabel xLabel = new JLabel("X");
        xLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        xLabel.setForeground(GOLD);
        xLabel.setFont(new Font("Engravers MT", Font.PLAIN, 64));

        logoPanel.add(Box.createVerticalStrut(25));
        logoPanel.add(bankLabel);
        logoPanel.add(xLabel);

        return logoPanel;
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel();
        topPanel.setOpaque(false);
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        topPanel.add(createLogoPanel());

        JSeparator separator = new JSeparator(
                SwingConstants.HORIZONTAL
        );
        separator.setForeground(GOLD);
        separator.setMaximumSize(new Dimension(300, 1));
        separator.setAlignmentX(Component.CENTER_ALIGNMENT);

        topPanel.add(separator);
        return topPanel;
    }

    private Font loadFont(String path, int style, float size) {
        try (InputStream input =
                     SidebarPanel.class.getResourceAsStream(path)) {

            if (input == null) {
                return new Font("Serif", style, (int) size);
            }

            Font font = Font.createFont(Font.TRUETYPE_FONT, input);
            return font.deriveFont(style, size);

        } catch (IOException | FontFormatException e) {
            return new Font("Serif", style, (int) size);
        }
    }

    private JPanel createMenuPanel(String activeMenu) {
        JPanel menuPanel = new JPanel();
        menuPanel.setOpaque(false);
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(new EmptyBorder(20, 10, 10, 10));

        String[] menuItems = {
                "Ana Sayfa",
                "Hesaplarım",
                "Kartlarım",
                "Yatırımlar",
                "Para Transferleri",
                "Profil"
        };

        for (int i = 0; i < menuItems.length; i++) {
            boolean selected = menuItems[i].equals(activeMenu);
            menuPanel.add(createMenuButton(menuItems[i], selected));
            menuPanel.add(Box.createVerticalStrut(9));
        }

        return menuPanel;
    }

    private JPanel createExitPanel() {
        JPanel exitPanel = new JPanel();
        exitPanel.setOpaque(false);
        exitPanel.setBorder(new EmptyBorder(10, 10, 25, 10));
        exitPanel.add(createMenuButton("Çıkış Yap", false));
        return exitPanel;
    }

    private JButton createMenuButton(String text, boolean selected) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setPreferredSize(new Dimension(324, 60));
        button.setMaximumSize(new Dimension(324, 60));
        button.setFont(new Font("Inter", Font.PLAIN, 18));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);

        if (selected) {
            button.setBackground(SELECTED_BLUE);
            button.setOpaque(true);
            button.setContentAreaFilled(true);
        } else {
            button.setBackground(new Color(0, 0, 0, 0));
            button.setOpaque(false);
            button.setContentAreaFilled(false);
        }

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!selected) {
                    button.setBackground(SELECTED_BLUE);
                    button.setOpaque(true);
                    button.setContentAreaFilled(true);
                    button.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!selected) {
                    button.setBackground(new Color(0, 0, 0, 0));
                    button.setOpaque(false);
                    button.setContentAreaFilled(false);
                    button.repaint();
                }
            }
        });

        if (text.equals("Çıkış Yap")) {
            button.addActionListener(e -> {
                service.Session.temizle();
                Window current = SwingUtilities.getWindowAncestor(button);
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
                if (current != null) {
                    current.dispose();
                }
            });
        } else {
            button.addActionListener(e -> NavigationManager.open(button, () -> createFrame(text)));
        }

        return button;
    }

    private JFrame createFrame(String text) {
        switch (text) {
            case "Ana Sayfa": return new HomeFrame();
            case "Hesaplarım": return new AccountsFrame();
            case "Kartlarım": return new CardsFrame(true);
            case "Yatırımlar": return new InvestmentsFrame();
            case "Para Transferleri": return new TransferFormFrame(false);
            case "Profil": return new ProfileFrame("Kişisel Bilgiler");
            default: return new HomeFrame();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        GradientPaint gradient = new GradientPaint(
                0, 0, new Color(9, 43, 86),
                0, getHeight(), new Color(1, 3, 5)
        );

        g2.setPaint(gradient);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
