package view;

import model.Hesap;
import model.Islem;
import model.VadeliHesap;
import model.VadesizHesap;
import service.GecersizTutarException;
import service.HesapService;
import service.IslemService;
import service.Session;
import service.YetersizBakiyeException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

public class AccountCreationPanel extends JPanel {

    private static final Color NAVY = new Color(14, 35, 63);
    private static final Color SURFACE = new Color(242, 243, 242);

    private final boolean termAccount;
    private final int aktifKullaniciId;
    private final HesapService hesapService = new HesapService();
    private final IslemService islemService = new IslemService();
    private final String olusturulacakIban = generateIban();

    private JTextField hesapAdiField;
    private JTextField aciklamaField;

    // Vadesiz alanları
    private JComboBox<String> paraBirimiCombo;
    private JLabel vadesizParaBirimiValue;
    private JLabel vadesizAcilisBakiyeValue;

    // Vadeli alanları
    private JComboBox<Hesap> kaynakHesapCombo;
    private JTextField tutarField;
    private JButton[] vadeButtons;
    private int selectedVadeSuresi = 32;
    private double selectedFaizOrani = 42.0;
    private JLabel faizOraniValue;
    private JLabel vadeSuresiValue;
    private JLabel vadeBitisiValue;
    private JLabel yatirilacakTutarValue;
    private JLabel vadeSonuTutariValue;

    public AccountCreationPanel(boolean termAccount) {
        this.termAccount = termAccount;
        this.aktifKullaniciId = Session.getAktifKullanici() == null
                ? 1
                : Session.getAktifKullanici().getId();

        setLayout(new BorderLayout());
        add(new SidebarPanel("Hesaplarım"), BorderLayout.WEST);
        add(createContent(termAccount), BorderLayout.CENTER);

        if (termAccount) {
            updateTermSummary();
        } else {
            updateCheckingSummary();
        }
    }

    private JPanel createContent(boolean termAccount) {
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

        String activeTab = termAccount
                ? "Vadeli Hesap Oluştur"
                : "Vadesiz Hesap Oluştur";

        content.add(new AccountsHeaderPanel(activeTab), BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(createFormArea(termAccount));
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        content.add(scrollPane, BorderLayout.CENTER);
        return content;
    }

    private JPanel createFormArea(boolean termAccount) {
        JPanel area = new JPanel(new GridBagLayout());
        area.setOpaque(false);
        area.setBorder(new EmptyBorder(32, 32, 40, 32));

        GridBagConstraints formConstraints = new GridBagConstraints();
        formConstraints.gridx = 0;
        formConstraints.gridy = 0;
        formConstraints.weightx = 0.60;
        formConstraints.weighty = 1.0;
        formConstraints.fill = GridBagConstraints.HORIZONTAL;
        formConstraints.anchor = GridBagConstraints.NORTHWEST;
        formConstraints.insets = new Insets(0, 0, 0, 24);
        area.add(createFormCard(termAccount), formConstraints);

        GridBagConstraints summaryConstraints = new GridBagConstraints();
        summaryConstraints.gridx = 1;
        summaryConstraints.gridy = 0;
        summaryConstraints.weightx = 0.40;
        summaryConstraints.weighty = 1.0;
        summaryConstraints.fill = GridBagConstraints.HORIZONTAL;
        summaryConstraints.anchor = GridBagConstraints.NORTHWEST;
        area.add(createSummaryCard(termAccount), summaryConstraints);

        return area;
    }

    private JPanel createFormCard(boolean termAccount) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(SURFACE);
        card.setBorder(new EmptyBorder(24, 24, 24, 24));

        hesapAdiField = new JTextField();
        card.add(wrapField("Hesap adı", hesapAdiField));
        card.add(Box.createVerticalStrut(20));

        if (termAccount) {
            kaynakHesapCombo = createSourceAccountCombo();
            card.add(wrapField("Kaynak hesap", kaynakHesapCombo));
            card.add(Box.createVerticalStrut(20));

            tutarField = new JTextField();
            tutarField.getDocument().addDocumentListener(new DocumentListener() {
                @Override public void insertUpdate(DocumentEvent e) { updateTermSummary(); }
                @Override public void removeUpdate(DocumentEvent e) { updateTermSummary(); }
                @Override public void changedUpdate(DocumentEvent e) { updateTermSummary(); }
            });
            card.add(wrapField("Yatırılacak tutar", tutarField));
            card.add(Box.createVerticalStrut(20));

            card.add(createMaturityChoices());
            card.add(Box.createVerticalStrut(20));

            aciklamaField = new JTextField();
            card.add(wrapField("Hesap açıklaması (isteğe bağlı)", aciklamaField));
        } else {
            paraBirimiCombo = new JComboBox<>(new String[]{"TRY", "USD", "EUR"});
            paraBirimiCombo.setFont(new Font("Inter", Font.PLAIN, 14));
            paraBirimiCombo.setBackground(Color.WHITE);
            paraBirimiCombo.addActionListener(e -> updateCheckingSummary());
            card.add(wrapField("Para birimi", paraBirimiCombo));
            card.add(Box.createVerticalStrut(20));

            aciklamaField = new JTextField();
            card.add(wrapField("Hesap açıklaması (isteğe bağlı)", aciklamaField));
        }

        card.add(Box.createVerticalStrut(24));
        card.add(createButtons());
        return card;
    }

