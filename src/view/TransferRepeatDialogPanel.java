package view;

import model.Hesap;
import model.Islem;
import model.Transfer;
import model.VadeliHesap;
import service.GecersizTutarException;
import service.HesapService;
import service.IslemService;
import service.Session;
import service.TransferService;
import service.YetersizBakiyeException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class TransferRepeatDialogPanel extends JPanel {
    private static final Color NAVY = new Color(14, 35, 63);
    private static final Color DARK_BLUE = new Color(9, 43, 86);
    private static final Color GOLD = new Color(212, 175, 106);
    private static final Color SURFACE = new Color(250, 249, 243);

    private final Transfer transfer;
    private final HesapService hesapService = new HesapService();
    private final TransferService transferService = new TransferService();
    private final IslemService islemService = new IslemService();
    private final List<Hesap> hesaplar;

    private JTextField recipientField;
    private JTextField ibanField;
    private JComboBox<Hesap> sourceCombo;
    private JTextField amountField;
    private JTextField descriptionField;

    public TransferRepeatDialogPanel() {
        this(null);
    }

    public TransferRepeatDialogPanel(Transfer transfer) {
        this.transfer = transfer;
        int kullaniciId = Session.getAktifKullanici() == null
                ? 1 : Session.getAktifKullanici().getId();
        hesaplar = hesapService.hesaplariGetir(kullaniciId);

        setLayout(new BorderLayout());
        add(createHeader(), BorderLayout.NORTH);
        add(createBody(), BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0)) {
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
        header.setBorder(new EmptyBorder(18, 26, 18, 26));

        JButton back = new JButton("‹ Geri");
        back.setFont(new Font("Inter", Font.BOLD, 14));
        back.setForeground(GOLD);
        back.setBorderPainted(false);
        back.setContentAreaFilled(false);
        back.setFocusPainted(false);
        back.setCursor(new Cursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> disposeDialog());

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Tekrar Gönder");
        title.setFont(new Font("Inter", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Kayıtlı işlem bilgilerini kontrol edip transferi onaylayın");
        subtitle.setFont(new Font("Inter", Font.PLAIN, 13));
        subtitle.setForeground(new Color(205, 214, 226));

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(subtitle);

        header.add(back, BorderLayout.WEST);
        header.add(titlePanel, BorderLayout.CENTER);
        return header;
    }

    private JPanel createBody() {
        JPanel body = new JPanel(new GridBagLayout()) {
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
        body.setBorder(new EmptyBorder(22, 26, 24, 26));

        GridBagConstraints leftC = new GridBagConstraints();
        leftC.gridx = 0;
        leftC.gridy = 0;
        leftC.weightx = 0.62;
        leftC.weighty = 1.0;
        leftC.fill = GridBagConstraints.BOTH;
        leftC.insets = new Insets(0, 0, 0, 18);
        body.add(createFormCard(), leftC);

        GridBagConstraints rightC = new GridBagConstraints();
        rightC.gridx = 1;
        rightC.gridy = 0;
        rightC.weightx = 0.38;
        rightC.weighty = 1.0;
        rightC.fill = GridBagConstraints.HORIZONTAL;
        rightC.anchor = GridBagConstraints.NORTHWEST;
        body.add(createInfoCard(), rightC);

        return body;
    }

    private JPanel createFormCard() {
        JPanel form = new JPanel();
        form.setBackground(SURFACE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 222)),
                new EmptyBorder(20, 24, 20, 24)
        ));

        form.add(field("Alıcı adı soyadı"));
        form.add(Box.createVerticalStrut(12));
        form.add(field("IBAN"));
        form.add(Box.createVerticalStrut(12));
        form.add(sourceAccountField());
        form.add(Box.createVerticalStrut(12));
        form.add(field("Tutar"));
        form.add(Box.createVerticalStrut(12));
        form.add(field("Açıklama (isteğe bağlı)"));
        form.add(Box.createVerticalStrut(20));

        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        buttons.setPreferredSize(new Dimension(0, 44));

        JButton send = new JButton("Para Gönder");
        send.setFont(new Font("Inter", Font.BOLD, 13));
        send.setBackground(NAVY);
        send.setForeground(Color.WHITE);
        send.setFocusPainted(false);
        send.setCursor(new Cursor(Cursor.HAND_CURSOR));
        send.addActionListener(e -> sendTransfer());

        JButton cancel = new JButton("Vazgeç");
        cancel.setFont(new Font("Inter", Font.BOLD, 13));
        cancel.setBackground(new Color(232, 236, 241));
        cancel.setForeground(NAVY);
        cancel.setFocusPainted(false);
        cancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancel.addActionListener(e -> disposeDialog());

        buttons.add(send);
        buttons.add(cancel);
        form.add(buttons);
        return form;
    }

    private JPanel createInfoCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createLineBorder(new Color(220, 224, 222)));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(NAVY);
        headerPanel.setPreferredSize(new Dimension(0, 46));
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel header = new JLabel("İşlem Özeti");
        header.setFont(new Font("Inter", Font.BOLD, 15));
        header.setForeground(Color.WHITE);
        header.setBorder(new EmptyBorder(0, 16, 0, 16));
        headerPanel.add(header, BorderLayout.WEST);
        card.add(headerPanel);

        String alici = transfer != null && transfer.getAliciAdSoyad() != null
                ? transfer.getAliciAdSoyad() : "-";
        String tutar = transfer != null
                ? String.format("%.2f TL", transfer.getTutar()) : "-";

        card.add(summaryRow("Alıcı", alici, false));
        card.add(summaryRow("Tutar", tutar, false));
        card.add(summaryRow("Durum", "Otomatik dolduruldu", true));
        return card;
    }

    private JPanel summaryRow(String labelText, String valueText, boolean isLast) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setPreferredSize(new Dimension(0, 50));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        if (!isLast) {
            row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(225, 225, 225)));
        }

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Inter", Font.PLAIN, 13));
        label.setForeground(new Color(95, 107, 102));
        label.setBorder(new EmptyBorder(0, 16, 0, 0));

        JLabel value = new JLabel(valueText);
        value.setFont(new Font("Inter", Font.BOLD, 13));
        value.setForeground(NAVY);
        value.setBorder(new EmptyBorder(0, 0, 0, 16));

        row.add(label, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        return row;
    }

    private JPanel field(String labelText) {
        JPanel row = new JPanel(new BorderLayout(0, 5));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Inter", Font.BOLD, 13));
        label.setForeground(new Color(34, 34, 34));

        JTextField input = new JTextField();
        input.setFont(new Font("Inter", Font.PLAIN, 14));
        input.setPreferredSize(new Dimension(0, 38));

        switch (labelText) {
            case "Alıcı adı soyadı" -> {
                recipientField = input;
                if (transfer != null && transfer.getAliciAdSoyad() != null) {
                    input.setText(transfer.getAliciAdSoyad());
                }
            }
            case "IBAN" -> {
                ibanField = input;
                if (transfer != null && transfer.getAliciIban() != null) {
                    input.setText(transfer.getAliciIban());
                }
            }
            case "Tutar" -> {
                amountField = input;
                if (transfer != null) {
                    input.setText(String.format("%.2f", transfer.getTutar()));
                }
            }
            case "Açıklama (isteğe bağlı)" -> {
                descriptionField = input;
                if (transfer != null && transfer.getAciklama() != null) {
                    input.setText(transfer.getAciklama());
                }
            }
        }
        row.add(label, BorderLayout.NORTH);
        row.add(input, BorderLayout.CENTER);
        return row;
    }

    private JPanel sourceAccountField() {
        JPanel row = new JPanel(new BorderLayout(0, 5));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JLabel label = new JLabel("Gönderen hesap");
        label.setFont(new Font("Inter", Font.BOLD, 13));
        label.setForeground(new Color(34, 34, 34));

        sourceCombo = new JComboBox<>(hesaplar.toArray(new Hesap[0]));
        sourceCombo.setFont(new Font("Inter", Font.PLAIN, 13));
        sourceCombo.setBackground(Color.WHITE);
        sourceCombo.setPreferredSize(new Dimension(0, 38));
        sourceCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Hesap h) {
                    String tur = (h instanceof VadeliHesap) ? "Vadeli" : "Vadesiz";
                    setText(String.format("%s %s - %s (%.2f %s)",
                            tur, h.getParaBirimi(), h.getIban(), h.getBakiye(), h.getParaBirimi()));
                } else if (value == null) {
                    setText("Gönderen hesap bulunmuyor");
                }
                return this;
            }
        });

        if (transfer != null) {
            for (int i = 0; i < hesaplar.size(); i++) {
                Hesap h = hesaplar.get(i);
                if (h.getId() == transfer.getGonderenHesapId()
                        || (transfer.getGonderenIban() != null && transfer.getGonderenIban().equals(h.getIban()))) {
                    sourceCombo.setSelectedIndex(i);
                    break;
                }
            }
        }

        row.add(label, BorderLayout.NORTH);
        row.add(sourceCombo, BorderLayout.CENTER);
        return row;
    }

    private void disposeDialog() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.dispose();
        }
    }

    private void sendTransfer() {
        Hesap gonderen = sourceCombo == null ? null : (Hesap) sourceCombo.getSelectedItem();
        if (gonderen == null) {
            showError("Gönderen hesabınız bulunmuyor.");
            return;
        }
        try {
            double tutar = Double.parseDouble(amountField.getText().trim().replace(',', '.'));
            double toplamKesinti = tutar + gonderen.transferUcreti(tutar);
            hesapService.paraCek(toplamKesinti, gonderen);

            Transfer yeniTransfer = new Transfer();
            yeniTransfer.setKullaniciId(gonderen.getKullaniciId());
            yeniTransfer.setGonderenHesapId(gonderen.getId());
            yeniTransfer.setGonderenIban(gonderen.getIban());
            yeniTransfer.setAliciAdSoyad(recipientField.getText().trim());
            yeniTransfer.setAliciIban(ibanField.getText().trim());
            yeniTransfer.setTutar(tutar);
            yeniTransfer.setAciklama(descriptionField.getText().trim());

            if (!transferService.transferYap(yeniTransfer)) {
                showError("Tekrar gönderme işlemi kaydedilemedi.");
                return;
            }

            Islem islem = new Islem();
            islem.setKullaniciId(gonderen.getKullaniciId());
            islem.setHesapId(gonderen.getId());
            islem.setIslemTuru("GIDEN");
            islem.setTutar(toplamKesinti);
            islem.setAciklama("Tekrar gönderim");
            islemService.islemEkle(islem);
            JOptionPane.showMessageDialog(this, "Transfer tekrar gönderildi.");
            disposeDialog();
        } catch (NumberFormatException ex) {
            showError("Tutarı geçerli bir sayı olarak girin.");
        } catch (GecersizTutarException | YetersizBakiyeException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message,
                "İşlem hatası", JOptionPane.ERROR_MESSAGE);
    }
}
