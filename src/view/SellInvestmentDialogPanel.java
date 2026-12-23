package view;

import model.Hesap;
import model.Yatirim;
import service.GecersizTutarException;
import service.HesapService;
import service.Session;
import service.YatirimService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class SellInvestmentDialogPanel extends JPanel {
    private static final Color NAVY = new Color(14, 35, 63);
    private final HesapService hesapService = new HesapService();
    private final YatirimService yatirimService = new YatirimService();
    private final String assetName;
    private final String symbol;
    private final double marketPrice;
    private JTextField priceField;
    private JTextField amountField;
    private JTextField targetAccountField;
    private JTextField descriptionField;
    private JLabel saleSummary;
    private JLabel targetSummary;
    private JLabel amountSummary;
    private JLabel totalSummary;

    public SellInvestmentDialogPanel() {
        this("Amerikan Doları", "USD", 51.00);
    }

    public SellInvestmentDialogPanel(String assetName, String symbol,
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
        form.add(asset); form.add(code); form.add(Box.createVerticalStrut(24));
        form.add(row("Satış fiyatı", String.format("%.2f", marketPrice))); form.add(Box.createVerticalStrut(14));
        form.add(row("Adet", "")); form.add(Box.createVerticalStrut(14));
        form.add(row("Hedef Hesap", defaultAccountIban())); form.add(Box.createVerticalStrut(14));
        form.add(row("Açıklama (isteğe bağlı)", ""));
        form.add(Box.createVerticalGlue());
        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setOpaque(false);
        buttons.setPreferredSize(new Dimension(300, 48));
        buttons.setMaximumSize(new Dimension(300, 48));
        buttons.setAlignmentX(Component.RIGHT_ALIGNMENT);
        JButton sell = new JButton("Sat");
        sell.setBackground(NAVY); sell.setForeground(Color.WHITE); sell.setFocusPainted(false);
        sell.addActionListener(e -> sellInvestment());
        JButton cancel = new JButton("Vazgeç");
        cancel.setFocusPainted(false);
        cancel.addActionListener(e -> {
            Window w = SwingUtilities.getWindowAncestor(this);
            if (w != null) w.dispose();
        });
        buttons.add(sell); buttons.add(cancel); form.add(buttons);
        return form;
    }

    private JPanel row(String name) {
        return row(name, "Veri bekleniyor");
    }

    private JPanel row(String name, String initialValue) {
        JPanel row = new JPanel(new BorderLayout(0, 5));
        row.setOpaque(false); row.setMaximumSize(new Dimension(340, 70));
        JLabel label = new JLabel(name); label.setFont(new Font("Inter", Font.BOLD, 14));
        JTextField field = new JTextField(initialValue);
        field.setPreferredSize(new Dimension(340, 44));
        switch (name) {
            case "Satış fiyatı" -> {
                priceField = field;
                field.setEditable(false);
                addSummaryListener(field);
            }
            case "Adet" -> {
                amountField = field;
                addSummaryListener(field);
            }
            case "Hedef Hesap" -> {
                targetAccountField = field;
                field.setEditable(false);
            }
            case "Açıklama (isteğe bağlı)" -> descriptionField = field;
        }
        row.add(label, BorderLayout.NORTH); row.add(field, BorderLayout.CENTER);
        return row;
    }

    private void sellInvestment() {
        try {
            double price = Double.parseDouble(priceField.getText().trim().replace(',', '.'));
            double amount = Double.parseDouble(amountField.getText().trim().replace(',', '.'));
            if (price <= 0 || amount <= 0) {
                showError("Satış fiyatı ve adet sıfırdan büyük olmalıdır.");
                return;
            }

            int kullaniciId = Session.getAktifKullanici() == null
                    ? 1 : Session.getAktifKullanici().getId();
            Yatirim yatirim = yatirimService.yatirimBul(kullaniciId, symbol);
            if (yatirim == null) {
                showError("Satılacak " + symbol + " yatırımı bulunmuyor.");
                return;
            }
            if (amount > yatirim.getMiktar()) {
                showError("Satış adedi portföydeki miktardan fazla olamaz.");
                return;
            }

            java.util.List<Hesap> hesaplar = hesapService.hesaplariGetir(kullaniciId);
            if (hesaplar.isEmpty()) {
                showError("Hedef hesabınız bulunmuyor.");
                return;
            }

            double toplam = price * amount;
            Hesap hedefHesap = hesaplar.get(0);
            hesapService.paraYatir(toplam, hedefHesap);
            if (!yatirimService.miktarAzalt(yatirim, amount)) {
                showError("Yatırım miktarı güncellenemedi.");
                return;
            }

            JOptionPane.showMessageDialog(this,
                    "Yatırım satıldı ve tutar hesabınıza aktarıldı.",
                    "Başarılı", JOptionPane.INFORMATION_MESSAGE);
            closeDialog();
        } catch (NumberFormatException ex) {
            showError("Satış fiyatı ve adedi geçerli sayı olarak girin.");
        } catch (GecersizTutarException ex) {
            showError(ex.getMessage());
        }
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
        header.setOpaque(true); header.setBackground(NAVY); header.setForeground(Color.WHITE);
        header.setFont(new Font("Inter", Font.BOLD, 14));
        header.setBorder(new EmptyBorder(13, 16, 13, 16));
        header.setAlignmentX(Component.LEFT_ALIGNMENT); card.add(header);
        for (String text : new String[]{"Varlık", "Satış", "Hedef Hesap", "Adet", "İşlem ücreti", "Toplam"}) {
            JPanel line = new JPanel(new BorderLayout());
            line.setOpaque(false); line.setPreferredSize(new Dimension(0, 52));
            line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
            line.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(225, 225, 225)));
            JLabel left = new JLabel(text); left.setBorder(new EmptyBorder(0, 16, 0, 0));
            String initial = text.equals("Varlık") ? assetName
                    : text.equals("İşlem ücreti") ? "0.00" : "-";
            JLabel right = new JLabel(initial); right.setBorder(new EmptyBorder(0, 0, 0, 16));
            right.setFont(new Font("Inter", Font.BOLD, 13)); line.add(left, BorderLayout.WEST); line.add(right, BorderLayout.EAST); card.add(line);
            if (text.equals("Satış")) saleSummary = right;
            if (text.equals("Hedef Hesap")) targetSummary = right;
            if (text.equals("Adet")) amountSummary = right;
            if (text.equals("Toplam")) totalSummary = right;
        }
        return card;
    }

    private String defaultAccountIban() {
        int kullaniciId = Session.getAktifKullanici() == null
                ? 1 : Session.getAktifKullanici().getId();
        java.util.List<Hesap> hesaplar = hesapService.hesaplariGetir(kullaniciId);
        return hesaplar.isEmpty() ? "Hesap bulunamadı" : hesaplar.get(0).getIban();
    }

    private void addSummaryListener(JTextField field) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateSummary(); }
            public void removeUpdate(DocumentEvent e) { updateSummary(); }
            public void changedUpdate(DocumentEvent e) { updateSummary(); }
        });
    }

    private void updateSummary() {
        if (saleSummary == null || amountSummary == null) return;
        saleSummary.setText(priceField.getText());
        amountSummary.setText(amountField.getText().isBlank() ? "-" : amountField.getText());
        targetSummary.setText(targetAccountField.getText());
        try {
            double price = Double.parseDouble(priceField.getText().trim().replace(',', '.'));
            double amount = Double.parseDouble(amountField.getText().trim().replace(',', '.'));
            totalSummary.setText(String.format("%.2f", price * amount));
        } catch (NumberFormatException ex) {
            totalSummary.setText("-");
        }
    }
}
