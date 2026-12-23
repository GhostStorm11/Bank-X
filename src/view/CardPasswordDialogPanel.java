package view;

import dao.KartDAO;
import model.Kart;
import service.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class CardPasswordDialogPanel extends JPanel {

    private static final Color NAVY = new Color(14, 35, 63);
    private final KartDAO kartDAO = new KartDAO();
    private final Kart aktifKart;
    private JPasswordField currentField;
    private JPasswordField newField;
    private JPasswordField repeatField;

    public CardPasswordDialogPanel() {
        int kullaniciId = Session.getAktifKullanici() == null
                ? 1 : Session.getAktifKullanici().getId();
        java.util.List<Kart> kartlar = kartDAO.findByKullaniciId(kullaniciId);
        aktifKart = kartlar.isEmpty() ? null : kartlar.get(0);
        setLayout(new BorderLayout());
        setBackground(new Color(250, 249, 243));
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(createHeader(), BorderLayout.NORTH);
        add(createForm(), BorderLayout.CENTER);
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

        JLabel title = new JLabel("Kart şifresini değiştir");
        title.setFont(new Font("Inter", Font.BOLD, 22));
        title.setForeground(new Color(34, 34, 34));

        JLabel description = new JLabel(
                "Kartınızın güvenliği için yeni bir şifre belirleyin"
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

    private JPanel createForm() {
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(28, 0, 0, 0));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        form.add(createPasswordField("Mevcut şifre"));
        form.add(Box.createVerticalStrut(14));
        form.add(createPasswordField("Yeni şifre"));
        form.add(Box.createVerticalStrut(14));
        form.add(createPasswordField("Yeni şifre tekrar"));
        form.add(Box.createVerticalStrut(18));

        JLabel note = new JLabel(
                "Şifreniz en az 4 haneli olmalıdır."
        );
        note.setFont(new Font("Inter", Font.PLAIN, 13));
        note.setForeground(new Color(95, 107, 102));
        form.add(note);
        form.add(Box.createVerticalStrut(20));

        JButton save = new JButton("Şifreyi kaydet");
        save.setAlignmentX(Component.LEFT_ALIGNMENT);
        save.setPreferredSize(new Dimension(180, 42));
        save.setMaximumSize(new Dimension(180, 42));
        save.setBackground(NAVY);
        save.setForeground(Color.WHITE);
        save.setFocusPainted(false);
        save.addActionListener(e -> updatePassword());
        form.add(save);

        return form;
    }

    private JPanel createPasswordField(String labelText) {
        JPanel fieldPanel = new JPanel(new BorderLayout(0, 5));
        fieldPanel.setOpaque(false);
        fieldPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Inter", Font.BOLD, 14));
        label.setForeground(new Color(34, 34, 34));

        JPasswordField field = new JPasswordField();
        field.setPreferredSize(new Dimension(0, 34));

        if (labelText.equals("Mevcut şifre")) currentField = field;
        if (labelText.equals("Yeni şifre")) newField = field;
        if (labelText.equals("Yeni şifre tekrar")) repeatField = field;

        fieldPanel.add(label, BorderLayout.NORTH);
        fieldPanel.add(field, BorderLayout.CENTER);
        return fieldPanel;
    }

    private void updatePassword() {
        String current = new String(currentField.getPassword());
        String next = new String(newField.getPassword());
        String repeat = new String(repeatField.getPassword());
        String saved = aktifKart == null ? null : aktifKart.getKartSifresi();

        if (aktifKart == null || (saved != null && !saved.isBlank() && !saved.equals(current))) {
            showError("Mevcut kart şifresi hatalı.");
            return;
        }
        if (next.length() < 4 || !next.equals(repeat)) {
            showError("Yeni şifre en az 4 haneli olmalı ve eşleşmelidir.");
            return;
        }
        if (kartDAO.updateKartSifresi(aktifKart.getId(), next)) {
            JOptionPane.showMessageDialog(this, "Kart şifresi güncellendi.");
            currentField.setText("");
            newField.setText("");
            repeatField.setText("");
        } else {
            showError("Kart şifresi güncellenemedi.");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message,
                "İşlem hatası", JOptionPane.ERROR_MESSAGE);
    }
}
