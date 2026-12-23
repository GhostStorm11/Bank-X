package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import javax.swing.border.LineBorder;
import java.io.IOException;
import java.io.InputStream;
import model.Kullanici;
import service.KullaniciService;
import service.Session;

public class LoginPanel extends JPanel {

    private Font loadFont(String path, int style, float size) {
        try (InputStream input =
                     LoginPanel.class.getResourceAsStream(path)) {

            if (input == null) {
                System.out.println("Font bulunamadı: " + path);
                return new Font("Serif", style, (int) size);
            }

            Font font = Font.createFont(Font.TRUETYPE_FONT, input);
            return font.deriveFont(style, size);

        } catch (IOException | FontFormatException e) {
            e.printStackTrace();
            return new Font("Serif", style, (int) size);
        }
    }

    private static final Color GOLD = new Color(212, 175, 106);
    private static final Color BUTTON_BLUE = new Color(31, 71, 124);
    private final KullaniciService kullaniciService = new KullaniciService();
    private JTextField customerField;
    private JPasswordField passwordField;

    public LoginPanel() {


        setPreferredSize(new Dimension(846, 478));
        setLayout(new GridBagLayout());

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        content.add(createLogo());
        content.add(Box.createVerticalStrut(12));
        content.add(createAvatar());
        content.add(Box.createVerticalStrut(24));
        content.add(createDivider());
        content.add(Box.createVerticalStrut(24));
        content.add(createLoginForm());
        content.add(Box.createVerticalStrut(20));
        content.add(createLoginButton());

        GridBagConstraints contentConstraints = new GridBagConstraints();
        contentConstraints.gridx = 0;
        contentConstraints.gridy = 0;
        contentConstraints.insets = new Insets(0, 0, 30, 0);

        add(content, contentConstraints);
    }

    private void styleInputField(JTextField field) {

        field.setFont(new Font("Arial", Font.PLAIN, 16));

        field.setPreferredSize(new Dimension(190, 36));
        field.setMinimumSize(new Dimension(190, 36));
        field.setMaximumSize(new Dimension(190, 36));

        field.setBackground(new Color(250, 249, 243));

        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(
                        new Color(203, 211, 207),
                        1
                ),
                new EmptyBorder(5, 10, 5, 10)
        ));
    }

    private JPanel createLogo() {
        JPanel logoPanel = new JPanel();
        logoPanel.setOpaque(false);
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));

        logoPanel.setPreferredSize(new Dimension(200, 140));
        logoPanel.setMaximumSize(new Dimension(200, 140));

        JLabel bankLabel = new JLabel("BANK");
        bankLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        bankLabel.setForeground(GOLD);
        bankLabel.setFont(
                loadFont("/fonts/Cormorant-VariableFont_wght.ttf", Font.BOLD, 48)
        );

        JLabel xLabel = new JLabel("X");
        xLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        xLabel.setForeground(GOLD);
        xLabel.setFont(new Font("Engravers MT", Font.PLAIN, 64));

        logoPanel.add(bankLabel);
        logoPanel.add(xLabel);
        return logoPanel;
    }

    private JLabel createAvatar() {
        ImageIcon originalIcon =
                new ImageIcon("icons/user-avatar-in-circle-512.png");

        Image scaledImage = originalIcon.getImage()
                .getScaledInstance(40, 40, Image.SCALE_SMOOTH);

        JLabel avatar = new JLabel(new ImageIcon(scaledImage));
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        avatar.setPreferredSize(new Dimension(40, 40));
        avatar.setMaximumSize(new Dimension(40, 40));
        return avatar;
    }

    private JSeparator createDivider() {
        JSeparator divider = new JSeparator(SwingConstants.HORIZONTAL);
        divider.setForeground(new Color(212, 175, 106));
        divider.setPreferredSize(new Dimension(190, 1));
        divider.setMaximumSize(new Dimension(190, 1));
        divider.setAlignmentX(Component.CENTER_ALIGNMENT);
        return divider;
    }

    private JPanel createLoginForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(0, 0, 0, 0));

        JLabel customerLabel = createFieldLabel("Müşteri No");
        customerField = new JTextField(12);
        passwordField = new JPasswordField(12);
        JLabel passwordLabel = createFieldLabel("Şifre");

        styleInputField(customerField);
        styleInputField(passwordField);
        customerField.addActionListener(e -> login());
        passwordField.addActionListener(e -> login());

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);

        c.gridy = 0;
        c.gridx = 0;
        c.anchor = GridBagConstraints.LINE_END;
        form.add(customerLabel, c);

        c.gridx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        form.add(customerField, c);

        c.gridy = 1;
        c.gridx = 0;
        c.anchor = GridBagConstraints.LINE_END;
        form.add(passwordLabel, c);

        c.gridx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        form.add(passwordField, c);

        return form;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(
                loadFont("/fonts/Inter-VariableFont_opsz,wght.ttf", Font.PLAIN, 17)
        );
        return label;
    }

    private JButton createLoginButton() {
        JButton button = new JButton("Giriş Yap");
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setPreferredSize(new Dimension(190, 40));
        button.setMinimumSize(new Dimension(190, 40));
        button.setMaximumSize(new Dimension(190, 40));
        button.setBackground(BUTTON_BLUE);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.addActionListener(e -> login());
        return button;
    }

    private void login() {
        String musteriNo = customerField.getText().trim();
        String sifre = new String(passwordField.getPassword());

        Kullanici kullanici = kullaniciService.girisYap(musteriNo, sifre);
        if (kullanici == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Müşteri numarası veya şifre hatalı.",
                    "Giriş başarısız",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        Session.setAktifKullanici(kullanici);
        NavigationManager.open(this, HomeFrame::new);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        GradientPaint gradient = new GradientPaint(
                0, 0, new Color(9, 43, 86),
                0, getHeight(), new Color(1, 3, 5)
        );

        g2.setPaint(gradient);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
