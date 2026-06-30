package model;

import java.math.BigDecimal;


// Represents a product in the catalogue.
public class Product {
    private int        id;
    private String     name;
    private BigDecimal price;
    private int        stock;

    public Product() {}

    public Product(int id, String name, BigDecimal price, int stock) {
        this.id    = id;
        this.name  = name;
        this.price = price;
        this.stock = stock;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    @Override
    public String toString() {
        return String.format("Product{id=%d, name='%s', price=%.2f, stock=%d}",
                id, name, price, stock);
    }
}
