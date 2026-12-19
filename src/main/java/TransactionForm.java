import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class TransactionForm extends JPanel {
    private final Main app;
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Income", "Expense"});
    private final JComboBox<String> categoryBox = new JComboBox<>();
    private final JTextField amountField = new JTextField();
    private final JTextField descField = new JTextField();
    private final JTextField dateField = new JTextField(LocalDate.now().toString());

    public TransactionForm(Main app) {
        this.app = app;
        setLayout(new GridBagLayout());
        setBackground(Main.BG);

        Main.RoundedPanel card = new Main.RoundedPanel(14, Main.CARD, Main.BORDER);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(28, 32, 28, 32));
        card.setPreferredSize(new Dimension(540, 440));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7, 6, 7, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        JLabel title = new JLabel("Add New Transaction");
        title.setFont(new Font("SansSerif", Font.BOLD, 19));
        title.setForeground(Main.TEXT);
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        card.add(title, g);

        JLabel sub = new JLabel("Fill in the details below to record income or expense");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(Main.MUTED);
        g.gridy = 1; g.insets = new Insets(0, 6, 16, 6);
        card.add(sub, g);

        g.gridwidth = 1;
        g.insets = new Insets(7, 6, 7, 6);

        styleInput(typeBox);
        styleInput(categoryBox);
        styleInput(amountField);
        styleInput(descField);
        styleInput(dateField);

        typeBox.addActionListener(e -> loadCategories());

        addRow(card, g, 2, "Transaction Type", typeBox);
        addRow(card, g, 3, "Category", categoryBox);
        addRow(card, g, 4, "Amount", amountField);
        addRow(card, g, 5, "Description", descField);
        addRow(card, g, 6, "Date (YYYY-MM-DD)", dateField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);

        Main.RoundedButton cancelBtn = new Main.RoundedButton("Cancel", Main.CARD, Main.TEXT, Main.BG, Main.BORDER);
        cancelBtn.addActionListener(e -> {
            clearForm();
            app.showScreen(Main.DASHBOARD, "Dashboard");
        });

        Main.RoundedButton saveBtn = new Main.RoundedButton("Save Transaction", Main.SECONDARY, Color.WHITE, Main.PRIMARY_HOVER, null);
        saveBtn.addActionListener(e -> save());

        buttons.add(cancelBtn);
        buttons.add(saveBtn);

        g.gridx = 0; g.gridy = 7; g.gridwidth = 2;
        g.insets = new Insets(20, 6, 0, 6);
        card.add(buttons, g);

        add(card);
        refresh();
    }

    private void addRow(JPanel panel, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridx = 0; g.gridy = row; g.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbl.setForeground(Main.TEXT);
        panel.add(lbl, g);
        g.gridx = 1; g.weightx = 0.65;
        panel.add(field, g);
    }

    private void styleInput(JComponent c) {
        c.setFont(new Font("SansSerif", Font.PLAIN, 13));
        c.setPreferredSize(new Dimension(240, 36));
        c.setBackground(Color.WHITE);
        if (c instanceof JTextField) {
            ((JTextField) c).setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Main.BORDER),
                new EmptyBorder(4, 10, 4, 10)
            ));
        }
    }

    private void loadCategories() {
        String type = (String) typeBox.getSelectedItem();
        categoryBox.removeAllItems();
        for (String cat : app.manager.getCategories(type)) {
            categoryBox.addItem(cat);
        }
    }

    private void save() {
        String type = (String) typeBox.getSelectedItem();
        String category = (String) categoryBox.getSelectedItem();
        String desc = descField.getText().trim();
        String date = dateField.getText().trim();
        double amount;

        try {
            amount = Double.parseDouble(amountField.getText().trim());
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid positive amount.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (category == null || category.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a category.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a description.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            LocalDate.parse(date);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Use date format YYYY-MM-DD (e.g. 2026-12-19).", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        app.manager.addTransaction(type, category, amount, desc, date);
        app.refreshAll();
        clearForm();
        JOptionPane.showMessageDialog(this, "Transaction saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        app.showScreen(Main.TRANSACTIONS, "Transactions");
    }

    private void clearForm() {
        amountField.setText("");
        descField.setText("");
        dateField.setText(LocalDate.now().toString());
    }

    public void refresh() {
        loadCategories();
    }
}