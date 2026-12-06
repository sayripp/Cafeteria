package com.cashierpro.data;

import java.io.*;
import java.text.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import com.cashierpro.model.*;

public class StoreData {
    private static StoreData instance;
    private ArrayList<Product> products = new ArrayList<>();
    private ArrayList<Transaction> transactions = new ArrayList<>();
    private int invoiceCounter = 1;

    private final File productsFile = new File("cashierpro_products.csv");
    private final File transactionsFile = new File("cashierpro_transactions.csv");

    private StoreData() {
        if (!loadProductsFromCsv()) {
            seedDefaultProducts();
            saveProductsToCsv();
        }
        loadTransactionsFromCsv();
    }

    public static StoreData getInstance() {
        if (instance == null) {
            instance = new StoreData();
        }
        return instance;
    }

    private void seedDefaultProducts() {
        products.add(new Product("PRD001", "Kopi Susu Gula Aren", "Minuman", 18000, 45));
        products.add(new Product("PRD002", "Americano Iced", "Minuman", 15000, 50));
        products.add(new Product("PRD003", "Matcha Latte", "Minuman", 22000, 30));
        products.add(new Product("PRD004", "Teh Tarik Dingin", "Minuman", 12000, 40));
        products.add(new Product("PRD005", "Air Mineral 600ml", "Minuman", 5000, 100));
        products.add(new Product("PRD006", "Nasi Goreng Spesial", "Makanan", 28000, 25));
        products.add(new Product("PRD007", "Mie Goreng Jawa", "Makanan", 24000, 20));
        products.add(new Product("PRD008", "Roti Bakar Coklat Keju", "Snack", 16000, 35));
        products.add(new Product("PRD009", "Kentang Goreng", "Snack", 15000, 40));
        products.add(new Product("PRD010", "Croissant Butter", "Snack", 19000, 18));
    }

    // Generic method untuk menulis list Exportable apapun ke CSV (Generics + Polymorphism)
    public <T extends Exportable> void writeCsv(File target, String header, ArrayList<T> data) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(target))) {
            pw.println(header);
            for (T item : data) {
                pw.println(item.toCsvRow());
            }
        }
    }

    public ArrayList<Product> getProducts() {
        return products;
    }

    public Product findProductByCode(String code) {
        for (Product p : products) {
            if (p.getCode().equalsIgnoreCase(code)) return p;
        }
        return null;
    }

    public void addProduct(Product p) {
        products.add(p);
        saveProductsToCsv();
    }

    public void removeProduct(Product p) {
        products.remove(p);
        saveProductsToCsv();
    }

    public void saveProductsToCsv() {
        try {
            writeCsv(productsFile, "code,name,category,price,stock", products);
        } catch (IOException ignored) {}
    }

    private boolean loadProductsFromCsv() {
        if (!productsFile.exists()) return false;
        try (BufferedReader br = new BufferedReader(new FileReader(productsFile))) {
            String line = br.readLine();
            if (line == null) return false;
            products.clear();
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    products.add(new Product(
                            parts[0].trim(),
                            parts[1].trim(),
                            parts[2].trim(),
                            Double.parseDouble(parts[3].trim()),
                            Integer.parseInt(parts[4].trim())
                    ));
                }
            }
            return !products.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public ArrayList<Transaction> getTransactions() {
        return transactions;
    }

    public void addTransaction(Transaction t) {
        transactions.add(0, t);
        saveProductsToCsv();
        saveTransactionsToCsv();
    }

    public void saveTransactionsToCsv() {
        try {
            writeCsv(transactionsFile,
                    "Invoice,Tanggal,Kasir,Metode,Subtotal,Diskon(%),PPN(%),Total,Bayar,Kembalian,Items",
                    transactions);
        } catch (IOException ignored) {}
    }

    private void loadTransactionsFromCsv() {
        if (!transactionsFile.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(transactionsFile))) {
            String line = br.readLine();
            if (line == null) return;
            transactions.clear();
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 10) {
                    ArrayList<CartItem> items = new ArrayList<>();
                    if (parts.length >= 11 && !parts[10].trim().isEmpty()) {
                        for (String token : parts[10].split(";")) {
                            String[] f = token.split("\\|");
                            if (f.length >= 4) {
                                Product p = new Product(f[0], f[1], "-", Double.parseDouble(f[2]), 999);
                                items.add(new CartItem(p, Integer.parseInt(f[3])));
                            }
                        }
                    }
                    transactions.add(new Transaction(
                            parts[0].trim(), parts[1].trim(), parts[2].trim(), items,
                            Double.parseDouble(parts[4].trim()),
                            Double.parseDouble(parts[5].trim()),
                            Double.parseDouble(parts[6].trim()),
                            Double.parseDouble(parts[7].trim()),
                            Double.parseDouble(parts[8].trim()),
                            Double.parseDouble(parts[9].trim()),
                            parts[3].trim()
                    ));
                }
            }
            invoiceCounter = transactions.size() + 1;
        } catch (Exception ignored) {}
    }

    public String nextInvoiceNo() {
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return String.format("INV-%s-%04d", datePart, invoiceCounter++);
    }

    public double getTotalRevenue() {
        double sum = 0;
        for (Transaction t : transactions) sum += t.getTotal();
        return sum;
    }

    public static String formatRupiah(double amount) {
        DecimalFormatSymbols sym = new DecimalFormatSymbols(new Locale("id", "ID"));
        sym.setGroupingSeparator('.');
        sym.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("Rp #,##0", sym);
        return df.format(amount);
    }

    public void exportTransactionsCsv(File target) throws IOException {
        writeCsv(target,
                "Invoice,Tanggal,Kasir,Metode,Subtotal,Diskon(%),PPN(%),Total,Bayar,Kembalian,Items",
                transactions);
    }
}
