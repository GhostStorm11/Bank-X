package view;

import dao.HesapDAO;
import dao.KartDAO;
import model.Hesap;
import model.Kart;
import service.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AccountSettingsDialogPanel extends JPanel {

    private static final Color NAVY = new Color(14, 35, 63);
    private static final Color DARK_BLUE = new Color(9, 43, 86);
    private static final Color GOLD = new Color(212, 175, 106);
    private static final Color SURFACE = new Color(250, 249, 243);

    private final KartDAO kartDAO = new KartDAO();
    private final HesapDAO hesapDAO = new HesapDAO();
    private final Kart aktifKart;
    private final Hesap aktifHesap;
    private JLabel statusLabel;

    public AccountSettingsDialogPanel() {
        this(null);
    }

    public AccountSettingsDialogPanel(Hesap seciliHesap) {
        int kullaniciId = Session.getAktifKullanici() == null
                ? 1 : Session.getAktifKullanici().getId();
        java.util.List<Kart> kartlar = kartDAO.findByKullaniciId(kullaniciId);
        java.util.List<Hesap> hesaplar = new service.HesapService()
                .hesaplariGetir(kullaniciId);
        aktifHesap = seciliHesap != null
                ? seciliHesap
                : (hesaplar.isEmpty() ? null : hesaplar.get(0));
        Kart eslesenKart = null;
        if (aktifHesap != null) {
            for (Kart k : kartlar) {
                if (k.getHesapId() == aktifHesap.getId()) {
                    eslesenKart = k;
                    break;
                }
            }
        }
        aktifKart = eslesenKart;

        setLayout(new BorderLayout());
        add(createTopPanel(), BorderLayout.NORTH);
        add(createBodyWrapper(), BorderLayout.CENTER);
    }

    private JPanel createTopPanel() {
        JPanel top = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(
                        0, 0, DARK_BLUE,
                        getWidth(), getHeight(), new Color(1, 3, 5)
                ));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        top.setBorder(new EmptyBorder(20, 28, 20, 28));

        JButton back = new JButton("‹ Geri");
        back.setFont(new Font("Inter", Font.BOLD, 14));
        back.setForeground(GOLD);
        back.setBorderPainted(false);
        back.setContentAreaFilled(false);
        back.setFocusPainted(false);
        back.setCursor(new Cursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> {
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window != null) {
                window.dispose();
            }
        });

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Vadesiz Hesap Ayarları");
        title.setFont(new Font("Inter", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        JLabel description = new JLabel("Hesabınızın kullanım ve güvenlik ayarlarını yönetin");
        description.setFont(new Font("Inter", Font.PLAIN, 13));
        description.setForeground(new Color(205, 214, 226));

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(description);

        top.add(back, BorderLayout.WEST);
        top.add(titlePanel, BorderLayout.CENTER);

        return top;
    }

    private JPanel createBodyWrapper() {
        JPanel wrapper = new JPanel(new BorderLayout()) {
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
        wrapper.setBorder(new EmptyBorder(16, 26, 20, 26));
        JScrollPane scroll = new JScrollPane(createSettingsContent());
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createSettingsContent() {
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        content.add(createAccountSummary());
        content.add(Box.createVerticalStrut(14));
        content.add(createSectionHeader("Hesap ayarları"));
        content.add(Box.createVerticalStrut(8));
        content.add(createSettingsCard());

        return content;
    }

    private JPanel createAccountSummary() {
        JPanel summary = new JPanel(new BorderLayout());
        summary.setBackground(SURFACE);
        summary.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 222)),
                new EmptyBorder(12, 18, 12, 18)
        ));
        summary.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));

        JPanel leftGroup = new JPanel(new BorderLayout(14, 0));
        leftGroup.setOpaque(false);

        JPanel accent = new JPanel();
        accent.setPreferredSize(new Dimension(5, 0));
        accent.setBackground(NAVY);
        leftGroup.add(accent, BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        String accountName = aktifHesap == null
                ? "Vadesiz Hesabım"
                : "Vadesiz " + aktifHesap.getParaBirimi() + " Hesabım";
        JLabel name = new JLabel(accountName);
        name.setFont(new Font("Inter", Font.BOLD, 16));
        name.setForeground(NAVY);

        String ibanText = aktifHesap == null
                ? "IBAN bulunamadı"
                : aktifHesap.getIban() + "  |  Bakiye: "
                + String.format("%.2f %s", aktifHesap.getBakiye(), aktifHesap.getParaBirimi());
        JLabel iban = new JLabel(ibanText);
        iban.setFont(new Font("Inter", Font.PLAIN, 13));
        iban.setForeground(new Color(95, 107, 102));

        info.add(name);
        info.add(Box.createVerticalStrut(4));
        info.add(iban);
        leftGroup.add(info, BorderLayout.CENTER);

        statusLabel = new JLabel();
        statusLabel.setFont(new Font("Inter", Font.BOLD, 14));
        updateStatusLabel();

        summary.add(leftGroup, BorderLayout.CENTER);
        summary.add(statusLabel, BorderLayout.EAST);
        return summary;
    }

    private void updateStatusLabel() {
        if (statusLabel == null) {
            return;
        }
        boolean frozen = aktifHesap != null && aktifHesap.isDonduruldu();
        statusLabel.setText(frozen ? "● Dondurulmuş" : "● Aktif");
        statusLabel.setForeground(frozen
                ? new Color(185, 48, 48)
                : new Color(38, 112, 67));
    }

    private JPanel createSectionHeader(String text) {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

        JPanel accent = new JPanel();
        accent.setPreferredSize(new Dimension(4, 20));
        accent.setMaximumSize(new Dimension(4, 20));
        accent.setBackground(NAVY);

        JLabel title = new JLabel(text);
        title.setFont(new Font("Inter", Font.BOLD, 17));
        title.setForeground(NAVY);

        header.add(accent, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);
        return header;
    }

    private JPanel createSettingsCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 222)),
                new EmptyBorder(4, 20, 4, 20)
        ));

        card.add(createSettingRow(
                "Hesabı geçici olarak dondur",
                "Hesabı geçici olarak kullanıma kapat",
                "Aç / Kapat",
                false
        ));
        card.add(createSettingRow(
                "Kart şifresini değiştir",
                "Kart şifrenizi güvenli şekilde güncelleyin",
                "Düzenle",
                false
        ));
        card.add(createSettingRow(
                "İnternetten alışveriş",
                "İnternet üzerinden yapılan alışverişleri yönet",
                "Aç / Kapat",
                false
        ));
        card.add(createSettingRow(
                "Yurt dışı ödeme",
                "Yurt dışı kullanımlarını yönet",
                "Aç / Kapat",
                false
        ));
        card.add(createSettingRow(
                "Temassız ödeme",
                "Temassız ödeme özelliğini yönet",
                "Aç / Kapat",
                false
        ));
        card.add(createSettingRow(
                "Günlük alışveriş limiti",
                "Günlük alışveriş limitinizi yönetin",
                "Düzenle",
                false
        ));
        card.add(createSettingRow(
                "Günlük ATM çekim limiti",
                "Günlük ATM çekim limitinizi yönetin",
                "Düzenle",
                true
        ));

        return card;
    }

    private JPanel createSettingRow(
            String titleText,
            String descriptionText,
            String actionText,
            boolean isLast
    ) {
        JPanel row = new JPanel(new BorderLayout(16, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 52));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        if (!isLast) {
            row.setBorder(BorderFactory.createMatteBorder(
                    0, 0, 1, 0, new Color(225, 225, 225)
            ));
        }

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setBorder(new EmptyBorder(7, 0, 7, 0));

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Inter", Font.BOLD, 14));
        title.setForeground(new Color(34, 34, 34));

        JLabel description = new JLabel(descriptionText);
        description.setFont(new Font("Inter", Font.PLAIN, 12));
        description.setForeground(new Color(95, 107, 102));

        text.add(title);
        text.add(Box.createVerticalStrut(3));
        text.add(description);

        row.add(text, BorderLayout.CENTER);

        if ("Aç / Kapat".equals(actionText)) {
            row.add(createToggleButton(titleText), BorderLayout.EAST);
        } else {
            JButton action = new JButton(actionText);
            action.setFont(new Font("Inter", Font.BOLD, 12));
            action.setForeground(NAVY);
            action.setBackground(new Color(232, 236, 241));
            action.setFocusPainted(false);
            action.setCursor(new Cursor(Cursor.HAND_CURSOR));
            action.setPreferredSize(new Dimension(88, 32));
            action.addActionListener(e -> {
                Window window = SwingUtilities.getWindowAncestor(
                        AccountSettingsDialogPanel.this);
                JFrame owner = window instanceof JFrame ? (JFrame) window : null;
                if (titleText.equals("Kart şifresini değiştir")) {
                    new CardPasswordDialog(owner).setVisible(true);
                } else {
                    new DailyLimitsDialog(owner).setVisible(true);
                }
            });
            JPanel btnHolder = new JPanel(new GridBagLayout());
            btnHolder.setOpaque(false);
            btnHolder.add(action);
            row.add(btnHolder, BorderLayout.EAST);
        }

        return row;
    }

    private JToggleButton createToggleButton(String titleText) {
        JToggleButton toggle = new JToggleButton();

        toggle.setIcon(loadToggleIcon("icons/kapat.png"));
        toggle.setSelectedIcon(loadToggleIcon("icons/kapat@2x.png"));
        toggle.setBorderPainted(false);
        toggle.setContentAreaFilled(false);
        toggle.setFocusPainted(false);
        toggle.setRolloverEnabled(false);
        toggle.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toggle.setPreferredSize(new Dimension(64, 32));
        toggle.setMinimumSize(new Dimension(64, 32));
        toggle.setMaximumSize(new Dimension(64, 32));

        String feature = featureColumn(titleText);
        if (titleText.equals("Hesabı geçici olarak dondur") && aktifHesap != null) {
            toggle.setSelected(aktifHesap.isDonduruldu());
            toggle.addActionListener(e -> {
                boolean selected = toggle.isSelected();
                if (hesapDAO.updateDonduruldu(aktifHesap.getId(), selected)) {
                    aktifHesap.setDonduruldu(selected);
                    updateStatusLabel();
                }
            });
        } else if (aktifKart != null && feature != null) {
            toggle.setSelected(featureValue(feature));
            toggle.addActionListener(e -> kartDAO.updateFeature(
                    aktifKart.getId(), feature, toggle.isSelected()));
        } else {
            toggle.setEnabled(false);
        }

        return toggle;
    }

    private String featureColumn(String title) {
        switch (title) {
            case "İnternetten alışveriş": return "internet_alisveris";
            case "Yurt dışı ödeme": return "yurtdisi_odeme";
            case "Temassız ödeme": return "temassiz_odeme";
            default: return null;
        }
    }

    private boolean featureValue(String feature) {
        switch (feature) {
            case "internet_alisveris": return aktifKart.isInternetAlisveris();
            case "yurtdisi_odeme": return aktifKart.isYurtdisiOdeme();
            case "temassiz_odeme": return aktifKart.isTemassizOdeme();
            default: return false;
        }
    }

    private ImageIcon loadToggleIcon(String path) {
        ImageIcon original = new ImageIcon(path);
        Image scaled = original.getImage().getScaledInstance(
                64,
                32,
                Image.SCALE_SMOOTH
        );
        return new ImageIcon(scaled);
    }
}
