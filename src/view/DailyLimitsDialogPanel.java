package view;

import dao.HesapDAO;
import dao.KartDAO;
import model.Hesap;
import model.Kart;
import service.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DailyLimitsDialogPanel extends JPanel {

    private static final Color NAVY = new Color(14, 35, 63);
    private final KartDAO kartDAO = new KartDAO();
    private final HesapDAO hesapDAO = new HesapDAO();
    private final Kart aktifKart;
    private final Hesap aktifHesap;
    private JTextField shoppingLimitField;
    private JTextField atmLimitField;

    public DailyLimitsDialogPanel() {
        int kullaniciId = Session.getAktifKullanici() == null
                ? 1 : Session.getAktifKullanici().getId();
        java.util.List<Kart> kartlar = kartDAO.findByKullaniciId(kullaniciId);
        java.util.List<Hesap> hesaplar = new service.HesapService()
                .hesaplariGetir(kullaniciId);
        aktifKart = kartlar.isEmpty() ? null : kartlar.get(0);
        aktifHesap = hesaplar.isEmpty() ? null : hesaplar.get(0);
        setLayout(new BorderLayout());
        setBackground(new Color(250, 249, 243));
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(createHeader(), BorderLayout.NORTH);
        add(createLimits(), BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JButton back = new JButton("‹ Geri");
        back.setFont(new Font("Inter", Font.PLAIN, 15));
        back.setForeground(NAVY);
        back.setBorderPainted(false);
        back.setContentAreaFilled(false);
        back.setFocusPainted(false);
        back.setCursor(new Cursor(Cursor.HAND_CURSOR));
        back.setAlignmentX(Component.LEFT_ALIGNMENT);
        back.addActionListener(e -> {
            Window w = SwingUtilities.getWindowAncestor(this);
            if (w != null) {
                w.dispose();
            }
        });

        JLabel title = new JLabel("Günlük limitler");
        title.setFont(new Font("Inter", Font.BOLD, 22));
        title.setForeground(new Color(34, 34, 34));

        JLabel description = new JLabel(
                "Günlük işlem limitlerinizi yönetin"
        );
        description.setFont(new Font("Inter", Font.PLAIN, 13));
        description.setForeground(new Color(95, 107, 102));

        header.add(back);
        header.add(Box.createVerticalStrut(12));
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(description);
        return header;
    }

    private JPanel createLimits() {
        JPanel limits = new JPanel();
        limits.setOpaque(false);
        limits.setBorder(new EmptyBorder(28, 0, 0, 0));
        limits.setLayout(new BoxLayout(limits, BoxLayout.Y_AXIS));

        limits.add(createLimitRow(
                "Günlük alışveriş limiti",
                aktifKart == null ? "Veri bekleniyor" :
                        String.format("%.2f", aktifKart.getGunlukAlisverisLimiti()),
                "Günlük alışveriş işlemleri için geçerli limit"
        ));
        limits.add(Box.createVerticalStrut(14));
        limits.add(createLimitRow(
                "Günlük ATM çekim limiti",
                aktifHesap == null ? "Veri bekleniyor" :
                        String.format("%.2f", aktifHesap instanceof model.VadesizHesap
                                ? ((model.VadesizHesap) aktifHesap).getGunlukCekimLimiti()
                                : 0),
                "ATM üzerinden yapılabilecek günlük çekim limiti"
        ));
        limits.add(Box.createVerticalStrut(24));

        JButton save = new JButton("Limitleri kaydet");
        save.setAlignmentX(Component.LEFT_ALIGNMENT);
        save.setPreferredSize(new Dimension(180, 42));
        save.setMaximumSize(new Dimension(180, 42));
        save.setBackground(NAVY);
        save.setForeground(Color.WHITE);
        save.setFocusPainted(false);
        save.addActionListener(e -> saveLimits());
        limits.add(save);

        return limits;
    }

    private JPanel createLimitRow(
            String titleText,
            String valueText,
            String descriptionText
    ) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setBackground(Color.WHITE);
        row.setBorder(new EmptyBorder(16, 20, 16, 20));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Inter", Font.BOLD, 15));
        title.setForeground(new Color(34, 34, 34));

        JTextField value = new JTextField(valueText);
        value.setFont(new Font("Inter", Font.BOLD, 19));
        value.setForeground(NAVY);
        value.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        if (titleText.startsWith("Günlük alışveriş")) {
            shoppingLimitField = value;
        } else {
            atmLimitField = value;
        }

        JLabel description = new JLabel(descriptionText);
        description.setFont(new Font("Inter", Font.PLAIN, 12));
        description.setForeground(new Color(95, 107, 102));

        row.add(title);
        row.add(Box.createVerticalStrut(6));
        row.add(value);
        row.add(Box.createVerticalStrut(5));
        row.add(description);
        return row;
    }

    private void saveLimits() {
        try {
            double shopping = Double.parseDouble(shoppingLimitField.getText().trim().replace(',', '.'));
            double atm = Double.parseDouble(atmLimitField.getText().trim().replace(',', '.'));
            if (shopping < 0 || atm < 0) throw new NumberFormatException();
            boolean shoppingSaved = aktifKart != null &&
                    kartDAO.updateGunlukAlisverisLimiti(aktifKart.getId(), shopping);
            boolean atmSaved = aktifHesap != null &&
                    hesapDAO.updateGunlukCekimLimiti(aktifHesap.getId(), atm);
            if (shoppingSaved || atmSaved) {
                JOptionPane.showMessageDialog(this, "Limitler kaydedildi.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Limitleri geçerli sayı olarak girin.",
                    "İşlem hatası", JOptionPane.ERROR_MESSAGE);
        }
    }
}
