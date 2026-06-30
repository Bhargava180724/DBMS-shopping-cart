package service;

import config.DBConnection;
import model.Cart;
import model.CartItem;
import model.Transaction;
import model.TransactionItem;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles the full checkout flow using JDBC transactions.
 *
 * Checkout steps (all-or-nothing):
 *  1. setAutoCommit(false)
 *  2. Lock wallet row (SELECT ... FOR UPDATE)
 *  3. Calculate cart total
 *  4. Validate sufficient balance → throw SQLException if not
 *  5. Debit wallet + log wallet_transaction
 *  6. Insert into transactions
 *  7. Insert into transaction_items
 *  8. Reduce product stock
 *  9. Clear cart_items
 * 10. commit()
 */
public class OrderService {

    private final CartService   cartService   = new CartService();
    private final WalletService walletService = new WalletService();

    /**
     * Processes a checkout for the given user.
     *
     * @param userId the customer's user ID
     * @return the completed Transaction object, or null on failure
     */
    public Transaction checkout(int userId) {
        String getCartSql = "SELECT id FROM cart WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // Get cart ID 
                int cartId;
                try (PreparedStatement ps = conn.prepareStatement(getCartSql)) {
                    ps.setInt(1, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("No cart found for user.");
                        cartId = rs.getInt("id");
                    }
                }

                // Load cart items 
                List<CartItem> items = cartService.getCartItems(cartId, conn);
                if (items.isEmpty()) {
                    throw new SQLException("Your cart is empty. Nothing to checkout.");
                }

                // Calculate total
                BigDecimal total = cartService.calculateTotal(cartId, conn);

                // Lock wallet, validate, debit
                walletService.debitWalletInTransaction(conn, userId, total);

                // Insert transaction 
                int transactionId;
                String insertTxSql =
                    "INSERT INTO transactions (user_id, total_amount) VALUES (?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertTxSql,
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setBigDecimal(2, total);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Transaction insert failed.");
                        transactionId = keys.getInt(1);
                    }
                }

                // Insert transaction items, Reduce stock --
                String insertItemSql =
                    "INSERT INTO transaction_items "
                    + "(transaction_id, product_name, quantity, unit_price) "
                    + "VALUES (?, ?, ?, ?)";
                String reduceStockSql =
                    "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?";

                List<TransactionItem> txItems = new ArrayList<>();

                for (CartItem ci : items) {
                    try (PreparedStatement ps = conn.prepareStatement(insertItemSql)) {
                        ps.setInt(1, transactionId);
                        ps.setString(2, ci.getProductName());
                        ps.setInt(3, ci.getQuantity());
                        ps.setBigDecimal(4, ci.getUnitPrice());
                        ps.executeUpdate();
                    }

                    try (PreparedStatement ps = conn.prepareStatement(reduceStockSql)) {
                        ps.setInt(1, ci.getQuantity());
                        ps.setInt(2, ci.getProductId());
                        ps.setInt(3, ci.getQuantity());
                        int rows = ps.executeUpdate();
                        if (rows == 0) {
                            throw new SQLException(
                                "Insufficient stock for product: " + ci.getProductName());
                        }
                    }

                    txItems.add(new TransactionItem(
                            0, transactionId,
                            ci.getProductName(),
                            ci.getQuantity(), ci.getUnitPrice()
                    ));
                }

                // Step 9: Clear cart
                cartService.clearCart(cartId, conn);

                // Step 10: Commit
                conn.commit();

                // Build and return result
                Transaction tx = new Transaction(transactionId, userId, null, total, null);
                tx.setItems(txItems);
                return tx;

            } catch (SQLException e) {
                conn.rollback();
                System.out.println("    Checkout failed — rolled back: " + e.getMessage());
                return null;
            }

        } catch (SQLException e) {
            System.out.println("    Checkout connection error: " + e.getMessage());
            return null;
        }
    }

    //  Fetch all transactions for a user (customer view)
    public List<Transaction> getTransactionsForUser(int userId) {
        return fetchTransactions("WHERE t.user_id = ?", userId);
    }

    //  Fetch ALL transactions (admin view)
    public List<Transaction> getAllTransactions() {
        return fetchTransactions("", null);
    }

    //  Internal helpers
    private List<Transaction> fetchTransactions(String whereClause, Integer param) {
        List<Transaction> txList = new ArrayList<>();
        String sql = "SELECT t.id, t.user_id, u.username, t.total_amount, t.ordered_at "
                   + "FROM transactions t "
                   + "JOIN users u ON t.user_id = u.id "
                   + whereClause
                   + " ORDER BY t.id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (param != null) ps.setInt(1, param);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaction tx = new Transaction(
                            rs.getInt("t.id"),
                            rs.getInt("t.user_id"),
                            rs.getString("u.username"),
                            rs.getBigDecimal("t.total_amount"),
                            rs.getTimestamp("t.ordered_at").toLocalDateTime()
                    );
                    tx.setItems(fetchTransactionItems(tx.getId()));
                    txList.add(tx);
                }
            }

        } catch (SQLException e) {
            System.out.println("    Fetch transactions error: " + e.getMessage());
        }
        return txList;
    }

    // Fetches line items for a given transaction ID using a fresh query.
    public List<TransactionItem> fetchTransactionItems(int transactionId) {
        List<TransactionItem> items = new ArrayList<>();
        String sql = "SELECT id, transaction_id, product_name, quantity, unit_price "
                   + "FROM transaction_items WHERE transaction_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, transactionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new TransactionItem(
                            rs.getInt("id"),
                            rs.getInt("transaction_id"),
                            rs.getString("product_name"),
                            rs.getInt("quantity"),
                            rs.getBigDecimal("unit_price")
                    ));
                }
            }

        } catch (SQLException e) {
            System.out.println("    Fetch transaction items error: " + e.getMessage());
        }
        return items;
    }
}
