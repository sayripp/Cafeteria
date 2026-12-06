package com.cashierpro.model;

import java.util.*;

public class Transaction implements Exportable {
    private String invoiceNo;
    private String dateTime;
    private String cashierName;
    private ArrayList<CartItem> items;
    private double subtotal;
    private double discountPercent;
    private double taxPercent;
    private double total;
    private double paid;
    private double change;
    private String paymentMethod;

    public Transaction(String invoiceNo, String dateTime, String cashierName,
                       ArrayList<CartItem> items, double subtotal, double discountPercent,
                       double taxPercent, double total, double paid, double change,
                       String paymentMethod) {
        assert total >= 0 : "Total transaksi tidak boleh negatif";
        assert paid >= total : "Nominal bayar kurang dari total";
        this.invoiceNo = invoiceNo;
        this.dateTime = dateTime;
        this.cashierName = cashierName;
        this.items = new ArrayList<>(items);
        this.subtotal = subtotal;
        this.discountPercent = discountPercent;
        this.taxPercent = taxPercent;
        this.total = total;
        this.paid = paid;
        this.change = change;
        this.paymentMethod = paymentMethod;
    }

    public String getInvoiceNo() { return invoiceNo; }
    public String getDateTime() { return dateTime; }
    public String getCashierName() { return cashierName; }
    public ArrayList<CartItem> getItems() { return items; }
    public double getSubtotal() { return subtotal; }
    public double getDiscountPercent() { return discountPercent; }
    public double getTaxPercent() { return taxPercent; }
    public double getTotal() { return total; }
    public double getPaid() { return paid; }
    public double getChange() { return change; }
    public String getPaymentMethod() { return paymentMethod; }

    public int getTotalQty() {
        int sum = 0;
        for (CartItem ci : items) sum += ci.getQty();
        return sum;
    }

    public String serializeItems() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            CartItem ci = items.get(i);
            if (i > 0) sb.append(";");
            sb.append(ci.getProduct().getCode()).append("|")
              .append(ci.getProduct().getName().replace("|", " ").replace(";", " ").replace(",", " ")).append("|")
              .append((long) ci.getProduct().getPrice()).append("|")
              .append(ci.getQty());
        }
        return sb.toString();
    }

    @Override
    public String toCsvRow() {
        String safeCashier = cashierName == null ? "" : cashierName.replace(",", " ");
        return String.format(Locale.US, "%s,%s,%s,%s,%.0f,%.1f,%.1f,%.0f,%.0f,%.0f,%s",
                invoiceNo, dateTime, safeCashier, paymentMethod,
                subtotal, discountPercent, taxPercent, total, paid, change, serializeItems());
    }
}
