import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Settings extends JPanel {
    private final Main app;
    private final JComboBox<String> currencyBox = new JComboBox<>(new String[]{"$", "€", "£", "SAR ", "YER ", "AED "});
    private final JLabel countLabel = new JLabel();

    public Settings(Main app) {
        this.app = app;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Main.BG);

        // App info card
        Main.RoundedPanel info = createSection("Application Information");
        info.add(makeInfoRow("Name:", "Expense Tracker"));
        info.add(makeInfoRow("Description:", "Personal Income & Expense Management System"));
        info.add(makeInfoRow("Technology:", "Java Swing & AWT (Standard Libraries)"));
        info.add(makeInfoRow("Version:", "1.0"));
        add(info);
        add(Box.createVerticalStrut(16));

        // Currency card
        Main.RoundedPanel curr = createSection("Currency Settings");
        JPanel currRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        currRow.setOpaque(false);
        currRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        currencyBox.setPreferredSize(new Dimension(120, 34));
        Main.RoundedButton applyBtn = new Main.RoundedButton("Apply Currency", Main.SECONDARY, Color.WHITE, Main.PRIMARY_HOVER, null);
        applyBtn.addActionListener(e -> {
            app.manager.setCurrency((String) currencyBox.getSelectedItem());
            app.refreshAll();
            JOptionPane.showMessageDialog(this, "Currency updated!", "Settings", JOptionPane.INFORMATION_MESSAGE);
        });
        currRow.add(new JLabel("Display Currency:"));
        currRow.add(currencyBox);
        currRow.add(applyBtn);
        curr.add(currRow);
        add(curr);
        add(Box.createVerticalStrut(16));

        // Data management card
        Main.RoundedPanel data = createSection("Data Management");
        data.add(makeInfoRow("Storage File:", FileManager.TX_FILE + " (Local CSV)"));
        countLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        countLabel.setForeground(Main.MUTED);
        countLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        data.add(countLabel);
        data.add(Box.createVerticalStrut(12));

        Main.RoundedButton clearBtn = new Main.RoundedButton("Clear All Transactions", Main.EXPENSE, Color.WHITE, new Color(185, 28, 28), null);
        clearBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        clearBtn.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to permanently delete ALL transactions?",
                "Confirm Clear", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok == JOptionPane.YES_OPTION) {
                app.manager.clearAllTransactions();
                app.refreshAll();
            }
        });
        data.add(clearBtn);
        add(data);
        refresh();
    }

    private Main.RoundedPanel createSection(String title) {
        Main.RoundedPanel card = new Main.RoundedPanel(14, Main.CARD, Main.BORDER);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(20, 22, 20, 22));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.BOLD, 16));
        t.setForeground(Main.TEXT);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(t);
        card.add(Box.createVerticalStrut(12));
        return card;
    }

    private JLabel makeInfoRow(String key, String val) {
        JLabel l = new JLabel(key + "  " + val);
        l.setFont(new Font("SansSerif", Font.PLAIN, 13));
        l.setForeground(Main.TEXT);
        l.setBorder(new EmptyBorder(2, 0, 2, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    public void refresh() {
        currencyBox.setSelectedItem(app.manager.getCurrency());
        countLabel.setText("Stored Transactions:  " + app.manager.getTransactions().size());
    }
}