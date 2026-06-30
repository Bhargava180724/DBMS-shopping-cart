package model;

import java.math.BigDecimal;

// Represents a customer's wallet.

public class Wallet {
    private int        id;
    private int        userId;
    private BigDecimal balance;

    public Wallet() {}

    public Wallet(int id, int userId, BigDecimal balance) {
        this.id      = id;
        this.userId  = userId;
        this.balance = balance;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal bal) { this.balance = bal; }

    @Override
    public String toString() {
        return String.format("Wallet{id=%d, userId=%d, balance=%.2f}", id, userId, balance);
    }
}
