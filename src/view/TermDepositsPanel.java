package view;

import model.Hesap;
import model.VadeliHesap;
import service.HesapService;
import service.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TermDepositsPanel extends JPanel {

    private static final Color NAVY = new Color(14, 35, 63);
    private final HesapService hesapService = new HesapService();
    private final int aktifKullaniciId;

    public TermDepositsPanel() {
        aktifKullaniciId = Session.getAktifKullanici() == null
                ? 1
                : Session.getAktifKullanici().getId();
        setLayout(new BorderLayout());
        add(new SidebarPanel("Hesaplarım"), BorderLayout.WEST);
        add(createContent(), BorderLayout.CENTER);
    }

    private JPanel createContent() {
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
        content.add(
                new AccountsHeaderPanel("Vadeli Mevduatlarım"),
                BorderLayout.NORTH
        );
        content.add(createBody(), BorderLayout.CENTER);
        return content;
    }

    private JPanel createBody() {
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(32, 40, 40, 40));
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        body.add(createSectionHeader());
        body.add(Box.createVerticalStrut(16));
        body.add(createTable());
        return body;
    }

    private JPanel createSectionHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JPanel accent = new JPanel();
        accent.setPreferredSize(new Dimension(4, 20));
        accent.setBackground(NAVY);

        JLabel title = new JLabel("Vadeli Mevduatlarım");
        title.setFont(new Font("Inter", Font.BOLD, 18));
        title.setForeground(NAVY);

        header.add(accent, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);
        return header;
    }

    private JPanel createTable() {
        JPanel table = new JPanel(new BorderLayout());
        table.setPreferredSize(new Dimension(0, 260));
        table.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        table.setBackground(new Color(250, 249, 243));
        table.setBorder(BorderFactory.createLineBorder(
                new Color(226, 230, 228)
        ));

        JPanel header = new JPanel(new GridLayout(1, 5));
        header.setPreferredSize(new Dimension(0, 44));
        header.setBackground(NAVY);

        header.add(createHeaderLabel("Vadeli TL Hesaplarım"));
        header.add(createHeaderLabel("IBAN"));
        header.add(createHeaderLabel("Faiz oranı"));
        header.add(createHeaderLabel("Vade bitişi"));
        header.add(createHeaderLabel("Vade sonu tutarı"));

        table.add(header, BorderLayout.NORTH);
        table.add(createRows(), BorderLayout.CENTER);
        return table;
    }

    private JPanel createRows() {
        List<Hesap> hesaplar = hesapService.hesaplariGetir(aktifKullaniciId);
        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));

        boolean found = false;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        for (Hesap hesap : hesaplar) {
            if (hesap instanceof VadeliHesap vadeli) {
                found = true;
                JPanel row = new JPanel(new GridLayout(1, 5));
                row.setOpaque(false);
                row.setPreferredSize(new Dimension(0, 58));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
                row.setBorder(BorderFactory.createMatteBorder(
                        0, 0, 1, 0, new Color(225, 225, 225)
                ));

                double vadeSonuTutar = vadeli.getBakiye()
                        + (vadeli.getBakiye() * vadeli.getFaizOrani() / 100.0
                        * vadeli.getVadeSuresi() / 365.0);
                String vadeBitisi = LocalDate.now()
                        .plusDays(vadeli.getVadeSuresi())
                        .format(formatter);

                row.add(createCellLabel("Vadeli " + vadeli.getParaBirimi() + " Mevduatım"));
                row.add(createCellLabel(vadeli.getIban()));
                row.add(createCellLabel(String.format("%%%.2f", vadeli.getFaizOrani())));
                row.add(createCellLabel(vadeBitisi));
                row.add(createCellLabel(String.format("%.2f %s",
                        vadeSonuTutar, vadeli.getParaBirimi())));
                rows.add(row);
            }
        }

        if (!found) {
            JPanel emptyBody = new JPanel(new GridBagLayout());
            emptyBody.setOpaque(false);
            JLabel empty = new JLabel("Henüz vadeli mevduat hesabı bulunmuyor");
            empty.setFont(new Font("Inter", Font.PLAIN, 14));
            empty.setForeground(new Color(95, 107, 102));
            emptyBody.add(empty);
            rows.add(emptyBody);
        }

        return rows;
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
