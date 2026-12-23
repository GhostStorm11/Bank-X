package view;

import model.Hesap;
import model.VadesizHesap;
import service.HesapService;
import service.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class AccountsPanel extends JPanel {

    private static final Color NAVY = new Color(14, 35, 63);
    private final HesapService hesapService = new HesapService();
    private final int aktifKullaniciId;

    public AccountsPanel() {
        aktifKullaniciId = Session.getAktifKullanici() == null
                ? 1
                : Session.getAktifKullanici().getId();
        setLayout(new BorderLayout());
        add(new SidebarPanel("Hesaplarım"), BorderLayout.WEST);
        add(createContentPanel(), BorderLayout.CENTER);
    }

    private JPanel createContentPanel() {
        JPanel content = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(190, 190, 190),
                        0, getHeight(), new Color(124, 124, 124)
                );

                g2.setPaint(gradient);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        content.setOpaque(false);

        content.add(
                new AccountsHeaderPanel("Vadesiz Hesaplarım"),
                BorderLayout.NORTH
        );
        content.add(createAccountsBody(), BorderLayout.CENTER);
        return content;
    }

    private JPanel createAccountsBody() {
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(32, 40, 40, 40));
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        body.add(createSectionHeader("Vadesiz Hesaplarım"));
        body.add(Box.createVerticalStrut(16));
        body.add(createAccountsTable());

        return body;
    }

    private JPanel createSectionHeader(String text) {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(0, 28));
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JPanel accent = new JPanel();
        accent.setPreferredSize(new Dimension(4, 20));
        accent.setMaximumSize(new Dimension(4, 20));
        accent.setBackground(NAVY);

        header.add(accent, BorderLayout.WEST);

        JLabel title = new JLabel(text);
        title.setFont(new Font("Inter", Font.BOLD, 18));
        title.setForeground(NAVY);
        header.add(title, BorderLayout.CENTER);

        return header;
    }

    private JPanel createAccountsTable() {
        JPanel table = new JPanel(new BorderLayout());
        table.setPreferredSize(new Dimension(0, 260));
        table.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        table.setBackground(new Color(250, 249, 243));
        table.setBorder(BorderFactory.createLineBorder(
                new Color(226, 230, 228)
        ));

        JPanel tableHeader = new JPanel(new GridLayout(1, 4));
        tableHeader.setPreferredSize(new Dimension(0, 44));
        tableHeader.setBackground(NAVY);

        tableHeader.add(createHeaderLabel("Vadesiz TL Hesaplarım"));
        tableHeader.add(createHeaderLabel("IBAN"));
        tableHeader.add(createHeaderLabel("Bakiye"));
        tableHeader.add(createHeaderLabel("İşlemler"));

        table.add(tableHeader, BorderLayout.NORTH);
        table.add(createAccountRows(), BorderLayout.CENTER);
        return table;
    }

    private JPanel createAccountRows() {
        List<Hesap> hesaplar = hesapService.hesaplariGetir(aktifKullaniciId);
        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));

        boolean hesapBulundu = false;
        for (Hesap hesap : hesaplar) {
            if (hesap instanceof VadesizHesap) {
                rows.add(createAccountRow(hesap));
                hesapBulundu = true;
            }
        }

        if (!hesapBulundu) {
            JPanel empty = new JPanel(new GridBagLayout());
            empty.setOpaque(false);
            JLabel label = new JLabel("Henüz vadesiz hesap bulunmuyor");
            label.setFont(new Font("Inter", Font.PLAIN, 14));
            label.setForeground(new Color(95, 107, 102));
            empty.add(label);
            rows.add(empty);
        }
        return rows;
    }

    private JPanel createAccountRow(Hesap hesap) {
        JPanel row = new JPanel(new GridLayout(1, 4));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 58));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        row.setBorder(BorderFactory.createMatteBorder(
                0, 0, 1, 0, new Color(225, 225, 225)
        ));

        row.add(createCellLabel("Vadesiz " + hesap.getParaBirimi() + " Hesabım"));
        row.add(createCellLabel(hesap.getIban()));
        row.add(createCellLabel(String.format("%.2f %s",
                hesap.getBakiye(), hesap.getParaBirimi())));
        JButton details = new JButton("Detaylar");
        details.setFont(new Font("Inter", Font.BOLD, 12));
        details.setBackground(NAVY);
        details.setForeground(Color.WHITE);
        details.setFocusPainted(false);
        details.setCursor(new Cursor(Cursor.HAND_CURSOR));
        details.setPreferredSize(new Dimension(96, 32));
        details.addActionListener(e -> {
            Window window = SwingUtilities.getWindowAncestor(this);
            JFrame owner = window instanceof JFrame ? (JFrame) window : null;
            new AccountSettingsDialog(owner, hesap).setVisible(true);
        });
        JPanel actionCell = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 13));
        actionCell.setOpaque(false);
        actionCell.add(details);
        row.add(actionCell);
        return row;
    }

    private JLabel createCellLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Inter", Font.PLAIN, 13));
        label.setBorder(new EmptyBorder(0, 14, 0, 8));
        return label;
    }

    private JLabel createHeaderLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Inter", Font.PLAIN, 13));
        label.setBorder(new EmptyBorder(0, 14, 0, 8));
        return label;
    }
}
