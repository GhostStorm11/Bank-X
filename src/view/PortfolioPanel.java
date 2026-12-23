package view;

import model.Yatirim;
import service.Session;
import service.YatirimService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class PortfolioPanel extends JPanel {
    private static final Color NAVY = new Color(14, 35, 63);
    private final List<Yatirim> yatirimlar;

    public PortfolioPanel() {
        int kullaniciId = Session.getAktifKullanici() == null
                ? 1 : Session.getAktifKullanici().getId();
        yatirimlar = new YatirimService().yatirimlariGetir(kullaniciId);
        setLayout(new BorderLayout());
        add(new SidebarPanel("Yatırımlar"), BorderLayout.WEST);
        add(createContent(), BorderLayout.CENTER);
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(190, 190, 190),
                        0, getHeight(), new Color(124, 124, 124)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        content.setOpaque(false);
        content.add(new InvestmentsHeaderPanel("Portföyüm"), BorderLayout.NORTH);
        content.add(createBody(), BorderLayout.CENTER);
        return content;
    }

    private JPanel createBody() {
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(32, 13, 40, 40));

        JPanel title = new JPanel(new BorderLayout());
        title.setOpaque(false);
        JPanel accent = new JPanel();
        accent.setPreferredSize(new Dimension(4, 20));
        accent.setBackground(NAVY);
        title.add(accent, BorderLayout.WEST);
        JLabel label = new JLabel("Portföyüm");
        label.setBorder(new EmptyBorder(0, 8, 0, 0));
        label.setFont(new Font("Inter", Font.BOLD, 18));
        label.setForeground(NAVY);
        title.add(label, BorderLayout.CENTER);
        body.add(title, BorderLayout.NORTH);

        JPanel tableArea = new JPanel();
        tableArea.setOpaque(false);
        tableArea.setLayout(new BoxLayout(tableArea, BoxLayout.Y_AXIS));
        tableArea.add(Box.createVerticalStrut(16));
        tableArea.add(createTable());
        body.add(tableArea, BorderLayout.CENTER);
        return body;
    }

    private JPanel createTable() {
        JPanel table = new JPanel(new BorderLayout());
        table.setBackground(new Color(242, 243, 242));
        table.setBorder(BorderFactory.createLineBorder(new Color(226, 230, 228)));
        String[] headers = {"Varlık", "Miktar", "Alış fiyatı", "Güncel değer", "Kar / Zarar", "İşlemler"};
        JPanel header = new JPanel(new GridLayout(1, headers.length));
        header.setPreferredSize(new Dimension(0, 44));
        header.setBackground(NAVY);
        for (String text : headers) {
            JLabel h = new JLabel(text);
            h.setForeground(Color.WHITE);
            h.setFont(new Font("Inter", Font.PLAIN, 13));
            h.setBorder(new EmptyBorder(0, 14, 0, 8));
            header.add(h);
        }
        table.add(header, BorderLayout.NORTH);
        table.add(createInvestmentRows(headers.length), BorderLayout.CENTER);
        return table;
    }

    private JPanel createInvestmentRows(int columnCount) {
        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));

        if (yatirimlar.isEmpty()) {
            JPanel emptyRow = new JPanel(new GridBagLayout());
            emptyRow.setOpaque(false);
            emptyRow.add(value("Henüz portföy verisi bulunmuyor"));
            rows.add(emptyRow);
            return rows;
        }

        for (Yatirim yatirim : yatirimlar) {
            double maliyet = yatirim.getMiktar() * yatirim.getAlisFiyati();
            double guncelDeger = yatirim.getMiktar() * yatirim.getGuncelFiyat();
            double karZarar = guncelDeger - maliyet;
            String[] values = {
                    yatirim.getSembol(),
                    format(yatirim.getMiktar()),
                    format(yatirim.getAlisFiyati()),
                    format(guncelDeger),
                    format(karZarar),
                    "Detaylar"
            };

            JPanel row = new JPanel(new GridLayout(1, columnCount));
            row.setOpaque(false);
            row.setPreferredSize(new Dimension(0, 58));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
            for (String item : values) {
                row.add(value(item));
            }
            rows.add(row);
        }
        return rows;
    }

    private String format(double value) {
        return String.format("%.2f", value);
    }

    private JLabel value(String text) {
        JLabel label = new JLabel(text);
        label.setBorder(new EmptyBorder(0, 14, 0, 8));
        label.setFont(new Font("Inter", Font.PLAIN, 13));
        return label;
    }
}
