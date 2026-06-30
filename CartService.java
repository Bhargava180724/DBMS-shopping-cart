package service;

import config.DBConnection;
import model.Cart;
import model.CartItem;
import model.Product;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Manages cart operations for a customer.

public class CartService {

    private final ProductService productService = new ProductService();

    //  Get or create the cart for a user
    public Cart getCartForUser(int userId) {
        String sql = "SELECT id FROM cart WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int cartId = rs.getInt("id");
                    Cart cart = new Cart(cartId, userId);
                    cart.setItems(getCartItems(cartId, conn));
                    return cart;
                }
            }

        } catch (SQLException e) {
            System.out.println("    Get cart error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Adds or increments a product in the user's cart.
     * Validates that the product is available and has enough stock.
     *
     * @return true on success
     */
    public boolean addToCart(int userId, int productId, int quantity) {
        Product product = productService.findById(productId);
        if (product == null) {
            System.out.println("    Product not found.");
            return false;
        }

        String getCartSql = "SELECT id FROM cart WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection()) {

            int cartId;
            try (PreparedStatement ps = conn.prepareStatement(getCartSql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("    Cart not found for user.");
                        return false;
                    }
                    cartId = rs.getInt("id");
                }
            }

            // Check if item already in cart
            String checkSql = "SELECT id, quantity FROM cart_items WHERE cart_id = ? AND product_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setInt(1, cartId);
                ps.setInt(2, productId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int currentQty = rs.getInt("quantity");
                        int newQty     = currentQty + quantity;
                        if (newQty > product.getStock()) {
                            System.out.printf(
                                "    Insufficient stock. Available: %d, Requested total: %d%n",
                                product.getStock(), newQty);
                            return false;
                        }
                        int itemId = rs.getInt("id");
                        String updateSql = "UPDATE cart_items SET quantity = ? WHERE id = ?";
                        try (PreparedStatement ups = conn.prepareStatement(updateSql)) {
                            ups.setInt(1, newQty);
                            ups.setInt(2, itemId);
                            ups.executeUpdate();
                        }
                        return true;
                    }
                }
            }

            // New item
            if (quantity > product.getStock()) {
                System.out.printf(
                    "    Insufficient stock. Available: %d, Requested: %d%n",
                    product.getStock(), quantity);
                return false;
            }

            String insertSql = "INSERT INTO cart_items (cart_id, product_id, quantity) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, cartId);
                ps.setInt(2, productId);
                ps.setInt(3, quantity);
                ps.executeUpdate();
            }
            return true;

        } catch (SQLException e) {
            System.out.println("    Add to cart error: " + e.getMessage());
            return false;
        }
    }

    //  Update quantity of a cart item
    public boolean updateCartItemQuantity(int cartItemId, int newQuantity) {
        if (newQuantity <= 0) {
            return removeCartItem(cartItemId);
        }
        // Validate new quantity against stock
        String getProductSql = "SELECT p.stock FROM products p "
                + "JOIN cart_items ci ON ci.product_id = p.id WHERE ci.id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            int stock;
            try (PreparedStatement ps = conn.prepareStatement(getProductSql)) {
                ps.setInt(1, cartItemId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("    Cart item not found.");
                        return false;
                    }
                    stock = rs.getInt("stock");
                }
            }
            if (newQuantity > stock) {
                System.out.printf("    Insufficient stock. Available: %d%n", stock);
                return false;
            }
            String sql = "UPDATE cart_items SET quantity = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, newQuantity);
                ps.setInt(2, cartItemId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("    Update cart item error: " + e.getMessage());
            return false;
        }
    }

    //  Remove a cart item
    public boolean removeCartItem(int cartItemId) {
        String sql = "DELETE FROM cart_items WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, cartItemId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("    Remove cart item error: " + e.getMessage());
            return false;
        }
    }

    //  Clear entire cart (called after checkout)
    public void clearCart(int cartId, Connection conn) throws SQLException {
        String sql = "DELETE FROM cart_items WHERE cart_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cartId);
            ps.executeUpdate();
        }
    }

    //  Internal: load cart items using an existing connection
    public List<CartItem> getCartItems(int cartId, Connection conn) throws SQLException {
        List<CartItem> items = new ArrayList<>();
        String sql = "SELECT ci.id, ci.cart_id, ci.product_id, p.name, p.price, ci.quantity "
                   + "FROM cart_items ci "
                   + "JOIN products p ON ci.product_id = p.id "
                   + "WHERE ci.cart_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cartId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new CartItem(
                            rs.getInt("ci.id"),
                            rs.getInt("ci.cart_id"),
                            rs.getInt("ci.product_id"),
                            rs.getString("p.name"),
                            rs.getBigDecimal("p.price"),
                            rs.getInt("ci.quantity")
                    ));
                }
            }
        }
        return items;
    }

    //  Calculate cart total (re-queries prices from DB for accuracy)
    public BigDecimal calculateTotal(int cartId, Connection conn) throws SQLException {
        String sql = "SELECT SUM(p.price * ci.quantity) AS total "
                   + "FROM cart_items ci "
                   + "JOIN products p ON ci.product_id = p.id "
                   + "WHERE ci.cart_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cartId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal total = rs.getBigDecimal("total");
                    return total != null ? total : BigDecimal.ZERO;
                }
            }
        }
        return BigDecimal.ZERO;
    }
}
