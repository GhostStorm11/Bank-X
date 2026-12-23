package view;

import model.Kullanici;
import service.KullaniciService;
import service.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ProfilePanel extends JPanel {
    private static final Color NAVY = new Color(14, 35, 63);
    private final String activeTab;
    private final KullaniciService kullaniciService = new KullaniciService();

    public ProfilePanel(String activeTab) {
        this.activeTab = activeTab;
        setLayout(new BorderLayout());
        add(new SidebarPanel("Profil"), BorderLayout.WEST);
        add(createContent(), BorderLayout.CENTER);
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(190, 190, 190), 0,
                        getHeight(), new Color(124, 124, 124)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        content.setOpaque(false);
        content.add(new ProfileHeaderPanel(activeTab), BorderLayout.NORTH);
        content.add(createBody(), BorderLayout.CENTER);
        return content;
    }

    private JPanel createBody() {
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(32, 40, 40, 40));

        JPanel title = new JPanel(new BorderLayout());
        title.setOpaque(false);
        JPanel accent = new JPanel();
        accent.setPreferredSize(new Dimension(4, 20));
        accent.setBackground(NAVY);
        title.add(accent, BorderLayout.WEST);
        JLabel heading = new JLabel(activeTab);
        heading.setBorder(new EmptyBorder(0, 8, 0, 0));
        heading.setFont(new Font("Inter", Font.BOLD, 18));
        heading.setForeground(NAVY);
        title.add(heading, BorderLayout.CENTER);
        body.add(title, BorderLayout.NORTH);

        JPanel gapAndCard = new JPanel();
        gapAndCard.setOpaque(false);
        gapAndCard.setLayout(new BoxLayout(gapAndCard, BoxLayout.Y_AXIS));
        gapAndCard.add(Box.createVerticalStrut(16));
        gapAndCard.add(activeTab.equals("Güvenlik") ? createSecurityCard() : createInfoCard());
        body.add(gapAndCard, BorderLayout.CENTER);
        return body;
    }

    private JPanel createInfoCard() {
        boolean isPersonal = activeTab.equals("Kişisel Bilgiler");
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(242, 243, 242));
        card.setBorder(new EmptyBorder(28, 30, 28, 30));
        card.setPreferredSize(new Dimension(760, isPersonal ? 360 : 320));
        card.setMaximumSize(new Dimension(760, isPersonal ? 360 : 320));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        String[] labels = isPersonal
                ? new String[]{"Ad Soyad", "Telefon", "E-posta", "Adres"}
                : new String[]{"Müşteri numarası", "T.C. kimlik numarası", "Kayıt tarihi", "Müşteri tipi"};
        String[] values = getInfoValues();
        JTextField[] textFields = new JTextField[labels.length];
        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.anchor = GridBagConstraints.WEST; c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1; c.insets = new Insets(0, 0, 16, 18);
        for (int i = 0; i < labels.length; i++) {
            c.gridy = i;
            JLabel label = new JLabel(labels[i]);
            label.setFont(new Font("Inter", Font.BOLD, 14));
            fields.add(label, c);
            c.gridx = 1;
            JTextField field = new JTextField(values[i]);
            field.setPreferredSize(new Dimension(390, 38));
            field.setEditable(isPersonal);
            textFields[i] = field;
            fields.add(field, c);
            c.gridx = 0;
        }
        if (isPersonal) {
            c.gridy = labels.length;
            c.gridx = 1;
            c.anchor = GridBagConstraints.EAST;
            c.fill = GridBagConstraints.NONE;
            c.insets = new Insets(4, 0, 0, 18);
            JButton save = new JButton("Bilgileri Güncelle");
            save.setPreferredSize(new Dimension(160, 38));
            save.setBackground(NAVY);
            save.setForeground(Color.WHITE);
            save.setFocusPainted(false);
            save.addActionListener(e -> updatePersonalInfo(textFields));
            fields.add(save, c);
        }
        card.add(fields, BorderLayout.CENTER);
        return card;
    }

    private void updatePersonalInfo(JTextField[] fields) {
        Kullanici kullanici = Session.getAktifKullanici();
        if (kullanici == null) {
            JOptionPane.showMessageDialog(this,
                    "Aktif kullanıcı oturumu bulunamadı.",
                    "Güncelleme hatası", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String adSoyad = fields[0].getText().trim();
        String telefon = fields[1].getText().trim();
        String email = fields[2].getText().trim();
        String adres = fields[3].getText().trim();

        if (adSoyad.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Ad Soyad alanı boş bırakılamaz.",
                    "Geçersiz bilgi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean updated = kullaniciService.kisiselBilgileriGuncelle(
                kullanici, adSoyad, telefon, email, adres);
        if (updated) {
            JOptionPane.showMessageDialog(this,
                    "Kişisel bilgileriniz güncellendi.",
                    "Başarılı", JOptionPane.INFORMATION_MESSAGE);
            NavigationManager.open(this, () -> new ProfileFrame("Kişisel Bilgiler"));
        } else {
            JOptionPane.showMessageDialog(this,
                    "Kişisel bilgiler güncellenemedi.",
                    "Güncelleme hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String[] getInfoValues() {
        Kullanici kullanici = Session.getAktifKullanici();
        if (kullanici == null) {
            return new String[]{"", "", "", ""};
        }

        if (activeTab.equals("Kişisel Bilgiler")) {
            return new String[]{
                    emptyIfNull(kullanici.getAdSoyad()),
                    emptyIfNull(kullanici.getTelefon()),
                    emptyIfNull(kullanici.getEmail()),
                    emptyIfNull(kullanici.getAdres())
            };
        }

        return new String[]{
                safe(kullanici.getMusteriNo()),
                safe(kullanici.getTcKimlikNo()),
                safe(kullanici.getKayitTarihi()),
                safe(kullanici.getMusteriTipi())
        };
    }

    private String emptyIfNull(String value) {
        return value == null ? "" : value;
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "Kayıtlı değil" : value;
    }

    private JPanel createSecurityCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(new Color(242, 243, 242));
        card.setBorder(new EmptyBorder(22, 26, 22, 26));
        card.setPreferredSize(new Dimension(760, 250));
        card.setMaximumSize(new Dimension(760, 250));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[] labels = {"Mevcut şifre", "Yeni şifre", "Yeni şifre tekrar"};
        JPasswordField[] passwordFields = new JPasswordField[3];
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(0, 0, 14, 18);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        for (int i = 0; i < labels.length; i++) {
            c.gridy = i;
            c.gridx = 0;
            JLabel label = new JLabel(labels[i]);
            label.setFont(new Font("Inter", Font.BOLD, 14));
            card.add(label, c);
            c.gridx = 1;
            JPasswordField field = new JPasswordField();
            field.setPreferredSize(new Dimension(390, 38));
            card.add(field, c);
            passwordFields[i] = field;
        }

        c.gridx = 1;
        c.gridy = 3;
        c.anchor = GridBagConstraints.EAST;
        c.fill = GridBagConstraints.NONE;
        c.insets = new Insets(4, 0, 0, 18);
        JButton save = new JButton("Şifreyi Güncelle");
        save.setPreferredSize(new Dimension(145, 36));
        save.setFocusPainted(false);
        save.addActionListener(e -> updatePassword(passwordFields));
        card.add(save, c);
        return card;
    }

    private void updatePassword(JPasswordField[] fields) {
        Kullanici kullanici = Session.getAktifKullanici();
        String mevcut = new String(fields[0].getPassword());
        String yeni = new String(fields[1].getPassword());
        String tekrar = new String(fields[2].getPassword());

        boolean updated = kullaniciService.sifreGuncelle(
                kullanici, mevcut, yeni, tekrar);
        if (updated) {
            JOptionPane.showMessageDialog(this,
                    "Şifreniz güncellendi.",
                    "Başarılı", JOptionPane.INFORMATION_MESSAGE);
            for (JPasswordField field : fields) {
                field.setText("");
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Mevcut şifre hatalı veya yeni şifreler eşleşmiyor.",
                    "Şifre güncellenemedi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
