package model;

import java.math.BigDecimal;


// A single line-item inside a completed Transaction (order).
// product_name is stored as a snapshot so historical orders stay accurate

public class TransactionItem {
    private int        id;
    private int        transactionId;
    private String     productName;   
    private int        quantity;
    private BigDecimal unitPrice;     

    public TransactionItem() {}

    public TransactionItem(int id, int transactionId,
                           String productName, int quantity, BigDecimal unitPrice) {
        this.id            = id;
        this.transactionId = transactionId;
        this.productName   = productName;
        this.quantity      = quantity;
        this.unitPrice     = unitPrice;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTransactionId() { return transactionId; }
    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public String toString() {
        return String.format("TransactionItem{product='%s', qty=%d, unitPrice=%.2f}",
                productName, quantity, unitPrice);
    }
}
