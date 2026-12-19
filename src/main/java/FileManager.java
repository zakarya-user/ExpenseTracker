import java.io.*;
import java.util.*;

public class FileManager {
    public static final String TX_FILE = "transactions.csv";
    public static final String CAT_FILE = "categories.csv";
    public static final String SET_FILE = "settings.txt";

    public static List<Transaction> loadTransactions() {
        List<Transaction> list = new ArrayList<>();
        File f = new File(TX_FILE);
        if (!f.exists()) return list;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",", 6);
                if (p.length == 6) {
                    list.add(new Transaction(
                        Integer.parseInt(p[0].trim()), p[1].trim(), p[2].trim(),
                        Double.parseDouble(p[3].trim()), p[4].trim(), p[5].trim()
                    ));
                }
            }
        } catch (Exception ignored) { }
        return list;
    }

    public static void saveTransactions(List<Transaction> list) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(TX_FILE))) {
            for (Transaction t : list) {
                String desc = t.getDescription().replace(",", " ").replace("\n", " ");
                String cat = t.getCategory().replace(",", " ");
                pw.println(t.getId() + "," + t.getType() + "," + cat + "," + t.getAmount() + "," + desc + "," + t.getDate());
            }
        } catch (Exception ignored) { }
    }

    public static Map<String, List<String>> loadCategories() {
        Map<String, List<String>> map = new HashMap<>();
        map.put("Income", new ArrayList<>(Arrays.asList("Salary", "Business", "Investment", "Other Income")));
        map.put("Expense", new ArrayList<>(Arrays.asList("Food", "Transportation", "Shopping", "Bills", "Education", "Healthcare", "Entertainment", "Other Expenses")));
        File f = new File(CAT_FILE);
        if (!f.exists()) return map;
        map.get("Income").clear();
        map.get("Expense").clear();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",", 2);
                if (p.length == 2 && map.containsKey(p[0].trim())) {
                    map.get(p[0].trim()).add(p[1].trim());
                }
            }
        } catch (Exception ignored) { }
        return map;
    }

    public static void saveCategories(List<String> income, List<String> expense) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(CAT_FILE))) {
            for (String c : income) pw.println("Income," + c.replace(",", " "));
            for (String c : expense) pw.println("Expense," + c.replace(",", " "));
        } catch (Exception ignored) { }
    }

    public static String loadCurrency() {
        File f = new File(SET_FILE);
        if (!f.exists()) return "$";
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String s = br.readLine();
            return (s == null || s.trim().isEmpty()) ? "$" : s.trim();
        } catch (Exception e) { return "$"; }
    }

    public static void saveCurrency(String currency) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(SET_FILE))) {
            pw.println(currency);
        } catch (Exception ignored) { }
    }
}