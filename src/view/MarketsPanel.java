package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class MarketsPanel extends JPanel {

    private static final Color NAVY = new Color(14, 35, 63);
    private final double[] prices = {51.00, 55.00, 65.00, 5906.00};
    private final JLabel[][] priceLabels = new JLabel[4][3];
    private final Random random = new Random();
    private JLabel updateLabel;

    public MarketsPanel() {
        setLayout(new BorderLayout());
        add(new SidebarPanel("Yatırımlar"), BorderLayout.WEST);
        add(createContent(), BorderLayout.CENTER);
        startMarketTimer();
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
        content.add(new InvestmentsHeaderPanel("Piyasalar"), BorderLayout.NORTH);
        content.add(createBody(), BorderLayout.CENTER);
        return content;
    }

    private JPanel createBody() {
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(32, 13, 40, 40));
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JPanel title = new JPanel(new BorderLayout());
        title.setOpaque(false);
        title.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JPanel accent = new JPanel();
        accent.setPreferredSize(new Dimension(4, 20));
        accent.setBackground(NAVY);
        title.add(accent, BorderLayout.WEST);

        JLabel markets = new JLabel("Piyasalar");
        markets.setFont(new Font("Inter", Font.BOLD, 18));
        markets.setForeground(NAVY);
        markets.setBorder(new EmptyBorder(0, 8, 0, 0));
        title.add(markets, BorderLayout.CENTER);

        updateLabel = new JLabel("Son güncelleme: -");
        updateLabel.setFont(new Font("Inter", Font.PLAIN, 13));
        updateLabel.setForeground(new Color(45, 45, 45));
        title.add(updateLabel, BorderLayout.EAST);

        body.add(title);
        body.add(Box.createVerticalStrut(16));
        body.add(createMarketTable());
        JLabel validity = new JLabel("Kur 30 saniye boyunca geçerlidir.");
        validity.setFont(new Font("Inter", Font.PLAIN, 12));
        validity.setForeground(new Color(70, 70, 70));
        validity.setBorder(new EmptyBorder(8, 4, 0, 0));
        body.add(validity);
        return body;
    }

    private JPanel createMarketTable() {
        JPanel table = new JPanel(new BorderLayout());
        table.setPreferredSize(new Dimension(0, 332));
        table.setMaximumSize(new Dimension(Integer.MAX_VALUE, 332));
        table.setBackground(new Color(242, 243, 242));
        table.setBorder(BorderFactory.createLineBorder(
                new Color(226, 230, 228)
        ));

        String[] headers = {"Varlık", "Alış", "Satış", "Günlük Değişim", "İşlemler"};
        JPanel header = new JPanel(new GridLayout(1, headers.length));
        header.setPreferredSize(new Dimension(0, 44));
        header.setBackground(NAVY);
        for (String text : headers) {
            JLabel label = new JLabel(text);
            label.setForeground(Color.WHITE);
            label.setFont(new Font("Inter", Font.PLAIN, 13));
            label.setBorder(new EmptyBorder(0, 14, 0, 8));
            header.add(label);
        }

        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.add(createMarketRow(0, "Amerikan Doları", "USD"));
        rows.add(createMarketRow(1, "Euro", "EUR"));
        rows.add(createMarketRow(2, "İngiliz Sterlini", "GBP"));
        rows.add(createMarketRow(3, "Altın (gram)", "XAU"));

        table.add(header, BorderLayout.NORTH);
        table.add(rows, BorderLayout.CENTER);
        return table;
    }

    private JPanel createMarketRow(int index, String name, String code) {
        JPanel row = new JPanel(new GridLayout(1, 5));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 72));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        row.setBorder(BorderFactory.createMatteBorder(
                0, 0, 1, 0, new Color(225, 225, 225)
        ));

        JLabel asset = new JLabel("<html>" + name + "<br><small>" + code + "</small></html>");
        asset.setBorder(new EmptyBorder(0, 14, 0, 8));
        row.add(asset);
        priceLabels[index][0] = createValueLabel(formatPrice(prices[index]));
        priceLabels[index][1] = createValueLabel(formatPrice(prices[index] * 1.002));
        priceLabels[index][2] = createValueLabel("0.00%");
        row.add(priceLabels[index][0]);
        row.add(priceLabels[index][1]);
        row.add(priceLabels[index][2]);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 20));
        actions.setOpaque(false);
        actions.add(createActionButton("Al", index, name, code));
        actions.add(createActionButton("Sat", index, name, code));
        row.add(actions);
        return row;
    }

    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Inter", Font.PLAIN, 13));
        return label;
    }

    private String formatPrice(double price) {
        return String.format("%.2f", price);
    }

    private void startMarketTimer() {
        Timer timer = new Timer(30_000, e -> refreshMarketPrices());
        timer.setRepeats(true);
        timer.start();
    }

    private void refreshMarketPrices() {
        for (int i = 0; i < prices.length; i++) {
            double percentage = (random.nextDouble() * 0.02) - 0.01;
            prices[i] *= 1 + percentage;
            priceLabels[i][0].setText(formatPrice(prices[i]));
            priceLabels[i][1].setText(formatPrice(prices[i] * 1.002));
            priceLabels[i][2].setText(String.format("%+.2f%%", percentage * 100));
        }
        updateLabel.setText("Son güncelleme: " + LocalTime.now()
                .format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        revalidate();
        repaint();
    }

    private JButton createActionButton(String text, int index,
                                       String name, String code) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(58, 32));
        button.setFocusPainted(false);
        button.setBackground(text.equals("Al")
                ? NAVY
                : new Color(220, 220, 220));
        button.setForeground(text.equals("Al")
                ? Color.WHITE
                : Color.BLACK);
        if (text.equals("Al") || text.equals("Sat")) {
            button.addActionListener(e -> {
                Window window = SwingUtilities.getWindowAncestor(this);
                JFrame owner = window instanceof JFrame ? (JFrame) window : null;
                if (text.equals("Al")) {
                    new BuyInvestmentDialog(owner, name, code, prices[index]).setVisible(true);
                } else {
                    // Satış fiyatı alış fiyatından biraz yüksek tutulur (spread).
                    new SellInvestmentDialog(owner, name, code, prices[index] * 1.002).setVisible(true);
                }
            });
        }
        return button;
    }
}
