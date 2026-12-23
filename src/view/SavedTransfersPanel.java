package view;

import model.Transfer;
import service.Session;
import service.TransferService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SavedTransfersPanel extends JPanel {
    private static final Color NAVY = new Color(14,35,63);
    private final List<Transfer> transferler;

    public SavedTransfersPanel() {
        int kullaniciId = Session.getAktifKullanici() == null
                ? 1 : Session.getAktifKullanici().getId();
        transferler = new TransferService().transferleriGetir(kullaniciId);
        setLayout(new BorderLayout()); add(new SidebarPanel("Para Transferleri"), BorderLayout.WEST); add(content(), BorderLayout.CENTER);
    }
    private JPanel content() {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) { super.paintComponent(g); Graphics2D g2=(Graphics2D)g.create(); g2.setPaint(new GradientPaint(0,0,new Color(190,190,190),0,getHeight(),new Color(124,124,124))); g2.fillRect(0,0,getWidth(),getHeight()); g2.dispose(); }
        };
        p.setOpaque(false); p.add(new TransfersHeaderPanel("Kayıtlı İşlemler"), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout()); body.setOpaque(false); body.setBorder(new EmptyBorder(32,13,40,40));
        JPanel title = new JPanel(new BorderLayout()); title.setOpaque(false); title.setPreferredSize(new Dimension(0,28));
        JPanel bar = new JPanel(); bar.setPreferredSize(new Dimension(4,20)); bar.setBackground(NAVY); title.add(bar, BorderLayout.WEST);
        JLabel text = new JLabel("Kayıtlı İşlemler"); text.setBorder(new EmptyBorder(0,8,0,0)); text.setFont(new Font("Inter",Font.BOLD,18)); text.setForeground(NAVY); title.add(text,BorderLayout.CENTER);
        body.add(title, BorderLayout.NORTH);
        JPanel tableArea = new JPanel();
        tableArea.setOpaque(false);
        tableArea.setLayout(new BoxLayout(tableArea, BoxLayout.Y_AXIS));
        tableArea.add(Box.createVerticalStrut(16));
        tableArea.add(table());
        body.add(tableArea, BorderLayout.CENTER);
        p.add(body, BorderLayout.CENTER); return p;
    }
    private JPanel table() {
        JPanel table = new JPanel(new BorderLayout()); table.setBackground(new Color(242,243,242)); table.setBorder(BorderFactory.createLineBorder(new Color(226,230,228)));
        String[] hs={"Alıcı", "IBAN", "Tutar", "Tarih", "İşlemler"}; JPanel h=new JPanel(new GridLayout(1,5)); h.setPreferredSize(new Dimension(0,44)); h.setBackground(NAVY);
        for(String s:hs){ JLabel l=new JLabel(s); l.setForeground(Color.WHITE); l.setFont(new Font("Inter",Font.PLAIN,13)); l.setBorder(new EmptyBorder(0,14,0,8)); h.add(l); }
        table.add(h, BorderLayout.NORTH);
        table.add(createTransferRows(), BorderLayout.CENTER);
        return table;
    }

    private JPanel createTransferRows() {
        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));

        if (transferler.isEmpty()) {
            JPanel empty = new JPanel(new GridBagLayout());
            empty.setOpaque(false);
            empty.add(value("Henüz kayıtlı işlem bulunmuyor"));
            rows.add(empty);
            return rows;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        for (Transfer transfer : transferler) {
            JPanel row = new JPanel(new GridLayout(1, 5));
            row.setOpaque(false);
            row.setPreferredSize(new Dimension(0, 72));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
            row.setBorder(BorderFactory.createMatteBorder(
                    0, 0, 1, 0, new Color(225, 225, 225)));
            String aliciAd = transfer.getAliciAdSoyad();
            row.add(value(aliciAd == null || aliciAd.isBlank() ? "-" : aliciAd));
            row.add(value(transfer.getAliciIban()));
            row.add(value(String.format("%.2f", transfer.getTutar())));
            row.add(value(transfer.getTarih() == null
                    ? "-" : transfer.getTarih().format(formatter)));

            JButton repeat = new JButton("Tekrar Gönder");
            repeat.setPreferredSize(new Dimension(120, 32));
            repeat.setFocusPainted(false);
            repeat.setBackground(NAVY);
            repeat.setForeground(Color.WHITE);
            repeat.addActionListener(e -> {
                Window window = SwingUtilities.getWindowAncestor(this);
                JFrame owner = window instanceof JFrame ? (JFrame) window : null;
                new TransferRepeatDialog(owner, transfer).setVisible(true);
            });
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 20));
            actions.setOpaque(false);
            actions.add(repeat);
            row.add(actions);
            rows.add(row);
        }
        return rows;
    }
    private JLabel value(String s){ JLabel l=new JLabel(s); l.setFont(new Font("Inter",Font.PLAIN,13)); l.setBorder(new EmptyBorder(0,14,0,8)); return l; }
}
