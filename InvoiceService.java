package service;

import model.Transaction;
import model.TransactionItem;

import java.math.BigDecimal;


// Prints a formatted invoice to the terminal. 
public class InvoiceService {

    private static final int LINE_WIDTH = 52;

    //  Print invoice for a completed transaction
    public void printInvoice(Transaction tx) {
        String border = "=".repeat(LINE_WIDTH);
        String divider = "-".repeat(LINE_WIDTH);

        System.out.println("\n" + border);
        System.out.println(centre("SHOPPING CART SYSTEM", LINE_WIDTH));
        System.out.println(centre("INVOICE / ORDER RECEIPT", LINE_WIDTH));
        System.out.println(border);

        System.out.printf("  Order ID  : #%d%n", tx.getId());
        if (tx.getUsername() != null) {
            System.out.printf("  Customer  : %s%n", tx.getUsername());
        }
        if (tx.getOrderedAt() != null) {
            System.out.printf("  Date/Time : %s%n", tx.getOrderedAt()
                    .toString().replace("T", "  "));
        }
        System.out.println(divider);
        System.out.printf("  %-24s %6s  %10s%n", "Item", "Qty", "Subtotal");
        System.out.println(divider);

        BigDecimal grandTotal = BigDecimal.ZERO;
        for (TransactionItem item : tx.getItems()) {
            BigDecimal subtotal = item.getSubtotal();
            grandTotal = grandTotal.add(subtotal);
            System.out.printf("  %-24s %6d  %10.2f%n",
                    truncate(item.getProductName(), 24),
                    item.getQuantity(),
                    subtotal);
            System.out.printf("    @ %.2f each%n", item.getUnitPrice());
        }

        System.out.println(divider);
        System.out.printf("  %-32s %10.2f%n", "TOTAL AMOUNT (INR):", grandTotal);
        System.out.println(border);
        System.out.println(centre("Thank you for shopping with us!", LINE_WIDTH));
        System.out.println(border + "\n");
    }

    //  Simple invoice for the admin's transaction list (compact)
    public void printCompactInvoice(Transaction tx) {
        System.out.printf("%n  --- Order #%d  |  Customer: %s  |  Total: %.2f  |  %s ---%n",
                tx.getId(), tx.getUsername(), tx.getTotalAmount(),
                tx.getOrderedAt() != null ? tx.getOrderedAt().toString() : "N/A");

        for (TransactionItem item : tx.getItems()) {
            System.out.printf("      %-26s  qty=%-4d  @ %-8.2f  sub=%.2f%n",
                    item.getProductName(), item.getQuantity(),
                    item.getUnitPrice(), item.getSubtotal());
        }
    }

    //  Helpers
    private String centre(String text, int width) {
        int padding = (width - text.length()) / 2;
        return " ".repeat(Math.max(0, padding)) + text;
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() <= maxLen ? text : text.substring(0, maxLen - 1) + "…";
    }
}
