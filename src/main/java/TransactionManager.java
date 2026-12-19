import java.util.*;

public class TransactionManager {
    private final List<Transaction> transactions;
    private final List<String> incomeCategories;
    private final List<String> expenseCategories;
    private String currency;
    private int nextId = 1001;

    public TransactionManager() {
        this.transactions = FileManager.loadTransactions();
        Map<String, List<String>> cats = FileManager.loadCategories();
        this.incomeCategories = cats.get("Income");
        this.expenseCategories = cats.get("Expense");
        this.currency = FileManager.loadCurrency();
        for (Transaction t : transactions) {
            if (t.getId() >= nextId) nextId = t.getId() + 1;
        }
    }

    public List<Transaction> getTransactions() { return transactions; }
    public List<String> getCategories(String type) {
        return "Income".equals(type) ? incomeCategories : expenseCategories;
    }
    public String getCurrency() { return currency; }

    public void setCurrency(String currency) {
        this.currency = currency;
        FileManager.saveCurrency(currency);
    }

    public String formatMoney(double amount) {
        return String.format("%s%,.2f", currency, amount);
    }

    public void addTransaction(String type, String category, double amount, String desc, String date) {
        transactions.add(0, new Transaction(nextId++, type, category, amount, desc, date));
        FileManager.saveTransactions(transactions);
    }

    public void updateTransaction(int id, String type, String category, double amount, String desc, String date) {
        for (Transaction t : transactions) {
            if (t.getId() == id) {
                t.setType(type);
                t.setCategory(category);
                t.setAmount(amount);
                t.setDescription(desc);
                t.setDate(date);
                break;
            }
        }
        FileManager.saveTransactions(transactions);
    }

    public void deleteTransaction(int id) {
        transactions.removeIf(t -> t.getId() == id);
        FileManager.saveTransactions(transactions);
    }

    public void clearAllTransactions() {
        transactions.clear();
        FileManager.saveTransactions(transactions);
    }

    public boolean addCategory(String type, String name) {
        List<String> target = getCategories(type);
        if (name.isEmpty() || target.stream().anyMatch(c -> c.equalsIgnoreCase(name))) return false;
        target.add(name);
        FileManager.saveCategories(incomeCategories, expenseCategories);
        return true;
    }

    public void removeCategory(String type, String name) {
        getCategories(type).remove(name);
        FileManager.saveCategories(incomeCategories, expenseCategories);
    }

    public double getTotalIncome() {
        return transactions.stream().filter(t -> "Income".equals(t.getType())).mapToDouble(Transaction::getAmount).sum();
    }

    public double getTotalExpenses() {
        return transactions.stream().filter(t -> "Expense".equals(t.getType())).mapToDouble(Transaction::getAmount).sum();
    }

    public double getBalance() { return getTotalIncome() - getTotalExpenses(); }

    public Map<String, Double> getExpensesByCategory() {
        Map<String, Double> map = new LinkedHashMap<>();
        for (Transaction t : transactions) {
            if ("Expense".equals(t.getType())) {
                map.merge(t.getCategory(), t.getAmount(), Double::sum);
            }
        }
        return map;
    }

    public Map<String, double[]> getMonthlySummary() {
        Map<String, double[]> map = new TreeMap<>(Collections.reverseOrder());
        for (Transaction t : transactions) {
            String month = t.getDate().length() >= 7 ? t.getDate().substring(0, 7) : t.getDate();
            double[] vals = map.computeIfAbsent(month, k -> new double[2]);
            if ("Income".equals(t.getType())) vals[0] += t.getAmount();
            else vals[1] += t.getAmount();
        }
        return map;
    }
}