import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.*;
import javax.swing.table.*;

public class Transactions extends JPanel {
    private final Main app;
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> filterBox = new JComboBox<>(new String[]{"All", "Income", "Expense"});
    private final DefaultTableModel model;
    private final JTable table;

    public Transactions(Main app) {
        this.app = app;
        setLayout(new BorderLayout(0, 16));
        setBackground(Main.BG);

        // Top toolbar
        Main.RoundedPanel toolbar = new Main.RoundedPanel(12, Main.CARD, Main.BORDER);
        toolbar.setLayout(new BorderLayout(12, 0));
        toolbar.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        searchField.setPreferredSize(new Dimension(220, 34));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Main.BORDER), new EmptyBorder(4, 10, 4, 10)
        ));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refresh(); }
            public void removeUpdate(DocumentEvent e) { refresh(); }
            public void changedUpdate(DocumentEvent e) { refresh(); }
        });
        filterBox.setPreferredSize(new Dimension(120, 34));
        filterBox.addActionListener(e -> refresh());

        left.add(new JLabel("Search:"));
        left.add(searchField);
        left.add(new JLabel("Type:"));
        left.add(filterBox);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        Main.RoundedButton editBtn = new Main.RoundedButton("Edit", Main.CARD, Main.TEXT, Main.BG, Main.BORDER);
        editBtn.addActionListener(e -> editSelected());
        Main.RoundedButton delBtn = new Main.RoundedButton("Delete", Main.EXPENSE, Color.WHITE, new Color(185, 28, 28), null);
        delBtn.addActionListener(e -> deleteSelected());
        right.add(editBtn);
        right.add(delBtn);

        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);

        // Table card
        String[] cols = {"ID", "Type", "Category", "Amount", "Description", "Date"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        Dashboard.styleTable(table);

        Main.RoundedPanel tableCard = new Main.RoundedPanel(14, Main.CARD, Main.BORDER);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Main.BORDER));
        scroll.getViewport().setBackground(Main.CARD);
        tableCard.add(scroll, BorderLayout.CENTER);

        add(toolbar, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
        refresh();
    }

    public void refresh() {
        model.setRowCount(0);
        String q = searchField.getText().trim().toLowerCase();
        String filter = (String) filterBox.getSelectedItem();

        for (Transaction t : app.manager.getTransactions()) {
            if (!"All".equals(filter) && !t.getType().equals(filter)) continue;
            if (!q.isEmpty() && !(t.getCategory().toLowerCase().contains(q)
                    || t.getDescription().toLowerCase().contains(q)
                    || t.getDate().contains(q))) continue;

            String sign = "Income".equals(t.getType()) ? "+" : "-";
            model.addRow(new Object[]{
                "#" + t.getId(), t.getType(), t.getCategory(),
                sign + app.manager.formatMoney(t.getAmount()),
                t.getDescription(), t.getDate()
            });
        }
    }

    private Transaction getSelectedTransaction() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a transaction first.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        int id = Integer.parseInt(model.getValueAt(row, 0).toString().replace("#", ""));
        return app.manager.getTransactions().stream().filter(t -> t.getId() == id).findFirst().orElse(null);
    }

    private void deleteSelected() {
        Transaction t = getSelectedTransaction();
        if (t == null) return;
        int ok = JOptionPane.showConfirmDialog(this, "Delete transaction #" + t.getId() + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            app.manager.deleteTransaction(t.getId());
            app.refreshAll();
        }
    }

    private void editSelected() {
        Transaction t = getSelectedTransaction();
        if (t == null) return;

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Edit Transaction #" + t.getId(), Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(420, 340);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        dialog.getContentPane().setBackground(Main.CARD);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 10, 6, 10);
        g.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Income", "Expense"});
        typeBox.setSelectedItem(t.getType());
        JComboBox<String> catBox = new JComboBox<>();
        Runnable fillCats = () -> {
            catBox.removeAllItems();
            for (String c : app.manager.getCategories((String) typeBox.getSelectedItem())) catBox.addItem(c);
        };
        fillCats.run();
        catBox.setSelectedItem(t.getCategory());
        typeBox.addActionListener(e -> fillCats.run());

        JTextField amountF = new JTextField(String.valueOf(t.getAmount()));
        JTextField descF = new JTextField(t.getDescription());
        JTextField dateF = new JTextField(t.getDate());

        Object[][] rows = {{"Type", typeBox}, {"Category", catBox}, {"Amount", amountF}, {"Description", descF}, {"Date", dateF}};
        for (int i = 0; i < rows.length; i++) {
            g.gridx = 0; g.gridy = i; g.weightx = 0.3;
            dialog.add(new JLabel((String) rows[i][0]), g);
            g.gridx = 1; g.weightx = 0.7;
            dialog.add((Component) rows[i][1], g);
        }

        Main.RoundedButton save = new Main.RoundedButton("Update", Main.SECONDARY, Color.WHITE, Main.PRIMARY_HOVER, null);
        save.addActionListener(e -> {
            try {
                double amt = Double.parseDouble(amountF.getText().trim());
                if (amt <= 0) throw new NumberFormatException();
                LocalDate.parse(dateF.getText().trim());
                app.manager.updateTransaction(t.getId(), (String) typeBox.getSelectedItem(),
                        (String) catBox.getSelectedItem(), amt, descF.getText().trim(), dateF.getText().trim());
                app.refreshAll();
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Please check the amount and date (YYYY-MM-DD).", "Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        g.gridx = 0; g.gridy = rows.length; g.gridwidth = 2;
        g.insets = new Insets(14, 10, 6, 10);
        dialog.add(save, g);
        dialog.setVisible(true);
    }
}