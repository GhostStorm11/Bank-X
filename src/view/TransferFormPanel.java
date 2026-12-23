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

public class TransferFormPanel extends JPanel {
    private static final Color NAVY = new Color(14, 35, 63);
    private final boolean repeat;
    private final TransferService transferService = new TransferService();
    private final HesapService hesapService = new HesapService();
    private final IslemService islemService = new IslemService();
    private final List<Hesap> hesaplar;
    private JTextField aliciAdSoyadField;
    private JTextField ibanField;
    private JComboBox<Hesap> gonderenHesapCombo;
    private JTextField tutarField;
    private JTextField aciklamaField;

    public TransferFormPanel(boolean repeat) {
        this(repeat, null, null);
    }

    public TransferFormPanel(String aliciAdSoyad, String iban) {
        this(false, aliciAdSoyad, iban);
    }

    private TransferFormPanel(boolean repeat, String aliciAdSoyad, String iban) {
        this.repeat = repeat;
        int kullaniciId = Session.getAktifKullanici() == null
                ? 1 : Session.getAktifKullanici().getId();
        hesaplar = hesapService.hesaplariGetir(kullaniciId);
        setLayout(new BorderLayout());
        add(new SidebarPanel("Para Transferleri"), BorderLayout.WEST);
        add(createContent(), BorderLayout.CENTER);
        if (aliciAdSoyad != null && aliciAdSoyadField != null) {
            aliciAdSoyadField.setText(aliciAdSoyad);
        }
        if (iban != null && ibanField != null) {
            ibanField.setText(iban);
        }
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(190,190,190), 0, getHeight(), new Color(124,124,124)));
                g2.fillRect(0, 0, getWidth(), getHeight()); g2.dispose();
            }
        };
        content.setOpaque(false);
        content.add(new TransfersHeaderPanel(repeat ? "Kayıtlı İşlemler" : "Başka Hesaba Havale"), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false); body.setBorder(new EmptyBorder(32, 40, 40, 40));
        body.add(createCard(), BorderLayout.WEST);
        content.add(body, BorderLayout.CENTER);
        return content;
    }

    private JPanel createCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(242,243,242));
        card.setBorder(new EmptyBorder(28, 30, 28, 30));
        card.setPreferredSize(new Dimension(610, 570));

        JLabel heading = new JLabel(repeat ? "Tekrar Gönder" : "Başka Hesaba Havale");
        heading.setFont(new Font("Inter", Font.BOLD, 22));
        heading.setForeground(NAVY);
        heading.setHorizontalAlignment(SwingConstants.CENTER);
        heading.setPreferredSize(new Dimension(550, 36));
        heading.setMaximumSize(new Dimension(550, 36));
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(heading); card.add(Box.createVerticalStrut(22));
        card.add(field("Alıcı adı soyadı")); card.add(Box.createVerticalStrut(14));
        card.add(field("IBAN")); card.add(Box.createVerticalStrut(14));
        card.add(senderAccountField()); card.add(Box.createVerticalStrut(14));
        card.add(field("Tutar")); card.add(Box.createVerticalStrut(14));
        card.add(field("Açıklama (isteğe bağlı)")); card.add(Box.createVerticalGlue());

        JPanel buttons = new JPanel(new GridLayout(1,2,12,0));
        buttons.setOpaque(false);
        buttons.setPreferredSize(new Dimension(340, 52));
        buttons.setMinimumSize(new Dimension(340, 52));
        buttons.setMaximumSize(new Dimension(340, 52));
        buttons.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton send = new JButton("Para Gönder");
        send.setFont(new Font("Inter", Font.BOLD, 14));
        send.setBackground(NAVY); send.setForeground(Color.WHITE); send.setFocusPainted(false);
        send.addActionListener(e -> sendTransfer());
        JButton cancel = new JButton("Vazgeç");
        cancel.setFont(new Font("Inter", Font.BOLD, 14));
        cancel.setFocusPainted(false);
        cancel.addActionListener(e -> NavigationManager.open(cancel, HomeFrame::new));
        buttons.add(send); buttons.add(cancel); card.add(buttons);
        return card;
    }

    private JPanel field(String labelText) {
        JPanel row = new JPanel(new BorderLayout(0,5));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(550,68));
        row.setMinimumSize(new Dimension(550,68));
        row.setMaximumSize(new Dimension(550,68));
        row.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel label = new JLabel(labelText); label.setFont(new Font("Inter", Font.BOLD, 14));
        JTextField input = new JTextField(); input.setPreferredSize(new Dimension(550,42));
        switch (labelText) {
            case "Alıcı adı soyadı" -> aliciAdSoyadField = input;
            case "IBAN" -> ibanField = input;
            case "Tutar" -> tutarField = input;
            case "Açıklama (isteğe bağlı)" -> aciklamaField = input;
        }
        row.add(label, BorderLayout.NORTH); row.add(input, BorderLayout.CENTER); return row;
    }

    private JPanel senderAccountField() {
        JPanel row = new JPanel(new BorderLayout(0, 5));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(550, 68));
        row.setMinimumSize(new Dimension(550, 68));
        row.setMaximumSize(new Dimension(550, 68));
        row.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel label = new JLabel("Gönderen hesap");
        label.setFont(new Font("Inter", Font.BOLD, 14));

        gonderenHesapCombo = new JComboBox<>(hesaplar.toArray(new Hesap[0]));
        gonderenHesapCombo.setPreferredSize(new Dimension(550, 42));
        gonderenHesapCombo.setFont(new Font("Inter", Font.PLAIN, 14));
        gonderenHesapCombo.setBackground(Color.WHITE);
        gonderenHesapCombo.setRenderer(new DefaultListCellRenderer() {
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

        row.add(label, BorderLayout.NORTH);
        row.add(gonderenHesapCombo, BorderLayout.CENTER);
        return row;
    }

    private void sendTransfer() {
        if (hesaplar.isEmpty()) {
            showError("Gönderen hesabınız bulunmuyor.");
            return;
        }

        String aliciAdSoyad = aliciAdSoyadField.getText().trim();
        String iban = ibanField.getText().trim();
        String tutarText = tutarField.getText().trim();

        if (aliciAdSoyad.isBlank() || iban.isBlank() || tutarText.isBlank()) {
            showError("Alıcı, IBAN ve tutar alanlarını doldurun.");
            return;
        }

        Hesap gonderen = (Hesap) gonderenHesapCombo.getSelectedItem();
        if (gonderen == null) {
            showError("Lütfen gönderen hesabı seçin.");
            return;
        }

        try {
            double tutar = Double.parseDouble(tutarText.replace(',', '.'));
            double toplamKesinti = tutar + gonderen.transferUcreti(tutar);

            // Önce gönderen hesabın bakiyesi ve günlük limiti kontrol edilip güncellenir.
            hesapService.paraCek(toplamKesinti, gonderen);

            Transfer transfer = new Transfer();
            transfer.setKullaniciId(gonderen.getKullaniciId());
            transfer.setGonderenHesapId(gonderen.getId());
            transfer.setGonderenIban(gonderen.getIban());
            transfer.setAliciAdSoyad(aliciAdSoyad);
            transfer.setAliciIban(iban);
            transfer.setTutar(tutar);
            transfer.setAciklama(aciklamaField.getText());

            if (transferService.transferYap(transfer)) {
                Islem islem = new Islem();
                islem.setKullaniciId(gonderen.getKullaniciId());
                islem.setHesapId(gonderen.getId());
                islem.setIslemTuru("GIDEN");
                islem.setTutar(toplamKesinti);
                islem.setAciklama(aciklamaField.getText().isBlank()
                        ? "Para transferi" : aciklamaField.getText());
                islemService.islemEkle(islem);

                JOptionPane.showMessageDialog(this,
                        "Para transferi kaydedildi.",
                        "Başarılı", JOptionPane.INFORMATION_MESSAGE);
            } else {
                showError("Para transferi kaydedilemedi.");
            }
        } catch (NumberFormatException ex) {
            showError("Tutarı geçerli bir sayı olarak girin.");
        } catch (GecersizTutarException ex) {
            showError(ex.getMessage());
        } catch (YetersizBakiyeException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message,
                "İşlem hatası", JOptionPane.ERROR_MESSAGE);
    }
}
