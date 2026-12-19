import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Main extends JFrame {

    // Palette
    public static final Color PRIMARY = Color.decode("#166534");
    public static final Color PRIMARY_HOVER = Color.decode("#15803D");
    public static final Color SECONDARY = Color.decode("#10B981");
    public static final Color BG = Color.decode("#F3F4F6");
    public static final Color CARD = Color.decode("#FFFFFF");
    public static final Color TEXT = Color.decode("#1F2937");
    public static final Color MUTED = Color.decode("#6B7280");
    public static final Color BORDER = Color.decode("#E5E7EB");
    public static final Color EXPENSE = Color.decode("#DC2626");
    public static final Color MINT = Color.decode("#BBF7D0");

    // Screen Keys
    public static final String DASHBOARD = "DASHBOARD";
    public static final String TRANSACTIONS = "TRANSACTIONS";
    public static final String ADD_TRANSACTION = "ADD_TRANSACTION";
    public static final String CATEGORIES = "CATEGORIES";
    public static final String REPORTS = "REPORTS";
    public static final String SETTINGS = "SETTINGS";

    // Shared Data Manager & Screens
    public final TransactionManager manager = new TransactionManager();
    private final Dashboard dashboard;
    private final Transactions transactionsView;
    private final TransactionForm formView;
    private final Categories categoriesView;
    private final Reports reportsView;
    private final Settings settingsView;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final JLabel pageTitleLabel = new JLabel("Dashboard");
    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();

    public Main() {
        super("Expense Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 720);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Left Sidebar
        add(createSidebar(), BorderLayout.WEST);

        // Right Workspace (Header + CardLayout)
        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setBackground(BG);
        workspace.add(createHeader(), BorderLayout.NORTH);

        // Initialize all 6 screens
        dashboard = new Dashboard(this);
        transactionsView = new Transactions(this);
        formView = new TransactionForm(this);
        categoriesView = new Categories(this);
        reportsView = new Reports(this);
        settingsView = new Settings(this);

        cardPanel.setBackground(BG);
        cardPanel.setBorder(new EmptyBorder(24, 24, 24, 24));
        cardPanel.add(dashboard, DASHBOARD);
        cardPanel.add(transactionsView, TRANSACTIONS);
        cardPanel.add(formView, ADD_TRANSACTION);
        cardPanel.add(categoriesView, CATEGORIES);
        cardPanel.add(reportsView, REPORTS);
        cardPanel.add(settingsView, SETTINGS);

        workspace.add(cardPanel, BorderLayout.CENTER);
        add(workspace, BorderLayout.CENTER);

        showScreen(DASHBOARD, "Dashboard");
    }

    public void refreshAll() {
        dashboard.refresh();
        transactionsView.refresh();
        formView.refresh();
        categoriesView.refresh();
        reportsView.refresh();
        settingsView.refresh();
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(PRIMARY);
        sidebar.setPreferredSize(new Dimension(240, 720));
        sidebar.setBorder(new EmptyBorder(24, 18, 20, 18));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setOpaque(false);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel logoBadge = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SECONDARY);
                g2.fill(new RoundRectangle2D.Double(0, 0, 38, 38, 10, 10));
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawRoundRect(9, 11, 20, 16, 4, 4);
                g2.drawLine(13, 21, 17, 17);
                g2.drawLine(17, 17, 21, 20);
                g2.drawLine(21, 20, 26, 15);
                g2.dispose();
            }
        };
        logoBadge.setOpaque(false);
        logoBadge.setPreferredSize(new Dimension(38, 38));

        JPanel brandText = new JPanel(new GridLayout(2, 1));
        brandText.setOpaque(false);
        JLabel appTitle = new JLabel("Expense Tracker");
        appTitle.setForeground(Color.WHITE);
        appTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        JLabel appSub = new JLabel("Personal Finance");
        appSub.setForeground(MINT);
        appSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        brandText.add(appTitle);
        brandText.add(appSub);

        brand.add(logoBadge, BorderLayout.WEST);
        brand.add(brandText, BorderLayout.CENTER);
        top.add(brand);
        top.add(Box.createVerticalStrut(20));

        JPanel divider = new JPanel();
        divider.setBackground(new Color(255, 255, 255, 40));
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setPreferredSize(new Dimension(200, 1));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(divider);
        top.add(Box.createVerticalStrut(18));

        addNavItem(top, "Dashboard", DASHBOARD, "home");
        addNavItem(top, "Transactions", TRANSACTIONS, "list");
        addNavItem(top, "Add Transaction", ADD_TRANSACTION, "plus");
        addNavItem(top, "Categories", CATEGORIES, "folder");
        addNavItem(top, "Reports", REPORTS, "chart");
        addNavItem(top, "Settings", SETTINGS, "gear");

        sidebar.add(top, BorderLayout.NORTH);

        JLabel footer = new JLabel("v1.0   Local Storage");
        footer.setForeground(new Color(187, 247, 208, 190));
        footer.setFont(new Font("SansSerif", Font.PLAIN, 11));
        footer.setHorizontalAlignment(SwingConstants.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    private void addNavItem(JPanel container, String label, String key, String iconType) {
        NavButton btn = new NavButton(label, new SimpleIcon(iconType, Color.WHITE));
        btn.addActionListener(e -> showScreen(key, label));
        navButtons.put(key, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(6));
    }

    public void showScreen(String key, String title) {
        cardLayout.show(cardPanel, key);
        pageTitleLabel.setText(title);
        for (Map.Entry<String, NavButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(key));
        }
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CARD);
        header.setPreferredSize(new Dimension(940, 60));
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
            new EmptyBorder(0, 24, 0, 24)
        ));

        pageTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        pageTitleLabel.setForeground(TEXT);

        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy"));
        JLabel dateLabel = new JLabel(today);
        dateLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        dateLabel.setForeground(MUTED);

        header.add(pageTitleLabel, BorderLayout.WEST);
        header.add(dateLabel, BorderLayout.EAST);
        return header;
    }

    // Reusable Rounded Panel
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color fillColor;
        private final Color borderColor;

        public RoundedPanel(int radius, Color fillColor, Color borderColor) {
            this.radius = radius;
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(fillColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, radius, radius));
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.draw(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Reusable Rounded Action Button
    public static class RoundedButton extends JButton {
        private final Color bgColor;
        private final Color hoverColor;
        private final Color strokeColor;
        private boolean hovered;

        public RoundedButton(String text, Color bgColor, Color fgColor, Color hoverColor, Color strokeColor) {
            super(text);
            this.bgColor = bgColor;
            this.hoverColor = hoverColor;
            this.strokeColor = strokeColor;
            setForeground(fgColor);
            setFont(new Font("SansSerif", Font.BOLD, 13));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 18, 9, 18));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hovered ? hoverColor : bgColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
            if (strokeColor != null) {
                g2.setColor(strokeColor);
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Custom Sidebar Navigation Button
    private static class NavButton extends JButton {
        private boolean active;
        private boolean hovered;

        NavButton(String text, Icon icon) {
            super(text, icon);
            setHorizontalAlignment(SwingConstants.LEFT);
            setIconTextGap(12);
            setFont(new Font("SansSerif", Font.PLAIN, 13));
            setForeground(new Color(220, 252, 231));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 14, 10, 14));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            setFont(new Font("SansSerif", active ? Font.BOLD : Font.PLAIN, 13));
            setForeground(active ? Color.WHITE : new Color(220, 252, 231));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (active || hovered) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(active ? SECONDARY : PRIMARY_HOVER);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    // Minimalist Vector Icons
    private static class SimpleIcon implements Icon {
        private final String type;
        private final Color color;

        SimpleIcon(String type, Color color) {
            this.type = type;
            this.color = color;
        }

        @Override public int getIconWidth() { return 18; }
        @Override public int getIconHeight() { return 18; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (type) {
                case "home":
                    g2.drawPolygon(new int[]{x + 2, x + 9, x + 16}, new int[]{y + 8, y + 2, y + 8}, 3);
                    g2.drawRect(x + 4, y + 8, 10, 8);
                    break;
                case "list":
                    g2.drawLine(x + 3, y + 6, x + 15, y + 6);
                    g2.drawLine(x + 12, y + 3, x + 15, y + 6);
                    g2.drawLine(x + 15, y + 12, x + 3, y + 12);
                    g2.drawLine(x + 6, y + 9, x + 3, y + 12);
                    break;
                case "plus":
                    g2.drawOval(x + 2, y + 2, 14, 14);
                    g2.drawLine(x + 9, y + 6, x + 9, y + 12);
                    g2.drawLine(x + 6, y + 9, x + 12, y + 9);
                    break;
                case "folder":
                    g2.drawRoundRect(x + 2, y + 5, 14, 10, 3, 3);
                    g2.drawLine(x + 2, y + 5, x + 7, y + 5);
                    g2.drawLine(x + 7, y + 5, x + 8, y + 3);
                    break;
                case "chart":
                    g2.drawLine(x + 2, y + 15, x + 16, y + 15);
                    g2.drawLine(x + 2, y + 3, x + 2, y + 15);
                    g2.drawPolyline(new int[]{x + 4, x + 8, x + 11, x + 15},
                                    new int[]{y + 12, y + 8, y + 10, y + 5}, 4);
                    break;
                case "gear":
                    g2.drawOval(x + 5, y + 5, 8, 8);
                    g2.drawOval(x + 2, y + 2, 14, 14);
                    break;
            }
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) { }
        EventQueue.invokeLater(() -> new Main().setVisible(true));
    }
}