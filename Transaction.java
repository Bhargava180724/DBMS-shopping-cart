package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


 // Represents a completed order (checkout) by a customer.

public class Transaction {
    private int                   id;
    private int                   userId;
    private String                username;         
    private BigDecimal            totalAmount;
    private LocalDateTime         orderedAt;
    private List<TransactionItem> items;

    public Transaction() {
        this.items = new ArrayList<>();
    }

    public Transaction(int id, int userId, String username,
                       BigDecimal totalAmount, LocalDateTime orderedAt) {
        this.id          = id;
        this.userId      = userId;
        this.username    = username;
        this.totalAmount = totalAmount;
        this.orderedAt   = orderedAt;
        this.items       = new ArrayList<>();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal t) { this.totalAmount = t; }

    public LocalDateTime getOrderedAt() { return orderedAt; }
    public void setOrderedAt(LocalDateTime orderedAt) { this.orderedAt = orderedAt; }

    public List<TransactionItem> getItems() { return items; }
    public void setItems(List<TransactionItem> items) { this.items = items; }

    @Override
    public String toString() {
        return String.format("Transaction{id=%d, user='%s', total=%.2f, at=%s}",
                id, username, totalAmount, orderedAt);
    }
}
