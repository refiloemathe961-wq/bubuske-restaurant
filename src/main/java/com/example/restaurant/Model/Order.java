package com.example.restaurant.Model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order {

    private final List<MenuItem> items = new ArrayList<>();
    private double amountTendered = 0;
    private String cashierName    = "Guest";

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void addItem(MenuItem item)    { items.add(item);    }
    public void removeItem(MenuItem item) { items.remove(item); }
    public void clearItems()              { items.clear();      }

    public List<MenuItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public double getTotal() {
        return items.stream().mapToDouble(MenuItem::getPrice).sum();
    }

    public double  getChange()    { return amountTendered - getTotal();  }
    public boolean isSufficient() { return amountTendered >= getTotal(); }

    public void   setAmountTendered(double v) { this.amountTendered = v; }
    public void   setCashierName(String n)    { this.cashierName    = n; }
    public double getAmountTendered()         { return amountTendered;   }
    public String getCashierName()            { return cashierName;      }

    public String generateReceipt() {
        String ts = LocalDateTime.now().format(FORMATTER);
        StringBuilder sb = new StringBuilder();

        sb.append("╔══════════════════════════════════════╗\n");
        sb.append("║             KASI KOTA                ║\n");
        sb.append("║   Authentic Lesotho Street Food      ║\n");
        sb.append("║   Maseru, Lesotho  ·  Est. 2008      ║\n");
        sb.append("╠══════════════════════════════════════╣\n");
        sb.append(String.format("  Date    : %s%n", ts));
        sb.append(String.format("  Cashier : %s%n", cashierName));
        sb.append("  ──────────────────────────────────\n");
        sb.append("  ITEMS ORDERED\n");
        sb.append("  ──────────────────────────────────\n");

        String lastCat = "";
        for (MenuItem item : items) {
            if (!item.getCategory().equals(lastCat)) {
                sb.append(String.format(
                        "%n  [ %s ]%n",
                        item.getCategory().toUpperCase()));
                lastCat = item.getCategory();
            }
            sb.append(String.format(
                    "   %-30s M %7.2f%n",
                    item.getName(), item.getPrice()));
        }

        sb.append("\n  ──────────────────────────────────\n");
        sb.append(String.format(
                "  %-30s M %7.2f%n", "TOTAL:", getTotal()));
        sb.append(String.format(
                "  %-30s M %7.2f%n", "CASH TENDERED:", amountTendered));
        sb.append(String.format(
                "  %-30s M %7.2f%n", "CHANGE:", getChange()));
        sb.append("  ══════════════════════════════════\n");
        sb.append("   Khotso! Peace — enjoy your meal.\n");
        sb.append("       Sharp sharp — see you again!\n");
        sb.append("╚══════════════════════════════════════╝\n");

        return sb.toString();
    }

    public String generateLogEntry() {
        String ts = LocalDateTime.now().format(FORMATTER);
        StringBuilder itemList = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            itemList.append(items.get(i).getName());
            if (i < items.size() - 1) itemList.append(", ");
        }
        return String.format(
                "[%s] Cashier: %-20s | Items: %-60s | " +
                        "Total: M%8.2f | Paid: M%8.2f | Change: M%8.2f%n",
                ts, cashierName, itemList,
                getTotal(), amountTendered, getChange()
        );
    }
}