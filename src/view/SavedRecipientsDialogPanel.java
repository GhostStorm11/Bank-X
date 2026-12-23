package view;

import model.KayitliAlici;
import service.KayitliAliciService;
import service.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class SavedRecipientsDialogPanel extends JPanel {
    private static final Color NAVY = new Color(14, 35, 63);
    private final KayitliAliciService aliciService = new KayitliAliciService();
    private final int kullaniciId;
    private JPanel rows;

    public SavedRecipientsDialogPanel() {
        kullaniciId = Session.getAktifKullanici() == null
                ? 1 : Session.getAktifKullanici().getId();
        setLayout(new BorderLayout(0, 18));
        setBackground(new Color(250, 249, 243));
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("Kayıtlı Alıcılar");
        title.setFont(new Font("Inter", Font.BOLD, 22));
        title.setForeground(NAVY);
        add(title, BorderLayout.NORTH);

        rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        add(new JScrollPane(rows), BorderLayout.CENTER);

        JButton add = new JButton("Yeni Alıcı Ekle");
        add.setBackground(NAVY);
        add.setForeground(Color.WHITE);
        add.setFocusPainted(false);
        add.addActionListener(e -> addRecipient());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        footer.add(add);
        add(footer, BorderLayout.SOUTH);
        refreshRows();
    }

    private void refreshRows() {
        rows.removeAll();
        List<KayitliAlici> alicilar = aliciService.alicilariGetir(kullaniciId);
        if (alicilar.isEmpty()) {
            rows.add(new JLabel("Henüz kayıtlı alıcı bulunmuyor"));
        } else {
            for (KayitliAlici alici : alicilar) {
                JPanel row = new JPanel(new BorderLayout(12, 0));
                row.setBackground(Color.WHITE);
                row.setBorder(new EmptyBorder(12, 14, 12, 14));
                JLabel info = new JLabel("<html><b>" + alici.getAdSoyad()
                        + "</b><br>" + alici.getIban() + "</html>");
                JButton delete = new JButton("Sil");
                delete.addActionListener(e -> {
                    aliciService.aliciSil(alici.getId());
                    refreshRows();
                });
                row.add(info, BorderLayout.CENTER);
                row.add(delete, BorderLayout.EAST);
                rows.add(row);
                rows.add(Box.createVerticalStrut(8));
            }
        }
        rows.revalidate();
        rows.repaint();
    }

    private void addRecipient() {
        String name = JOptionPane.showInputDialog(this, "Alıcı adı soyadı:");
        if (name == null || name.isBlank()) return;
        String iban = JOptionPane.showInputDialog(this, "IBAN:");
        if (iban == null || iban.isBlank()) return;

        KayitliAlici alici = new KayitliAlici();
        alici.setKullaniciId(kullaniciId);
        alici.setAdSoyad(name.trim());
        alici.setIban(iban.trim());
        alici.setKayitAdi(name.trim());
        if (aliciService.aliciEkle(alici)) {
            refreshRows();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Alıcı kaydedilemedi.", "İşlem hatası",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
