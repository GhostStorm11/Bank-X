package view;

import model.Kart;
import service.KartService;
import service.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class CardsPanel extends JPanel {

    private static final Color NAVY = new Color(14, 35, 63);
    private final List<Kart> kartlar;

    public CardsPanel(boolean creditCards) {
        int kullaniciId = Session.getAktifKullanici() == null
                ? 1 : Session.getAktifKullanici().getId();
        kartlar = new KartService().kartlariGetir(kullaniciId);
        setLayout(new BorderLayout());
        add(new SidebarPanel("Kartlarım"), BorderLayout.WEST);
        add(createContent(creditCards), BorderLayout.CENTER);
    }

    private JPanel createContent(boolean creditCards) {
        JPanel content = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(
                        0, 0, new Color(190, 190, 190),
                        0, getHeight(), new Color(124, 124, 124)
                ));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        content.setOpaque(false);

        content.add(new CardsHeaderPanel(
                creditCards ? "Kredi Kartlarım" : "Banka Kartlarım"
        ), BorderLayout.NORTH);
        content.add(createBody(creditCards), BorderLayout.CENTER);
        return content;
    }

    private JPanel createBody(boolean creditCards) {
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(32, 13, 40, 40));
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        body.add(createSectionHeader(
                creditCards ? "Kredi Kartlarım" : "Banka Kartlarım"
        ));
        body.add(Box.createVerticalStrut(16));

        String[] headers = creditCards
                ? new String[]{"Kart", "Kart No", "Toplam Limit", "Güncel Borç",
                "Kullanılabilir Limit", "Son Ödeme", "Durum"}
                : new String[]{"Kart", "Kart No", "Bağlı Hesap", "Hesap Bakiyesi",
                "Son Kullanma", "Durum"};

        body.add(createCardsTable(headers, creditCards ? 260 : 188, creditCards));
        return body;
    }

    private JPanel createSectionHeader(String text) {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JPanel accent = new JPanel();
        accent.setPreferredSize(new Dimension(4, 20));
        accent.setMaximumSize(new Dimension(4, 20));
        accent.setBackground(NAVY);

        JLabel title = new JLabel(text);
        title.setFont(new Font("Inter", Font.BOLD, 18));
        title.setForeground(NAVY);

        header.add(accent, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);
        return header;
    }

    private JPanel createCardsTable(String[] headers, int height,
                                    boolean creditCards) {
        JPanel table = new JPanel(new BorderLayout());
        table.setPreferredSize(new Dimension(0, height));
        table.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        table.setBackground(new Color(242, 243, 242));
        table.setBorder(BorderFactory.createLineBorder(
                new Color(226, 230, 228)
        ));

        JPanel tableHeader = new JPanel(new GridLayout(1, headers.length));
        tableHeader.setPreferredSize(new Dimension(0, 44));
        tableHeader.setBackground(NAVY);

        for (String headerText : headers) {
            tableHeader.add(createTableHeaderLabel(headerText));
        }

        table.add(tableHeader, BorderLayout.NORTH);
        table.add(createCardRows(headers.length, creditCards), BorderLayout.CENTER);
        return table;
    }

    private JPanel createCardRows(int columnCount, boolean creditCards) {
        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        boolean found = false;

        for (Kart kart : kartlar) {
            boolean credit = kart.getKartTuru() != null &&
                    kart.getKartTuru().toLowerCase().contains("kredi");
            if (credit != creditCards) {
                continue;
            }

            String[] values = creditCards
                    ? new String[]{kart.getKartTuru(), kart.getKartNo(),
                    format(kart.getLimit()), "-", format(kart.getLimit()),
                    kart.getSkt() == null ? "-" : kart.getSkt(),
                    kart.isAktif() ? "Aktif" : "Pasif"}
                    : new String[]{kart.getKartTuru(), kart.getKartNo(),
                    "Hesap #" + kart.getHesapId(), "-",
                    kart.getSkt() == null ? "-" : kart.getSkt(),
                    kart.isAktif() ? "Aktif" : "Pasif"};

            JPanel row = new JPanel(new GridLayout(1, columnCount));
            row.setOpaque(false);
            row.setPreferredSize(new Dimension(0, 58));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
            for (String value : values) {
                row.add(createCellLabel(value));
            }
            rows.add(row);
            found = true;
        }

        if (!found) {
            JPanel empty = new JPanel(new GridBagLayout());
            empty.setOpaque(false);
            JLabel label = createCellLabel("Henüz kart bulunmuyor");
            empty.add(label);
            rows.add(empty);
        }
        return rows;
    }

    private String format(double value) {
        return String.format("%.2f", value);
    }

    private JLabel createCellLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Inter", Font.PLAIN, 13));
        label.setBorder(new EmptyBorder(0, 10, 0, 6));
        return label;
    }

    private JLabel createTableHeaderLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Inter", Font.PLAIN, 12));
        label.setBorder(new EmptyBorder(0, 10, 0, 6));
        return label;
    }
}
