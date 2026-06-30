package model;

import java.math.BigDecimal;


// Represents a single line-item inside a Cart.

public class CartItem {
    private int        id;
    private int        cartId;
    private int        productId;
    private String     productName;   
    private BigDecimal unitPrice;     
    private int        quantity;

    public CartItem() {}

    public CartItem(int id, int cartId, int productId,
                    String productName, BigDecimal unitPrice, int quantity) {
        this.id          = id;
        this.cartId      = cartId;
        this.productId   = productId;
        this.productName = productName;
        this.unitPrice   = unitPrice;
        this.quantity    = quantity;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCartId() { return cartId; }
    public void setCartId(int cartId) { this.cartId = cartId; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String n) { this.productName = n; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal p) { this.unitPrice = p; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public String toString() {
        return String.format("CartItem{id=%d, product='%s', qty=%d, unitPrice=%.2f}",
                id, productName, quantity, unitPrice);
    }
}
