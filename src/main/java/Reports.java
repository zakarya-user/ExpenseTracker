import java.awt.*;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class Reports extends JPanel {
    private final Main app;
    private final JLabel incomeVal = new JLabel();
    private final JLabel expenseVal = new JLabel();
    private final JLabel netVal = new JLabel();
    private final JPanel categoryBarsPanel = new JPanel();
    private final DefaultTableModel monthlyModel;

    public Reports(Main app) {
        this.app = app;
        setLayout(new BorderLayout(0, 20));
        setBackground(Main.BG);

        // Top 3 KPI summary cards
        JPanel kpis = new JPanel(new GridLayout(1, 3, 16, 0));
        kpis.setOpaque(false);
        kpis.add(makeStat("Total Income", incomeVal, Main.SECONDARY));
        kpis.add(makeStat("Total Expenses", expenseVal, Main.EXPENSE));
        kpis.add(makeStat("Net Balance", netVal, Main.TEXT));

        // Bottom 2 cards
        JPanel bottom = new JPanel(new GridLayout(1, 2, 18, 0));
        bottom.setOpaque(false);

        // Expenses by category bars
        Main.RoundedPanel catCard = new Main.RoundedPanel(14, Main.CARD, Main.BORDER);
        catCard.setLayout(new BorderLayout(0, 12));
        catCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        JLabel catTitle = new JLabel("Expenses by Category");
        catTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        catTitle.setForeground(Main.TEXT);

        categoryBarsPanel.setOpaque(false);
        categoryBarsPanel.setLayout(new BoxLayout(categoryBarsPanel, BoxLayout.Y_AXIS));
        JScrollPane barScroll = new JScrollPane(categoryBarsPanel);
        barScroll.setBorder(null);
        barScroll.getViewport().setBackground(Main.CARD);
        catCard.add(catTitle, BorderLayout.NORTH);
        catCard.add(barScroll, BorderLayout.CENTER);

        // Monthly summary table
        Main.RoundedPanel monthCard = new Main.RoundedPanel(14, Main.CARD, Main.BORDER);
        monthCard.setLayout(new BorderLayout(0, 12));
        monthCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        JLabel monthTitle = new JLabel("Monthly Financial Summary");
        monthTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        monthTitle.setForeground(Main.TEXT);

        monthlyModel = new DefaultTableModel(new String[]{"Month", "Income", "Expenses", "Net"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable mTable = new JTable(monthlyModel);
        mTable.setRowHeight(36);
        mTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        mTable.setShowVerticalLines(false);
        mTable.setGridColor(Main.BORDER);
        JScrollPane mScroll = new JScrollPane(mTable);
        mScroll.setBorder(BorderFactory.createLineBorder(Main.BORDER));
        mScroll.getViewport().setBackground(Main.CARD);
        monthCard.add(monthTitle, BorderLayout.NORTH);
        monthCard.add(mScroll, BorderLayout.CENTER);

        bottom.add(catCard);
        bottom.add(monthCard);

        add(kpis, BorderLayout.NORTH);
        add(bottom, BorderLayout.CENTER);
        refresh();
    }

    private JPanel makeStat(String label, JLabel valueLbl, Color color) {
        Main.RoundedPanel card = new Main.RoundedPanel(14, Main.CARD, Main.BORDER);
        card.setLayout(new GridLayout(2, 1, 0, 6));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));
        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", Font.PLAIN, 13));
        l.setForeground(Main.MUTED);
        valueLbl.setFont(new Font("SansSerif", Font.BOLD, 24));
        valueLbl.setForeground(color);
        card.add(l);
        card.add(valueLbl);
        return card;
    }

    public void refresh() {
        double inc = app.manager.getTotalIncome();
        double exp = app.manager.getTotalExpenses();
        incomeVal.setText(app.manager.formatMoney(inc));
        expenseVal.setText(app.manager.formatMoney(exp));
        netVal.setText(app.manager.formatMoney(inc - exp));

        categoryBarsPanel.removeAll();
        Map<String, Double> byCat = app.manager.getExpensesByCategory();
        if (byCat.isEmpty()) {
            JLabel empty = new JLabel("No expense data yet.");
            empty.setForeground(Main.MUTED);
            categoryBarsPanel.add(empty);
        } else {
            for (Map.Entry<String, Double> e : byCat.entrySet()) {
                int pct = exp > 0 ? (int) Math.round((e.getValue() / exp) * 100) : 0;
                JPanel row = new JPanel(new BorderLayout(0, 4));
                row.setOpaque(false);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
                JPanel labels = new JPanel(new BorderLayout());
                labels.setOpaque(false);
                labels.add(new JLabel(e.getKey()), BorderLayout.WEST);
                labels.add(new JLabel(app.manager.formatMoney(e.getValue()) + " (" + pct + "%)"), BorderLayout.EAST);

                JProgressBar bar = new JProgressBar(0, 100);
                bar.setValue(pct);
                bar.setForeground(Main.EXPENSE);
                bar.setBackground(Main.BG);
                bar.setBorderPainted(false);
                bar.setPreferredSize(new Dimension(200, 10));

                row.add(labels, BorderLayout.NORTH);
                row.add(bar, BorderLayout.CENTER);
                categoryBarsPanel.add(row);
                categoryBarsPanel.add(Box.createVerticalStrut(10));
            }
        }
        categoryBarsPanel.revalidate();
        categoryBarsPanel.repaint();

        monthlyModel.setRowCount(0);
        for (Map.Entry<String, double[]> e : app.manager.getMonthlySummary().entrySet()) {
            double mInc = e.getValue()[0], mExp = e.getValue()[1];
            monthlyModel.addRow(new Object[]{
                e.getKey(),
                app.manager.formatMoney(mInc),
                app.manager.formatMoney(mExp),
                app.manager.formatMoney(mInc - mExp)
            });
        }
    }
}