package model;

import java.util.ArrayList;
import java.util.List;


// Represents the shopping cart belonging to a customer.
public class Cart {
    private int            id;
    private int            userId;
    private List<CartItem> items;

    public Cart() {
        this.items = new ArrayList<>();
    }

    public Cart(int id, int userId) {
        this.id     = id;
        this.userId = userId;
        this.items  = new ArrayList<>();
    }

    public int getId() { return id; }
    public void setId(int id){ this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> i) { this.items = i; }

    @Override
    public String toString() {
        return "Cart{id=" + id + ", userId=" + userId + ", items=" + items.size() + "}";
    }
}
