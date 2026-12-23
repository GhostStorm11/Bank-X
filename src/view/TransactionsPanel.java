package view;

import model.Islem;
import service.IslemService;
import service.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TransactionsPanel extends JPanel {

    private static final Color NAVY = new Color(14, 35, 63);
    private static final Color SURFACE = new Color(250, 249, 243);
    private static final Color INACTIVE_BTN = new Color(242, 243, 242);

    private final List<Islem> tumIslemler;
    private JPanel rowsContainer;
    private JButton[] filterButtons;
    private int selectedMonths = 1; // Varsayılan: 1 ay

    public TransactionsPanel() {
        int kullaniciId = Session.getAktifKullanici() == null
                ? 1 : Session.getAktifKullanici().getId();
        tumIslemler = new IslemService().islemleriGetir(kullaniciId);

        setLayout(new BorderLayout());
        add(new SidebarPanel("Ana Sayfa"), BorderLayout.WEST);
        add(createContent(), BorderLayout.CENTER);
    }

    private JPanel createContent() {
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

        content.add(createHeader(), BorderLayout.NORTH);
        content.add(createBody(), BorderLayout.CENTER);
        return content;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new GridBagLayout());
        header.setPreferredSize(new Dimension(0, 80));
        header.setBackground(new Color(220, 220, 220));
        header.setBorder(new EmptyBorder(20, 40, 20, 32));

        JLabel title = new JLabel("Son İşlemler");
        title.setFont(new Font("Inter", Font.BOLD, 24));
        title.setForeground(new Color(34, 34, 34));

        JPanel divider = new JPanel();
        divider.setBackground(new Color(110, 110, 110));
        divider.setPreferredSize(new Dimension(1, 44));
        divider.setMinimumSize(new Dimension(1, 44));
        divider.setMaximumSize(new Dimension(1, 44));

        JLabel backTab = new JLabel("‹ Ana Sayfaya Dön");
        backTab.setFont(new Font("Inter", Font.BOLD, 14));
        backTab.setForeground(NAVY);
        backTab.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backTab.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                NavigationManager.open(backTab, HomeFrame::new);
            }
        });

        JLabel userInfo = new JLabel(NavigationManager.getUserInfoText());
        userInfo.setFont(new Font("Inter", Font.PLAIN, 14));
        userInfo.setForeground(new Color(31, 28, 28));

        GridBagConstraints titleC = new GridBagConstraints();
        titleC.gridx = 0;
        titleC.gridy = 0;
        titleC.anchor = GridBagConstraints.CENTER;
        titleC.insets = new Insets(0, 0, 0, 28);
        header.add(title, titleC);

        GridBagConstraints divC = new GridBagConstraints();
        divC.gridx = 1;
        divC.gridy = 0;
        divC.weighty = 1;
        divC.fill = GridBagConstraints.VERTICAL;
        divC.insets = new Insets(0, 0, 0, 16);
        header.add(divider, divC);

        GridBagConstraints tabC = new GridBagConstraints();
        tabC.gridx = 2;
        tabC.gridy = 0;
        tabC.weightx = 1;
        tabC.anchor = GridBagConstraints.WEST;
        header.add(backTab, tabC);

        GridBagConstraints userC = new GridBagConstraints();
        userC.gridx = 3;
        userC.gridy = 0;
        userC.anchor = GridBagConstraints.EAST;
        header.add(userInfo, userC);

        return header;
    }

    private JPanel createBody() {
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(32, 40, 40, 40));

        body.add(createSectionBar(), BorderLayout.NORTH);
        body.add(createTable(), BorderLayout.CENTER);
        return body;
    }

    private JPanel createSectionBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, 34));

        JPanel left = new JPanel(new BorderLayout(10, 0));
        left.setOpaque(false);

        JPanel accent = new JPanel();
        accent.setPreferredSize(new Dimension(4, 20));
        accent.setBackground(NAVY);

        JLabel label = new JLabel("İşlem Geçmişi");
        label.setFont(new Font("Inter", Font.BOLD, 18));
        label.setForeground(NAVY);

        left.add(accent, BorderLayout.WEST);
        left.add(label, BorderLayout.CENTER);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filters.setOpaque(false);

        String[] labels = {"Son 1 Ay", "Son 1 Yıl", "Son 4 Yıl"};
        int[] months = {1, 12, 48};
        filterButtons = new JButton[labels.length];

        for (int i = 0; i < labels.length; i++) {
            int rangeMonths = months[i];
            JButton btn = new JButton(labels[i]);
            btn.setFont(new Font("Inter", Font.BOLD, 12));
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setPreferredSize(new Dimension(96, 30));
            btn.addActionListener(e -> {
                selectedMonths = rangeMonths;
                refreshFilterButtons();
                populateRows();
            });
            filterButtons[i] = btn;
            filters.add(btn);
        }
        refreshFilterButtons();

        bar.add(left, BorderLayout.WEST);
        bar.add(filters, BorderLayout.EAST);
        return bar;
    }

    private void refreshFilterButtons() {
        int[] months = {1, 12, 48};
        for (int i = 0; i < filterButtons.length; i++) {
            boolean active = months[i] == selectedMonths;
            filterButtons[i].setBackground(active ? NAVY : INACTIVE_BTN);
            filterButtons[i].setForeground(active ? Color.WHITE : new Color(34, 34, 34));
        }
    }

    private JPanel createTable() {
        JPanel table = new JPanel(new BorderLayout());
        table.setBackground(SURFACE);
        table.setBorder(BorderFactory.createLineBorder(new Color(226, 230, 228)));

        JPanel header = new JPanel(new GridLayout(1, 4));
        header.setPreferredSize(new Dimension(0, 44));
        header.setBackground(NAVY);

        header.add(createHeaderLabel("Tarih"));
        header.add(createHeaderLabel("Tür"));
        header.add(createHeaderLabel("Açıklama"));
        header.add(createHeaderLabel("Tutar"));

        rowsContainer = new JPanel();
        rowsContainer.setOpaque(false);
        rowsContainer.setLayout(new BoxLayout(rowsContainer, BoxLayout.Y_AXIS));

        populateRows();

        JScrollPane scroll = new JScrollPane(rowsContainer);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        table.add(header, BorderLayout.NORTH);
        table.add(scroll, BorderLayout.CENTER);
        return table;
    }

    private void populateRows() {
        rowsContainer.removeAll();
        LocalDateTime cutoff = LocalDateTime.now().minusMonths(selectedMonths);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

        boolean found = false;
        for (Islem islem : tumIslemler) {
            if (islem.getTarih() != null && islem.getTarih().isBefore(cutoff)) {
                continue;
            }
            found = true;

            JPanel row = new JPanel(new GridLayout(1, 4));
            row.setOpaque(false);
            row.setPreferredSize(new Dimension(0, 54));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
            row.setBorder(BorderFactory.createMatteBorder(
                    0, 0, 1, 0, new Color(225, 225, 225)
            ));

            String tarihText = islem.getTarih() == null
                    ? "-" : islem.getTarih().format(formatter);
            boolean gelen = "GELEN".equalsIgnoreCase(islem.getIslemTuru());
            String turText = gelen ? "Gelen" : "Giden";
            String aciklamaText = islem.getAciklama() == null || islem.getAciklama().isBlank()
                    ? "-" : islem.getAciklama();
            String tutarText = (gelen ? "+" : "-") + String.format("%.2f TL", islem.getTutar());

            JLabel turLabel = createCellLabel(turText);
            turLabel.setFont(new Font("Inter", Font.BOLD, 13));
            turLabel.setForeground(gelen ? new Color(38, 112, 67) : new Color(185, 48, 48));

            JLabel tutarLabel = createCellLabel(tutarText);
            tutarLabel.setFont(new Font("Inter", Font.BOLD, 13));
            tutarLabel.setForeground(gelen ? new Color(38, 112, 67) : new Color(34, 34, 34));

            row.add(createCellLabel(tarihText));
            row.add(turLabel);
            row.add(createCellLabel(aciklamaText));
            row.add(tutarLabel);
            rowsContainer.add(row);
        }

        if (!found) {
            JPanel empty = new JPanel(new GridBagLayout());
            empty.setOpaque(false);
            empty.setPreferredSize(new Dimension(0, 160));
            JLabel label = new JLabel("Seçili tarih aralığında işlem bulunmuyor");
            label.setFont(new Font("Inter", Font.PLAIN, 14));
            label.setForeground(new Color(95, 107, 102));
            empty.add(label);
            rowsContainer.add(empty);
        }

        rowsContainer.revalidate();
        rowsContainer.repaint();
    }

    private JLabel createHeaderLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Inter", Font.PLAIN, 13));
        label.setBorder(new EmptyBorder(0, 14, 0, 8));
        return label;
    }

    private JLabel createCellLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Inter", Font.PLAIN, 13));
        label.setForeground(new Color(45, 45, 45));
        label.setBorder(new EmptyBorder(0, 14, 0, 8));
        return label;
    }
}
