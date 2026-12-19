import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;

public class Dashboard extends JPanel {
    private final Main app;
    private final JLabel incLbl = new JLabel();
    private final JLabel expLbl = new JLabel();
    private final JLabel balLbl = new JLabel();
    private final JLabel cntLbl = new JLabel();
    private final DefaultTableModel model;

    public Dashboard(Main app) {
        this.app = app;
        setLayout(new BorderLayout(0, 20));
        setBackground(Main.BG);

        JPanel top = new JPanel(new BorderLayout(0, 18));
        top.setOpaque(false);

        // Welcome row
        JPanel welcomeRow = new JPanel(new BorderLayout());
        welcomeRow.setOpaque(false);
        JPanel wl = new JPanel(new GridLayout(2, 1, 0, 3));
        wl.setOpaque(false);
        JLabel welcome = new JLabel("Welcome back!");
        welcome.setFont(new Font("SansSerif", Font.BOLD, 22));
        welcome.setForeground(Main.TEXT);
        JLabel sub = new JLabel("Manage your income and expenses today");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sub.setForeground(Main.MUTED);
        wl.add(welcome); wl.add(sub);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        actions.setOpaque(false);
        Main.RoundedButton addBtn = new Main.RoundedButton("+ Add Transaction", Main.SECONDARY, Color.WHITE, Main.PRIMARY_HOVER, null);
        addBtn.addActionListener(e -> app.showScreen(Main.ADD_TRANSACTION, "Add Transaction"));
        Main.RoundedButton repBtn = new Main.RoundedButton("View Reports", Main.CARD, Main.TEXT, Main.BG, Main.BORDER);
        repBtn.addActionListener(e -> app.showScreen(Main.REPORTS, "Reports"));
        actions.add(addBtn); actions.add(repBtn);
        welcomeRow.add(wl, BorderLayout.WEST);
        welcomeRow.add(actions, BorderLayout.EAST);

        // 4 KPI Cards
        JPanel kpis = new JPanel(new GridLayout(1, 4, 16, 0));
        kpis.setOpaque(false);
        kpis.add(makeKpi("Total Income", incLbl, Main.SECONDARY));
        kpis.add(makeKpi("Total Expenses", expLbl, Main.EXPENSE));
        kpis.add(makeKpi("Current Balance", balLbl, Main.TEXT));
        kpis.add(makeKpi("Total Transactions", cntLbl, Main.TEXT));

        top.add(welcomeRow, BorderLayout.NORTH);
        top.add(kpis, BorderLayout.CENTER);

        // Recent table card
        Main.RoundedPanel card = new Main.RoundedPanel(14, Main.CARD, Main.BORDER);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(18, 20, 16, 20));
        JPanel h = new JPanel(new BorderLayout());
        h.setOpaque(false);
        JLabel title = new JLabel("Recent Transactions");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(Main.TEXT);
        JButton viewAll = new JButton("View All");
        viewAll.setFont(new Font("SansSerif", Font.BOLD, 13));
        viewAll.setForeground(Main.SECONDARY);
        viewAll.setBorderPainted(false); viewAll.setContentAreaFilled(false); viewAll.setFocusPainted(false);
        viewAll.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        viewAll.addActionListener(e -> app.showScreen(Main.TRANSACTIONS, "Transactions"));
        h.add(title, BorderLayout.WEST);
        h.add(viewAll, BorderLayout.EAST);

        model = new DefaultTableModel(new String[]{"ID", "Type", "Category", "Amount", "Description", "Date"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Main.BORDER));
        scroll.getViewport().setBackground(Main.CARD);

        card.add(h, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(card, BorderLayout.CENTER);
        refresh();
    }

    private JPanel makeKpi(String title, JLabel val, Color color) {
        Main.RoundedPanel c = new Main.RoundedPanel(14, Main.CARD, Main.BORDER);
        c.setLayout(new GridLayout(2, 1, 0, 8));
        c.setBorder(new EmptyBorder(18, 20, 18, 20));
        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.PLAIN, 13));
        t.setForeground(Main.MUTED);
        val.setFont(new Font("SansSerif", Font.BOLD, 24));
        val.setForeground(color);
        c.add(t); c.add(val);
        return c;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(40);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(Main.TEXT);
        table.setBackground(Main.CARD);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(Main.BORDER);
        table.setSelectionBackground(new Color(236, 253, 245));
        table.setSelectionForeground(Main.TEXT);
        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("SansSerif", Font.BOLD, 12));
        th.setForeground(Main.MUTED);
        th.setBackground(new Color(249, 250, 251));
        th.setPreferredSize(new Dimension(th.getWidth(), 38));
        th.setReorderingAllowed(false);

        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                l.setFont(new Font("SansSerif", Font.BOLD, 13));
                l.setForeground(String.valueOf(v).startsWith("+") ? Main.SECONDARY : Main.EXPENSE);
                l.setBorder(new EmptyBorder(0, 6, 0, 6));
                return l;
            }
        });
    }

    public void refresh() {
        incLbl.setText(app.manager.formatMoney(app.manager.getTotalIncome()));
        expLbl.setText(app.manager.formatMoney(app.manager.getTotalExpenses()));
        balLbl.setText(app.manager.formatMoney(app.manager.getBalance()));
        List<Transaction> list = app.manager.getTransactions();
        cntLbl.setText(String.valueOf(list.size()));

        model.setRowCount(0);
        int limit = Math.min(list.size(), 8);
        for (int i = 0; i < limit; i++) {
            Transaction t = list.get(i);
            String sign = "Income".equals(t.getType()) ? "+" : "-";
            model.addRow(new Object[]{
                "#" + t.getId(), t.getType(), t.getCategory(),
                sign + app.manager.formatMoney(t.getAmount()),
                t.getDescription(), t.getDate()
            });
        }
    }
}