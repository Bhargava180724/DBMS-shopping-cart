package service;

import config.DBConnection;
import model.Product;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


// CRUD operations for products.
public class ProductService {

    //  ADMIN: Add product
    public boolean addProduct(String name, BigDecimal price, int stock) {
        String sql = "INSERT INTO products (name, price, stock) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setBigDecimal(2, price);
            ps.setInt(3, stock);
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("    Add product error: " + e.getMessage());
            return false;
        }
    }

    //  ADMIN: Modify product (price + stock)
    public boolean modifyProduct(int productId, BigDecimal newPrice, int newStock) {
        String sql = "UPDATE products SET price = ?, stock = ?, updated_at = NOW() "
                   + "WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBigDecimal(1, newPrice);
            ps.setInt(2, newStock);
            ps.setInt(3, productId);
            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.out.println("    Modify product error: " + e.getMessage());
            return false;
        }
    }

    //  ADMIN: delete product 
    public boolean deleteProduct(int productId) {
        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.out.println("    Delete product error: " + e.getMessage());
            return false;
        }
    }

    // ADMIN: View ALL products 
    public List<Product> getAllProducts() {
        String sql = "SELECT id, name, price, stock FROM products ORDER BY id";
        return fetchProducts(sql, null);
    }

    //  CUSTOMER: View only available products
    public List<Product> getAvailableProducts() {
        String sql = "SELECT id, name, price, stock FROM products WHERE stock > 0 ORDER BY id";
        return fetchProducts(sql, null);
    }

    //  Find single product by ID
    public Product findById(int productId) {
        String sql = "SELECT id, name, price, stock FROM products WHERE id = ?";
        List<Product> list = fetchProducts(sql, productId);
        return list.isEmpty() ? null : list.get(0);
    }
    
    //  Internal helper
    private List<Product> fetchProducts(String sql, Integer productId) {
        List<Product> products = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (productId != null) ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(new Product(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getBigDecimal("price"),
                            rs.getInt("stock")
                    ));
                }
            }

        } catch (SQLException e) {
            System.out.println("    Fetch products error: " + e.getMessage());
        }
        return products;
    }
}
