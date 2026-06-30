package service;

import config.DBConnection;
import model.WalletRequest;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


// Manages WalletRequest lifecycle: creation, listing, approval, rejection.
public class WalletRequestService {

    private final WalletService walletService = new WalletService();

    //  Customer: submit request
    public boolean submitRequest(int userId, BigDecimal amount) {
        String sql = "INSERT INTO wallet_requests (user_id, amount, status) VALUES (?, ?, 'PENDING')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setBigDecimal(2, amount);
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("    Submit wallet request error: " + e.getMessage());
            return false;
        }
    }

    //  Admin: list all PENDING requests
    public List<WalletRequest> getPendingRequests() {
        return fetchRequests("WHERE wr.status = 'PENDING'");
    }

    //  Admin: approve a request → credit wallet, mark APPROVED
    public boolean approveRequest(int requestId) {
        // Fetch the request first
        List<WalletRequest> list = fetchRequests("WHERE wr.id = ?", requestId);
        if (list.isEmpty()) {
            System.out.println("    Wallet request #" + requestId + " not found.");
            return false;
        }
        WalletRequest req = list.get(0);
        if (!"PENDING".equals(req.getStatus())) {
            System.out.println("    Request #" + requestId
                    + " is already " + req.getStatus() + ". Cannot approve again.");
            return false;
        }

        // Credit the wallet (WalletService runs its own transaction)
        boolean credited = walletService.creditWallet(
                req.getUserId(),
                req.getAmount(),
                "Admin approved wallet request #" + requestId
        );
        if (!credited) return false;

        // Mark request as APPROVED
        String sql = "UPDATE wallet_requests SET status='APPROVED', resolved_at=NOW() WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, requestId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("    Approve request error: " + e.getMessage());
            return false;
        }
    }

    //  Admin: reject a request
    public boolean rejectRequest(int requestId) {
        List<WalletRequest> list = fetchRequests("WHERE wr.id = ?", requestId);
        if (list.isEmpty()) {
            System.out.println("    Wallet request #" + requestId + " not found.");
            return false;
        }
        WalletRequest req = list.get(0);
        if (!"PENDING".equals(req.getStatus())) {
            System.out.println("    Request #" + requestId
                    + " is already " + req.getStatus() + ". Cannot reject again.");
            return false;
        }

        String sql = "UPDATE wallet_requests SET status='REJECTED', resolved_at=NOW() WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, requestId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("    Reject request error: " + e.getMessage());
            return false;
        }
    }

    //  Internal helpers
    private List<WalletRequest> fetchRequests(String whereClause, Object... params) {
        List<WalletRequest> list = new ArrayList<>();
        String sql = "SELECT wr.id, wr.user_id, u.username, wr.amount, wr.status, "
                   + "       wr.requested_at, wr.resolved_at "
                   + "FROM wallet_requests wr "
                   + "JOIN users u ON wr.user_id = u.id "
                   + whereClause
                   + " ORDER BY wr.id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp resolvedTs = rs.getTimestamp("resolved_at");
                    list.add(new WalletRequest(
                            rs.getInt("wr.id"),
                            rs.getInt("wr.user_id"),
                            rs.getString("u.username"),
                            rs.getBigDecimal("wr.amount"),
                            rs.getString("wr.status"),
                            rs.getTimestamp("requested_at").toLocalDateTime(),
                            resolvedTs != null ? resolvedTs.toLocalDateTime() : null
                    ));
                }
            }

        } catch (SQLException e) {
            System.out.println("    Fetch wallet requests error: " + e.getMessage());
        }
        return list;
    }
}
