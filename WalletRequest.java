package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// A customer's request to add funds to their wallet.
// Must be approved or rejected by an ADMIN.

public class WalletRequest {
    private int           id;
    private int           userId;
    private String        username;     
    private BigDecimal    amount;
    private String        status;        
    private LocalDateTime requestedAt;
    private LocalDateTime resolvedAt;

    public WalletRequest() {}

    public WalletRequest(int id, int userId, String username,
                         BigDecimal amount, String status,
                         LocalDateTime requestedAt, LocalDateTime resolvedAt) {
        this.id          = id;
        this.userId      = userId;
        this.username    = username;
        this.amount      = amount;
        this.status      = status;
        this.requestedAt = requestedAt;
        this.resolvedAt  = resolvedAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime t) { this.requestedAt = t; }

    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime t)  { this.resolvedAt = t; }

    @Override
    public String toString() {
        return String.format("WalletRequest{id=%d, user='%s', amount=%.2f, status=%s}",
                id, username, amount, status);
    }
}