    private JComboBox<Hesap> createSourceAccountCombo() {
        List<Hesap> hesaplar = hesapService.hesaplariGetir(aktifKullaniciId);
        DefaultComboBoxModel<Hesap> model = new DefaultComboBoxModel<>();
        for (Hesap hesap : hesaplar) {
            if (hesap instanceof VadesizHesap && !hesap.isDonduruldu()) {
                model.addElement(hesap);
            }
        }
        JComboBox<Hesap> combo = new JComboBox<>(model);
        combo.setFont(new Font("Inter", Font.PLAIN, 14));
        combo.setBackground(Color.WHITE);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Hesap h) {
                    setText(String.format("Vadesiz %s Hesabım - %s (%.2f %s)",
                            h.getParaBirimi(), h.getIban(), h.getBakiye(), h.getParaBirimi()));
                } else if (value == null) {
                    setText("Kullanılabilir vadesiz hesap bulunmuyor");
                }
                return this;
            }
        });
        combo.addActionListener(e -> updateTermSummary());
        return combo;
    }

    private JPanel createMaturityChoices() {
        JPanel choices = new JPanel(new BorderLayout(0, 6));
        choices.setOpaque(false);
        choices.setAlignmentX(Component.LEFT_ALIGNMENT);
        choices.setPreferredSize(new Dimension(0, 68));
        choices.setMinimumSize(new Dimension(0, 68));
        choices.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        JLabel label = new JLabel("Vade süresi");
        label.setFont(new Font("Inter", Font.BOLD, 14));
        label.setForeground(new Color(34, 34, 34));
        choices.add(label, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(1, 3, 16, 0));
        buttons.setOpaque(false);
        buttons.setPreferredSize(new Dimension(0, 44));
        buttons.setMinimumSize(new Dimension(0, 44));
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        int[] days = {32, 46, 92};
        double[] rates = {42.0, 44.0, 46.0};
        vadeButtons = new JButton[days.length];

        for (int i = 0; i < days.length; i++) {
            int day = days[i];
            double rate = rates[i];
            JButton btn = createChoiceButton(day + " gün");
            btn.addActionListener(e -> {
                selectedVadeSuresi = day;
                selectedFaizOrani = rate;
                refreshVadeButtons();
                updateTermSummary();
            });
            vadeButtons[i] = btn;
            buttons.add(btn);
        }
        refreshVadeButtons();

        choices.add(buttons, BorderLayout.CENTER);
        return choices;
    }

    private void refreshVadeButtons() {
        if (vadeButtons == null) {
            return;
        }
        int[] days = {32, 46, 92};
        for (int i = 0; i < vadeButtons.length; i++) {
            boolean selected = days[i] == selectedVadeSuresi;
            vadeButtons[i].setBackground(selected ? NAVY : SURFACE);
            vadeButtons[i].setForeground(selected ? Color.WHITE : new Color(34, 34, 34));
        }
    }

    private JButton createChoiceButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Inter", Font.PLAIN, 14));
        button.setFocusPainted(false);
        button.setBackground(SURFACE);
        button.setPreferredSize(new Dimension(0, 44));
        return button;
    }

    private JPanel createButtons() {
        JPanel buttons = new JPanel(new GridLayout(1, 2, 16, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttons.setPreferredSize(new Dimension(0, 46));
        buttons.setMinimumSize(new Dimension(0, 46));
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        JButton create = new JButton("Hesabı Oluştur");
        create.setFont(new Font("Inter", Font.BOLD, 14));
        create.setBackground(NAVY);
        create.setForeground(Color.WHITE);
        create.setFocusPainted(false);
        create.addActionListener(e -> handleCreateAccount());

        JButton cancel = new JButton("Vazgeç");
        cancel.setFont(new Font("Inter", Font.BOLD, 14));
        cancel.setFocusPainted(false);
        cancel.addActionListener(e -> NavigationManager.open(
                cancel,
                termAccount ? TermDepositsFrame::new : AccountsFrame::new
        ));

        buttons.add(create);
        buttons.add(cancel);
        return buttons;
    }

    private JPanel wrapField(String labelText, JComponent input) {
        JPanel fieldPanel = new JPanel(new BorderLayout(0, 5));
        fieldPanel.setOpaque(false);
        fieldPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldPanel.setPreferredSize(new Dimension(0, 68));
        fieldPanel.setMinimumSize(new Dimension(0, 68));
        fieldPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Inter", Font.BOLD, 14));
        label.setForeground(new Color(34, 34, 34));

        input.setPreferredSize(new Dimension(0, 44));

        fieldPanel.add(label, BorderLayout.NORTH);
        fieldPanel.add(input, BorderLayout.CENTER);
        return fieldPanel;
    }

    private JPanel createSummaryCard(boolean termAccount) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(SURFACE);
        card.setBorder(new EmptyBorder(0, 0, 8, 0));
        card.setPreferredSize(new Dimension(460, termAccount ? 380 : 320));
        card.setMinimumSize(new Dimension(380, termAccount ? 360 : 300));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(NAVY);
        headerPanel.setPreferredSize(new Dimension(0, 50));
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel header = new JLabel("Özet");
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Inter", Font.BOLD, 16));
        header.setBorder(new EmptyBorder(0, 18, 0, 18));
        headerPanel.add(header, BorderLayout.WEST);
        card.add(headerPanel);

        if (termAccount) {
            faizOraniValue = new JLabel();
            vadeSuresiValue = new JLabel();
            vadeBitisiValue = new JLabel();
            yatirilacakTutarValue = new JLabel();
            vadeSonuTutariValue = new JLabel();

            card.add(createSummaryRow("Faiz oranı (yıllık)", faizOraniValue));
            card.add(createSummaryRow("Vade süresi", vadeSuresiValue));
            card.add(createSummaryRow("Vade bitişi", vadeBitisiValue));
            card.add(createSummaryRow("Yatırılacak tutar", yatirilacakTutarValue));
            card.add(createSummaryRow("Vade sonu tutarı", vadeSonuTutariValue));
        } else {
            vadesizParaBirimiValue = new JLabel();
            vadesizAcilisBakiyeValue = new JLabel();

            card.add(createSummaryRow("Hesap türü", new JLabel("Vadesiz Hesap")));
            card.add(createSummaryRow("Para birimi", vadesizParaBirimiValue));
            card.add(createSummaryRow("Açılış bakiyesi", vadesizAcilisBakiyeValue));
            card.add(createSummaryRow("IBAN", new JLabel(olusturulacakIban)));
        }
        return card;
    }

    private JPanel createSummaryRow(String labelText, JLabel value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setPreferredSize(new Dimension(0, 62));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        row.setBorder(BorderFactory.createMatteBorder(
                0, 0, 1, 0, new Color(225, 225, 225)
        ));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Inter", Font.PLAIN, 15));
        label.setBorder(new EmptyBorder(0, 18, 0, 0));

        value.setFont(new Font("Inter", Font.BOLD, 15));
        value.setBorder(new EmptyBorder(0, 0, 0, 18));

        row.add(label, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        return row;
    }

    private void updateCheckingSummary() {
        if (paraBirimiCombo == null) {
            return;
        }
        String paraBirimi = (String) paraBirimiCombo.getSelectedItem();
        if (paraBirimi == null) {
            paraBirimi = "TRY";
        }
        vadesizParaBirimiValue.setText(paraBirimi);
        vadesizAcilisBakiyeValue.setText("0.00 " + paraBirimi);
    }

    private void updateTermSummary() {
        if (faizOraniValue == null) {
            return;
        }
        Hesap kaynak = kaynakHesapCombo == null ? null : (Hesap) kaynakHesapCombo.getSelectedItem();
        String currency = kaynak == null ? "TRY" : kaynak.getParaBirimi();

        double tutar = 0.0;
        if (tutarField != null) {
            String text = tutarField.getText().trim().replace(',', '.');
            if (!text.isEmpty()) {
                try {
                    double parsed = Double.parseDouble(text);
                    if (parsed > 0) {
                        tutar = parsed;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }

        double vadeSonu = tutar + (tutar * selectedFaizOrani / 100.0 * selectedVadeSuresi / 365.0);
        String vadeBitisi = LocalDate.now()
                .plusDays(selectedVadeSuresi)
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));

        faizOraniValue.setText(String.format("%%%.2f", selectedFaizOrani));
        vadeSuresiValue.setText(selectedVadeSuresi + " gün");
        vadeBitisiValue.setText(vadeBitisi);
        yatirilacakTutarValue.setText(String.format("%.2f %s", tutar, currency));
        vadeSonuTutariValue.setText(String.format("%.2f %s", vadeSonu, currency));
    }

    private void handleCreateAccount() {
        String hesapAdi = hesapAdiField.getText().trim();
        if (hesapAdi.isEmpty()) {
            showError("Lütfen hesap adı girin.");
            return;
        }

        if (termAccount) {
            createTermAccount(hesapAdi);
        } else {
            createCheckingAccount();
        }
    }

    private void createCheckingAccount() {
        String paraBirimi = (String) paraBirimiCombo.getSelectedItem();
        if (paraBirimi == null || paraBirimi.isBlank()) {
            paraBirimi = "TRY";
        }

        VadesizHesap yeniHesap = new VadesizHesap();
        yeniHesap.setKullaniciId(aktifKullaniciId);
        yeniHesap.setIban(olusturulacakIban);
        yeniHesap.setBakiye(0.0);
        yeniHesap.setParaBirimi(paraBirimi);
        yeniHesap.setGunlukCekimLimiti(5000.0);

        if (hesapService.hesapEkle(yeniHesap)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vadesiz hesabınız oluşturuldu.",
                    "Başarılı",
                    JOptionPane.INFORMATION_MESSAGE
            );
            NavigationManager.open(this, AccountsFrame::new);
        } else {
            showError("Vadesiz hesap oluşturulamadı.");
        }
    }

    private void createTermAccount(String hesapAdi) {
        Hesap kaynak = (Hesap) kaynakHesapCombo.getSelectedItem();
        if (kaynak == null) {
            showError("Vadeli hesap açmak için kullanılabilir bir vadesiz hesabınız olmalıdır.");
            return;
        }

        String tutarText = tutarField.getText().trim().replace(',', '.');
        double tutar;
        try {
            tutar = Double.parseDouble(tutarText);
        } catch (NumberFormatException ex) {
            showError("Yatırılacak tutarı geçerli bir sayı olarak girin.");
            return;
        }

        VadeliHesap yeniVadeli = new VadeliHesap();
        yeniVadeli.setKullaniciId(aktifKullaniciId);
        yeniVadeli.setIban(olusturulacakIban);
        yeniVadeli.setBakiye(tutar);
        yeniVadeli.setParaBirimi(kaynak.getParaBirimi());
        yeniVadeli.setFaizOrani(selectedFaizOrani);
        yeniVadeli.setVadeSuresi(selectedVadeSuresi);

        try {
            hesapService.vadeliHesapAc(yeniVadeli, kaynak);

            Islem islem = new Islem();
            islem.setKullaniciId(aktifKullaniciId);
            islem.setHesapId(kaynak.getId());
            islem.setIslemTuru("GIDEN");
            islem.setTutar(tutar);
            String aciklama = aciklamaField.getText().trim();
            islem.setAciklama(aciklama.isEmpty()
                    ? "Vadeli hesap açılışı (" + hesapAdi + ")"
                    : aciklama);
            islemService.islemEkle(islem);

            JOptionPane.showMessageDialog(
                    this,
                    "Vadeli mevduat hesabınız oluşturuldu.",
                    "Başarılı",
                    JOptionPane.INFORMATION_MESSAGE
            );
            NavigationManager.open(this, TermDepositsFrame::new);
        } catch (GecersizTutarException | YetersizBakiyeException ex) {
            showError(ex.getMessage());
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "İşlem hatası",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private String generateIban() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder("TR");
        for (int i = 0; i < 24; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}
