import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Categories extends JPanel {
    private final Main app;
    private final DefaultListModel<String> incomeModel = new DefaultListModel<>();
    private final DefaultListModel<String> expenseModel = new DefaultListModel<>();

    public Categories(Main app) {
        this.app = app;
        setLayout(new GridLayout(1, 2, 20, 0));
        setBackground(Main.BG);

        add(createCategoryCard("Income Categories", "Income", incomeModel, Main.SECONDARY));
        add(createCategoryCard("Expense Categories", "Expense", expenseModel, Main.EXPENSE));
        refresh();
    }

    private JPanel createCategoryCard(String title, String type, DefaultListModel<String> model, Color accent) {
        Main.RoundedPanel card = new Main.RoundedPanel(14, Main.CARD, Main.BORDER);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(20, 22, 20, 22));

        JLabel header = new JLabel(title);
        header.setFont(new Font("SansSerif", Font.BOLD, 16));
        header.setForeground(accent);

        JList<String> list = new JList<>(model);
        list.setFont(new Font("SansSerif", Font.PLAIN, 13));
        list.setFixedCellHeight(34);
        list.setSelectionBackground(new Color(236, 253, 245));
        list.setSelectionForeground(Main.TEXT);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createLineBorder(Main.BORDER));

        JTextField input = new JTextField();
        input.setPreferredSize(new Dimension(160, 34));
        input.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Main.BORDER), new EmptyBorder(4, 10, 4, 10)
        ));

        Main.RoundedButton addBtn = new Main.RoundedButton("Add", Main.SECONDARY, Color.WHITE, Main.PRIMARY_HOVER, null);
        addBtn.addActionListener(e -> {
            String name = input.getText().trim();
            if (app.manager.addCategory(type, name)) {
                input.setText("");
                app.refreshAll();
            } else {
                JOptionPane.showMessageDialog(this, "Enter a unique category name.", "Notice", JOptionPane.WARNING_MESSAGE);
            }
        });

        Main.RoundedButton delBtn = new Main.RoundedButton("Delete", Main.CARD, Main.EXPENSE, Main.BG, Main.BORDER);
        delBtn.addActionListener(e -> {
            String sel = list.getSelectedValue();
            if (sel != null) {
                app.manager.removeCategory(type, sel);
                app.refreshAll();
            }
        });

        JPanel controls = new JPanel(new BorderLayout(8, 8));
        controls.setOpaque(false);
        controls.add(input, BorderLayout.CENTER);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btns.setOpaque(false);
        btns.add(addBtn);
        btns.add(delBtn);
        controls.add(btns, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(controls, BorderLayout.SOUTH);
        return card;
    }

    public void refresh() {
        incomeModel.clear();
        for (String c : app.manager.getCategories("Income")) incomeModel.addElement(c);
        expenseModel.clear();
        for (String c : app.manager.getCategories("Expense")) expenseModel.addElement(c);
    }
}