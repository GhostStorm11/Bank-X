package view;

import model.Hesap;
import model.Islem;
import model.Kart;
import model.KayitliAlici;
import model.Kullanici;
import model.VadeliHesap;
import model.Yatirim;
import service.HesapService;
import service.IslemService;
import service.KartService;
import service.KayitliAliciService;
import service.Session;
import service.YatirimService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HomePanel extends JPanel {
    private final Kullanici aktifKullanici;
    private final List<Hesap> hesaplar;
    private final List<Kart> kartlar;
    private final List<Islem> islemler;
    private final List<KayitliAlici> kayitliAlicilar;
    private final List<Yatirim> yatirimlar;

    public HomePanel() {
        aktifKullanici = Session.getAktifKullanici();
        int kullaniciId = aktifKullanici == null ? 1 : aktifKullanici.getId();
        hesaplar = new HesapService().hesaplariGetir(kullaniciId);
        kartlar = new KartService().kartlariGetir(kullaniciId);
        islemler = new IslemService().islemleriGetir(kullaniciId);
        kayitliAlicilar = new KayitliAliciService().alicilariGetir(kullaniciId);
        yatirimlar = new YatirimService().yatirimlariGetir(kullaniciId);

        setLayout(new BorderLayout());
        add(new SidebarPanel(), BorderLayout.WEST);
        add(createContentPanel(), BorderLayout.CENTER);
    }

    private JPanel createContentPanel() {
        JPanel contentPanel = new JPanel(new BorderLayout()) {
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
        contentPanel.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setPreferredSize(new Dimension(0, 80));
        header.setBackground(new Color(220, 220, 220));
        header.setBorder(new EmptyBorder(20, 40, 20, 40));

        JLabel title = new JLabel("Ana Sayfa");
        title.setFont(new Font("Inter", Font.BOLD, 24));
        title.setForeground(new Color(34, 34, 34));

        JLabel userInfo = new JLabel(NavigationManager.getUserInfoText());
        userInfo.setFont(new Font("Inter", Font.PLAIN, 14));
        userInfo.setForeground(new Color(31, 28, 28));

        header.add(title, BorderLayout.WEST);
        header.add(userInfo, BorderLayout.EAST);
        contentPanel.add(header, BorderLayout.NORTH);

        JPanel dashboard = new JPanel();
        dashboard.setOpaque(false);
        dashboard.setBorder(new EmptyBorder(24, 40, 30, 40));
        dashboard.setLayout(new BoxLayout(dashboard, BoxLayout.Y_AXIS));

        dashboard.add(createTotalAssetsPanel());
        dashboard.add(Box.createVerticalStrut(24));
        dashboard.add(createSectionHeader("Hesaplarım"));
        dashboard.add(Box.createVerticalStrut(12));
        dashboard.add(createAccountsPanel());
        dashboard.add(Box.createVerticalStrut(24));
        dashboard.add(createActivityAndCardPanel());
        dashboard.add(Box.createVerticalStrut(24));
        dashboard.add(createRecipientsPanel());

        JScrollPane scrollPane = new JScrollPane(dashboard);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        return contentPanel;
    }

    private JPanel createTotalAssetsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(0, 96));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        panel.setBackground(new Color(221, 221, 221));
        panel.setBorder(new EmptyBorder(16, 28, 16, 28));

        JPanel accent = new JPanel();
        accent.setPreferredSize(new Dimension(6, 0));
        accent.setBackground(new Color(14, 35, 63));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBorder(new EmptyBorder(0, 14, 0, 0));

        JLabel title = new JLabel("Toplam Varlığım");
        title.setFont(new Font("Inter", Font.PLAIN, 15));
        title.setForeground(new Color(95, 107, 102));

        double toplamTRY = calculateTotalAssetsInTry();
        double toplamUSD = toplamTRY / 51.00;
        JLabel value = new JLabel(String.format("%.2f TL  |  $%.2f USD", toplamTRY, toplamUSD));
        value.setFont(new Font("Inter", Font.BOLD, 24));
        value.setForeground(new Color(14, 35, 63));

        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(value);

        JLabel description = new JLabel("Vadesiz, vadeli ve yatırım varlıklarınızın toplamı");
        description.setFont(new Font("Inter", Font.PLAIN, 14));
        description.setForeground(new Color(95, 107, 102));

        panel.add(accent, BorderLayout.WEST);
        panel.add(textPanel, BorderLayout.CENTER);
        panel.add(description, BorderLayout.EAST);

        return panel;
    }

    private double calculateTotalAssetsInTry() {
        double totalTry = 0.0;
        for (Hesap hesap : hesaplar) {
            totalTry += hesap.getBakiye() * currencyRateToTry(hesap.getParaBirimi());
        }
        for (Yatirim yatirim : yatirimlar) {
            double birimFiyat = yatirim.getGuncelFiyat() > 0
                    ? yatirim.getGuncelFiyat()
                    : yatirim.getAlisFiyati();
            totalTry += yatirim.getMiktar() * birimFiyat;
        }
        return totalTry;
    }

    private double currencyRateToTry(String paraBirimi) {
        if (paraBirimi == null) {
            return 1.0;
        }
        return switch (paraBirimi.trim().toUpperCase()) {
            case "USD" -> 51.00;
            case "EUR" -> 55.00;
            case "GBP" -> 65.00;
            case "XAU" -> 5906.00;
            default -> 1.0;
        };
    }

    private JLabel createSectionTitle(String text) {
        JLabel title = new JLabel(text);
        title.setFont(new Font("Inter", Font.BOLD, 18));
        title.setForeground(new Color(14, 35, 63));
        return title;
    }

    private JPanel createSectionHeader(String text) {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(0, 32));
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        JPanel titleGroup = new JPanel(new BorderLayout(10, 0));
        titleGroup.setOpaque(false);

        JPanel accent = new JPanel();
        accent.setPreferredSize(new Dimension(4, 20));
        accent.setMaximumSize(new Dimension(4, 20));
        accent.setBackground(new Color(14, 35, 63));

        JPanel accentHolder = new JPanel(new GridBagLayout());
        accentHolder.setOpaque(false);
        accentHolder.setPreferredSize(new Dimension(4, 32));

        GridBagConstraints accentConstraints = new GridBagConstraints();
        accentConstraints.gridx = 0;
        accentConstraints.gridy = 0;
        accentConstraints.anchor = GridBagConstraints.NORTHWEST;
        accentHolder.add(accent, accentConstraints);

        titleGroup.add(accentHolder, BorderLayout.WEST);
        titleGroup.add(createSectionTitle(text), BorderLayout.CENTER);

        JButton viewAll = new JButton("Tümünü Gör");
        viewAll.setFont(new Font("Inter", Font.BOLD, 12));
        viewAll.setBackground(new Color(14, 35, 63));
        viewAll.setForeground(Color.WHITE);
        viewAll.setFocusPainted(false);
        viewAll.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewAll.setPreferredSize(new Dimension(108, 28));
        viewAll.addActionListener(e -> {
            switch (text) {
                case "Hesaplarım" -> NavigationManager.open(viewAll, AccountsFrame::new);
                case "Son İşlemler" -> NavigationManager.open(viewAll, TransactionsFrame::new);
                case "Kartım" -> NavigationManager.open(viewAll, () -> new CardsFrame(true));
                case "Kayıtlı Alıcılar" -> {
                    Window window = SwingUtilities.getWindowAncestor(HomePanel.this);
                    JFrame owner = window instanceof JFrame ? (JFrame) window : null;
                    new SavedRecipientsDialog(owner).setVisible(true);
                }
            }
        });

        header.add(titleGroup, BorderLayout.WEST);
        header.add(viewAll, BorderLayout.EAST);
        return header;
    }

    private JPanel createAccountsPanel() {
        JPanel accounts = new JPanel(new GridLayout(1, 2, 24, 0));
        accounts.setOpaque(false);
        accounts.setPreferredSize(new Dimension(0, 208));
        accounts.setMaximumSize(new Dimension(Integer.MAX_VALUE, 208));

        accounts.add(createAccountTable("Vadesiz TL Hesaplarım", false));
        accounts.add(createAccountTable("Vadeli TL Mevduatlarım", true));

        return accounts;
    }

    private JPanel createAccountTable(String titleText, boolean vadeli) {
        JPanel table = new JPanel(new BorderLayout());
        table.setBackground(new Color(250, 249, 243));
        table.setBorder(BorderFactory.createLineBorder(
                new Color(226, 230, 228)
        ));

        JPanel header = new JPanel(new GridLayout(1, 3));
        header.setPreferredSize(new Dimension(0, 40));
        header.setBackground(new Color(14, 35, 63));

        header.add(createTableHeaderLabel(titleText));
        header.add(createTableHeaderLabel("IBAN"));
        header.add(createTableHeaderLabel("Bakiye"));

        table.add(header, BorderLayout.NORTH);
        table.add(createAccountRows(vadeli), BorderLayout.CENTER);

        return table;
    }

    private JPanel createAccountRows(boolean vadeli) {
        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        boolean found = false;

        for (Hesap hesap : hesaplar) {
            boolean isVadeli = hesap instanceof VadeliHesap;
            if (isVadeli == vadeli) {
                JPanel row = new JPanel(new GridLayout(1, 3));
                row.setOpaque(false);
                row.setPreferredSize(new Dimension(0, 58));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
                String hesapAdi = vadeli
                        ? "Vadeli " + hesap.getParaBirimi() + " Mevduatım"
                        : "Vadesiz " + hesap.getParaBirimi() + " Hesabım";
                row.add(createTableCell(hesapAdi));
                row.add(createTableCell(hesap.getIban()));
                row.add(createTableCell(String.format("%.2f %s",
                        hesap.getBakiye(), hesap.getParaBirimi())));
                rows.add(row);
                found = true;
            }
        }

        if (!found) {
            JLabel empty = createTableCell("Henüz hesap bulunmuyor");
            JPanel emptyRow = new JPanel(new GridBagLayout());
            emptyRow.setOpaque(false);
            emptyRow.add(empty);
            rows.add(emptyRow);
        }
        return rows;
    }

    private JLabel createTableHeaderLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Inter", Font.PLAIN, 13));
        label.setBorder(new EmptyBorder(0, 12, 0, 8));
        return label;
    }

    private JPanel createActivityAndCardPanel() {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 220));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = 0;
        left.weightx = 0.7;
        left.weighty = 1;
        left.fill = GridBagConstraints.BOTH;
        left.insets = new Insets(0, 0, 0, 12);

        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.gridy = 0;
        right.weightx = 0.3;
        right.weighty = 1;
        right.fill = GridBagConstraints.BOTH;
        right.insets = new Insets(0, 12, 0, 0);

        row.add(createDataCard(
                "Son İşlemler",
                new String[]{"Tarih", "Açıklama", "Tutar"},
                createTransactionRows()
        ), left);

        row.add(createDataCard(
                "Kartım",
                new String[]{"Kredi Kartı", "Limit", "Borç"},
                createCardRows()
        ), right);

        return row;
    }

    private JPanel createRecipientsPanel() {
        JPanel card = new JPanel(new BorderLayout());
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(0, 236));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 236));

        JPanel titlePanel = createSectionHeader("Kayıtlı Alıcılar");

        JPanel table = new JPanel(new BorderLayout());
        table.setBackground(new Color(250, 249, 243));
        table.setBorder(BorderFactory.createLineBorder(new Color(226, 230, 228)));

        String[] headers = {"Ad Soyad", "IBAN", "İşlem"};
        JPanel header = new JPanel(new GridLayout(1, headers.length));
        header.setPreferredSize(new Dimension(0, 40));
        header.setBackground(new Color(14, 35, 63));
        for (String headerText : headers) {
            header.add(createTableHeaderLabel(headerText));
        }

        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));

        int count = Math.min(kayitliAlicilar.size(), 3);
        if (count == 0) {
            JPanel empty = new JPanel(new GridBagLayout());
            empty.setOpaque(false);
            JLabel label = new JLabel("Henüz veri bulunmuyor");
            label.setFont(new Font("Inter", Font.PLAIN, 14));
            label.setForeground(new Color(95, 107, 102));
            empty.add(label);
            rows.add(empty);
        } else {
            for (int i = 0; i < count; i++) {
                KayitliAlici alici = kayitliAlicilar.get(i);
                JPanel row = new JPanel(new GridLayout(1, 3));
                row.setOpaque(false);
                row.setPreferredSize(new Dimension(0, 48));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
                row.add(createTableCell(alici.getAdSoyad()));
                row.add(createTableCell(alici.getIban()));

                JButton repeatBtn = new JButton("Tekrar Gönder");
                repeatBtn.setFont(new Font("Inter", Font.BOLD, 12));
                repeatBtn.setBackground(new Color(14, 35, 63));
                repeatBtn.setForeground(Color.WHITE);
                repeatBtn.setFocusPainted(false);
                repeatBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                repeatBtn.setPreferredSize(new Dimension(118, 28));
                repeatBtn.addActionListener(e -> NavigationManager.open(
                        repeatBtn,
                        () -> new TransferFormFrame(alici.getAdSoyad(), alici.getIban())
                ));
                JPanel btnHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
                btnHolder.setOpaque(false);
                btnHolder.add(repeatBtn);
                row.add(btnHolder);
                rows.add(row);
            }
        }

        table.add(header, BorderLayout.NORTH);
        table.add(rows, BorderLayout.CENTER);
        card.add(titlePanel, BorderLayout.NORTH);
        card.add(table, BorderLayout.CENTER);
        return card;
    }

    private JPanel createDataCard(String titleText, String[] headers,
                                  String[][] data) {
        JPanel card = new JPanel(new BorderLayout());
        card.setOpaque(false);

        JPanel titlePanel = createSectionHeader(titleText);

        JPanel table = new JPanel(new BorderLayout());
        table.setBackground(new Color(250, 249, 243));
        table.setBorder(BorderFactory.createLineBorder(
                new Color(226, 230, 228)
        ));

        JPanel header = new JPanel(new GridLayout(1, headers.length));
        header.setPreferredSize(new Dimension(0, 40));
        header.setBackground(new Color(14, 35, 63));

        for (String headerText : headers) {
            header.add(createTableHeaderLabel(headerText));
        }

        table.add(header, BorderLayout.NORTH);
        table.add(createDataRows(data, headers.length), BorderLayout.CENTER);

        card.add(titlePanel, BorderLayout.NORTH);
        card.add(table, BorderLayout.CENTER);
        return card;
    }

    private String[][] createTransactionRows() {
        int count = Math.min(islemler.size(), 3);
        String[][] rows = new String[count][3];
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        for (int i = 0; i < count; i++) {
            Islem islem = islemler.get(i);
            rows[i][0] = islem.getTarih() == null
                    ? "-" : islem.getTarih().format(formatter);
            rows[i][1] = islem.getAciklama() == null
                    ? islem.getIslemTuru() : islem.getAciklama();
            rows[i][2] = String.format("%.2f", islem.getTutar());
        }
        return rows;
    }

    private String[][] createCardRows() {
        int count = Math.min(kartlar.size(), 2);
        String[][] rows = new String[count][3];
        for (int i = 0; i < count; i++) {
            Kart kart = kartlar.get(i);
            rows[i][0] = kart.getKartTuru() == null
                    ? "Kart" : kart.getKartTuru();
            rows[i][1] = String.format("%.2f", kart.getLimit());
            rows[i][2] = "-";
        }
        return rows;
    }

    private String[][] createRecipientRows() {
        int count = Math.min(kayitliAlicilar.size(), 3);
        String[][] rows = new String[count][3];
        for (int i = 0; i < count; i++) {
            KayitliAlici alici = kayitliAlicilar.get(i);
            rows[i][0] = alici.getAdSoyad();
            rows[i][1] = alici.getIban();
            rows[i][2] = "Tekrar Gönder";
        }
        return rows;
    }

    private JPanel createDataRows(String[][] data, int columnCount) {
        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));

        if (data.length == 0) {
            JPanel empty = new JPanel(new GridBagLayout());
            empty.setOpaque(false);
            JLabel label = new JLabel("Henüz veri bulunmuyor");
            label.setFont(new Font("Inter", Font.PLAIN, 14));
            label.setForeground(new Color(95, 107, 102));
            empty.add(label);
            rows.add(empty);
            return rows;
        }

        for (String[] values : data) {
            JPanel row = new JPanel(new GridLayout(1, columnCount));
            row.setOpaque(false);
            row.setPreferredSize(new Dimension(0, 48));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            for (String value : values) {
                row.add(createTableCell(value));
            }
            rows.add(row);
        }
        return rows;
    }

    private JLabel createTableCell(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Inter", Font.PLAIN, 13));
        label.setForeground(new Color(45, 45, 45));
        label.setBorder(new EmptyBorder(0, 12, 0, 8));
        return label;
    }
}
