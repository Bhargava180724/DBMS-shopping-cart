package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// A log entry for every CREDIT or DEBIT action on a wallet.
 
public class WalletTransaction {
    private int           id;
    private int           walletId;
    private String        type;           
    private BigDecimal    amount;
    private String        description;
    private LocalDateTime transactionAt;

    public WalletTransaction() {}

    public WalletTransaction(int id, int walletId, String type,
                             BigDecimal amount, String description,
                             LocalDateTime transactionAt) {
        this.id            = id;
        this.walletId      = walletId;
        this.type          = type;
        this.amount        = amount;
        this.description   = description;
        this.transactionAt = transactionAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getWalletId() { return walletId; }
    public void setWalletId(int walletId) { this.walletId = walletId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }

    public LocalDateTime getTransactionAt() { return transactionAt; }
    public void setTransactionAt(LocalDateTime t) { this.transactionAt = t; }

    @Override
    public String toString() {
        return String.format("WalletTransaction{id=%d, type=%s, amount=%.2f, desc='%s', at=%s}",
                id, type, amount, description, transactionAt);
    }
}
