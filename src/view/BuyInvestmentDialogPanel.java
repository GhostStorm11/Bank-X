package view;

import model.Hesap;
import model.Yatirim;
import service.GecersizTutarException;
import service.HesapService;
import service.Session;
import service.YetersizBakiyeException;
import service.YatirimService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class BuyInvestmentDialogPanel extends JPanel {

    private static final Color NAVY = new Color(14, 35, 63);
    private final HesapService hesapService = new HesapService();
    private final YatirimService yatirimService = new YatirimService();
    private final String assetName;
    private final String symbol;
    private final double marketPrice;
    private JTextField priceField;
    private JTextField amountField;
    private JTextField sourceAccountField;
    private JTextField descriptionField;
    private JLabel priceSummary;
    private JLabel sourceSummary;
    private JLabel amountSummary;
    private JLabel feeSummary;
    private JLabel totalSummary;

    public BuyInvestmentDialogPanel() {
        this("Amerikan Doları", "USD", 51.00);
    }

    public BuyInvestmentDialogPanel(String assetName, String symbol,
                                    double marketPrice) {
        this.assetName = assetName;
        this.symbol = symbol;
        this.marketPrice = marketPrice;
        setLayout(new BorderLayout());
        setBackground(new Color(250, 249, 243));
        setBorder(new EmptyBorder(24, 23, 24, 23));

        add(createForm(), BorderLayout.WEST);
        add(createSummary(), BorderLayout.EAST);
        updateSummary();
    }

    private JPanel createForm() {
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setPreferredSize(new Dimension(420, 480));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel asset = new JLabel(assetName);
        asset.setFont(new Font("Inter", Font.BOLD, 20));
        asset.setForeground(NAVY);

        JLabel code = new JLabel(symbol);
        code.setFont(new Font("Inter", Font.PLAIN, 14));
        code.setForeground(new Color(95, 107, 102));

        form.add(asset);
        form.add(code);
        form.add(Box.createVerticalStrut(24));
        form.add(createValueRow("Alış", String.format("%.2f", marketPrice)));
        form.add(Box.createVerticalStrut(14));
        form.add(createValueRow("Adet", ""));
        form.add(Box.createVerticalStrut(14));
        form.add(createValueRow("Kaynak Hesap", defaultAccountIban()));
        form.add(Box.createVerticalStrut(14));
        form.add(createValueRow("Açıklama (isteğe bağlı)", ""));
        form.add(Box.createVerticalStrut(20));

        JLabel note = new JLabel("Kur 30 saniye boyunca geçerlidir.");
        note.setFont(new Font("Inter", Font.PLAIN, 12));
        note.setForeground(new Color(95, 107, 102));
        form.add(note);
        form.add(Box.createVerticalGlue());

        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setOpaque(false);
        buttons.setPreferredSize(new Dimension(300, 48));
        buttons.setMinimumSize(new Dimension(300, 48));
        buttons.setMaximumSize(new Dimension(300, 48));
        buttons.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JButton cancel = new JButton("Vazgeç");
        cancel.setPreferredSize(new Dimension(140, 48));
        cancel.setFocusPainted(false);
        cancel.addActionListener(e -> {
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window != null) {
                window.dispose();
            }
        });

        JButton buy = new JButton("Satın Al");
        buy.setPreferredSize(new Dimension(148, 48));
        buy.setBackground(NAVY);
        buy.setForeground(Color.WHITE);
        buy.setFocusPainted(false);
        buy.addActionListener(e -> buyInvestment());

        buttons.add(buy);
        buttons.add(cancel);
        form.add(buttons);
        return form;
    }

    private JPanel createValueRow(String labelText, String valueText) {
        JPanel row = new JPanel(new BorderLayout(0, 5));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(340, 70));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Inter", Font.BOLD, 14));
        row.add(label, BorderLayout.NORTH);

        JTextField field = new JTextField(valueText);
        field.setPreferredSize(new Dimension(340, 44));
        switch (labelText) {
            case "Alış" -> {
                priceField = field;
                field.setEditable(false);
                addSummaryListener(field);
            }
            case "Adet" -> { amountField = field; addSummaryListener(field); }
            case "Kaynak Hesap" -> {
                sourceAccountField = field;
                field.setEditable(false);
            }
            case "Açıklama (isteğe bağlı)" -> descriptionField = field;
        }
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private void buyInvestment() {
        try {
            double price = Double.parseDouble(priceField.getText().trim().replace(',', '.'));
            double amount = Double.parseDouble(amountField.getText().trim().replace(',', '.'));
            if (price <= 0 || amount <= 0) {
                showError("Alış fiyatı ve adet sıfırdan büyük olmalıdır.");
                return;
            }

            int kullaniciId = Session.getAktifKullanici() == null
                    ? 1 : Session.getAktifKullanici().getId();
            java.util.List<Hesap> hesaplar = hesapService.hesaplariGetir(kullaniciId);
            if (hesaplar.isEmpty()) {
                showError("Kaynak hesabınız bulunmuyor.");
                return;
            }
            Hesap kaynakHesap = hesaplar.get(0);
            double toplam = price * amount;
            hesapService.paraCek(toplam, kaynakHesap);

            Yatirim yatirim = new Yatirim();
            yatirim.setKullaniciId(kullaniciId);
            yatirim.setYatirimTuru("DÖVİZ");
            yatirim.setSembol(symbol);
            yatirim.setMiktar(amount);
            yatirim.setAlisFiyati(price);
            yatirim.setGuncelFiyat(price);

            if (yatirimService.yatirimEkle(yatirim)) {
                JOptionPane.showMessageDialog(this,
                        "Yatırım portföye eklendi.",
                        "Başarılı", JOptionPane.INFORMATION_MESSAGE);
                closeDialog();
            } else {
                hesapService.paraYatir(toplam, kaynakHesap);
                showError("Yatırım kaydedilemedi.");
            }
        } catch (NumberFormatException ex) {
            showError("Alış fiyatı ve adedi geçerli sayı olarak girin.");
        } catch (GecersizTutarException | YetersizBakiyeException ex) {
            showError(ex.getMessage());
        }
    }

    private String defaultAccountIban() {
        int kullaniciId = Session.getAktifKullanici() == null
                ? 1 : Session.getAktifKullanici().getId();
        java.util.List<Hesap> hesaplar = hesapService.hesaplariGetir(kullaniciId);
        return hesaplar.isEmpty() ? "Hesap bulunamadı" : hesaplar.get(0).getIban();
    }

    private void closeDialog() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) window.dispose();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message,
                "İşlem hatası", JOptionPane.ERROR_MESSAGE);
    }

    private JPanel createSummary() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(242, 243, 242));
        card.setPreferredSize(new Dimension(386, 356));

        JLabel header = new JLabel("Özet");
        header.setOpaque(true);
        header.setBackground(NAVY);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Inter", Font.BOLD, 14));
        header.setBorder(new EmptyBorder(13, 16, 13, 16));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(header);

        card.add(createSummaryRow("Varlık"));
        card.add(createSummaryRow("Alış"));
        card.add(createSummaryRow("Kaynak Hesap"));
        card.add(createSummaryRow("Adet"));
        card.add(createSummaryRow("İşlem ücreti"));
        card.add(createSummaryRow("Toplam"));
        return card;
    }

    private JPanel createSummaryRow(String labelText) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 52));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        row.setBorder(BorderFactory.createMatteBorder(
                0, 0, 1, 0, new Color(225, 225, 225)
        ));

        JLabel label = new JLabel(labelText);
        label.setBorder(new EmptyBorder(0, 16, 0, 0));
        JLabel value = new JLabel("Veri bekleniyor");
        value.setBorder(new EmptyBorder(0, 0, 0, 16));
        value.setFont(new Font("Inter", Font.BOLD, 13));

        switch (labelText) {
            case "Alış" -> priceSummary = value;
            case "Kaynak Hesap" -> sourceSummary = value;
            case "Adet" -> amountSummary = value;
            case "İşlem ücreti" -> feeSummary = value;
            case "Toplam" -> totalSummary = value;
        }

        row.add(label, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        return row;
    }

    private void addSummaryListener(JTextField field) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateSummary(); }
            public void removeUpdate(DocumentEvent e) { updateSummary(); }
            public void changedUpdate(DocumentEvent e) { updateSummary(); }
        });
    }

    private void updateSummary() {
        if (priceSummary == null || amountSummary == null) return;
        priceSummary.setText(priceField.getText());
        amountSummary.setText(amountField.getText());
        sourceSummary.setText(sourceAccountField.getText());
        feeSummary.setText("0.00");
        try {
            double price = Double.parseDouble(priceField.getText().trim().replace(',', '.'));
            double amount = Double.parseDouble(amountField.getText().trim().replace(',', '.'));
            totalSummary.setText(String.format("%.2f", price * amount));
        } catch (NumberFormatException ex) {
            totalSummary.setText("-");
        }
    }
}
