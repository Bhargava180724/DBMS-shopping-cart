import model.*;
import service.*;
import util.InputUtil;

import java.math.BigDecimal;
import java.util.List;

/**
 *  Shopping Cart System — Main Entry Point
 *  Console-based, menu-driven application.
 */
public class Main {

    // Services (shared across menu handlers)
    private static final AuthService authService = new AuthService();
    private static final ProductService productService = new ProductService();
    private static final CartService cartService = new CartService();
    private static final WalletService walletService = new WalletService();
    private static final WalletRequestService walletRequestService = new WalletRequestService();
    private static final OrderService orderService = new OrderService();
    private static final InvoiceService invoiceService = new InvoiceService();

    // Currently logged-in user
    private static User currentUser = null;


    //  main
    public static void main(String[] args) {
        printBanner();
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = InputUtil.readMenuChoice(3);
            switch (choice) {
                case 1 -> handleLogin();
                case 2 -> handleRegister();
                case 3 -> { System.out.println("\n  Goodbye!\n"); running = false; }
            }
        }
    }

    //  Banner
    private static void printBanner() {
        System.out.println("=".repeat(56));
        System.out.println("       WELCOME TO THE SHOPPING CART SYSTEM");
        System.out.println("=".repeat(56));
    }

    //  Main Menu
    private static void printMainMenu() {
        System.out.println("\n========== MAIN MENU ==========");
        System.out.println("  1. Login");
        System.out.println("  2. Register (Customer)");
        System.out.println("  3. Exit");
        System.out.println("================================");
    }

    //  Login
    private static void handleLogin() {
        System.out.println("\n--- Login ---");
        String username = InputUtil.readString("  Username: ");
        String password = InputUtil.readString("  Password: ");

        User user = authService.login(username, password);
        if (user == null) {
            System.out.println("    Invalid credentials. Please try again.");
            return;
        }
        currentUser = user;
        System.out.println("    Welcome, " + currentUser.getUsername()
                + " [" + currentUser.getRole() + "]");

        if ("ADMIN".equals(currentUser.getRole())) {
            adminMenu();
        } else {
            customerMenu();
        }
        currentUser = null;   // reset on logout
    }

    //  Register
    private static void handleRegister() {
        System.out.println("\n--- Register New Customer ---");
        String username = InputUtil.readString("  Choose username: ");
        String password = InputUtil.readString("  Choose password: ");

        User newUser = authService.register(username, password);
        if (newUser != null) {
            System.out.println("    Account created successfully! You can now log in.");
        }
    }

    //  ADMIN MENU
    private static void adminMenu() {
        boolean active = true;
        while (active) {
            System.out.println("\n======== ADMIN MENU ========");
            System.out.println("  1. Add Product");
            System.out.println("  2. Modify Product");
            System.out.println("  3. Delete Product");
            System.out.println("  4. View All Products");
            System.out.println("  5. View All Transactions");
            System.out.println("  6. Handle Wallet Requests");
            System.out.println("  7. Logout");
            System.out.println("============================");

            int choice = InputUtil.readMenuChoice(7);
            switch (choice) {
                case 1 -> adminAddProduct();
                case 2 -> adminModifyProduct();
                case 3 -> adminDeleteProduct();
                case 4 -> adminViewAllProducts();
                case 5 -> adminViewAllTransactions();
                case 6 -> adminHandleWalletRequests();
                case 7 -> { System.out.println("  Logging out..."); active = false; }
            }
        }
    }

    //  Admin: Add Product
    private static void adminAddProduct() {
        System.out.println("\n--- Add New Product ---");
        String     name  = InputUtil.readString("  Product name: ");
        BigDecimal price = InputUtil.readPositiveDecimal("  Price: ");
        int        stock = InputUtil.readNonNegativeInt("  Stock quantity: ");

        boolean ok = productService.addProduct(name, price, stock);
        System.out.println(ok
                ? "    Product '" + name + "' added successfully."
                : "    Failed to add product.");
    }

    //  Admin: Modify Product
    private static void adminModifyProduct() {
        System.out.println("\n--- Modify Product ---");
        adminViewAllProducts();
        int productId = InputUtil.readPositiveInt("  Enter Product ID to modify: ");

        Product p = productService.findById(productId);
        if (p == null) { System.out.println("    Product not found."); return; }

        System.out.printf("  Current price: %.2f  |  Current stock: %d%n",
                p.getPrice(), p.getStock());
        BigDecimal newPrice = InputUtil.readPositiveDecimal("  New price: ");
        int        newStock = InputUtil.readNonNegativeInt("  New stock quantity: ");

        boolean ok = productService.modifyProduct(productId, newPrice, newStock);
        System.out.println(ok
                ? "    Product updated."
                : "    Update failed. Check the product ID.");
    }

    //  Admin: Delete Product
    private static void adminDeleteProduct() {
        System.out.println("\n--- Delete Product ---");
        adminViewAllProducts();
        int productId = InputUtil.readPositiveInt("  Enter Product ID to delete: ");
        if (!InputUtil.confirm("  Delete product #" + productId + "?")) {
            System.out.println("  Cancelled.");
            return;
        }
        boolean ok = productService.deleteProduct(productId);
        System.out.println(ok
                ? "    Product #" + productId + " deleted."
                : "    Product not found or already deleted.");
    }

    //  Admin: View All Products
    private static void adminViewAllProducts() {
        List<Product> products = productService.getAllProducts();
        System.out.println("\n--- All Products ---");
        if (products.isEmpty()) { System.out.println("  No products found."); return; }

        System.out.printf("  %-4s %-24s %-8s %-7s%n",
                "ID", "Name", "Price", "Stock");
        System.out.println("  " + "-".repeat(46));
        for (Product p : products) {
            System.out.printf("  %-4d %-24s %-8.2f %-7d%n",
                    p.getId(), p.getName(), p.getPrice(), p.getStock());
        }
    }

    //  Admin: View All Transactions
    private static void adminViewAllTransactions() {
        List<Transaction> txList = orderService.getAllTransactions();
        System.out.println("\n--- All Transactions ---");
        if (txList.isEmpty()) { System.out.println("  No transactions found."); return; }
        for (Transaction tx : txList) {
            invoiceService.printCompactInvoice(tx);
        }
    }

    //  Admin: Handle Wallet Requests
    private static void adminHandleWalletRequests() {
        boolean active = true;
        while (active) {
            System.out.println("\n--- Wallet Requests ---");
            System.out.println("  1. View pending requests");
            System.out.println("  2. Approve a request");
            System.out.println("  3. Reject a request");
            System.out.println("  4. Back");
            int choice = InputUtil.readMenuChoice(4);
            switch (choice) {
                case 1 -> {
                    List<WalletRequest> pending = walletRequestService.getPendingRequests();
                    if (pending.isEmpty()) {
                        System.out.println("  No pending wallet requests.");
                    } else {
                        System.out.printf("  %-4s %-16s %-10s %-10s %-20s%n",
                                "ID", "Username", "Amount", "Status", "Requested At");
                        System.out.println("  " + "-".repeat(64));
                        for (WalletRequest wr : pending) {
                            System.out.printf("  %-4d %-16s %-10.2f %-10s %-20s%n",
                                    wr.getId(), wr.getUsername(), wr.getAmount(),
                                    wr.getStatus(), wr.getRequestedAt());
                        }
                    }
                }
                case 2 -> {
                    int reqId = InputUtil.readPositiveInt("  Enter Request ID to approve: ");
                    boolean ok = walletRequestService.approveRequest(reqId);
                    System.out.println(ok
                            ? "    Request #" + reqId + " approved. Wallet credited."
                            : "    Approval failed.");
                }
                case 3 -> {
                    int reqId = InputUtil.readPositiveInt("  Enter Request ID to reject: ");
                    boolean ok = walletRequestService.rejectRequest(reqId);
                    System.out.println(ok
                            ? "    Request #" + reqId + " rejected."
                            : "    Rejection failed.");
                }
                case 4 -> active = false;
            }
        }
    }

    //  CUSTOMER MENU
    private static void customerMenu() {
        boolean active = true;
        while (active) {
            System.out.println("\n======= CUSTOMER MENU =======");
            System.out.println("  1. View Products");
            System.out.println("  2. Add to Cart");
            System.out.println("  3. View Cart");
            System.out.println("  4. Modify / Remove Cart Item");
            System.out.println("  5. Check Wallet Balance");
            System.out.println("  6. Request Money");
            System.out.println("  7. Checkout");
            System.out.println("  8. View My Transactions");
            System.out.println("  9. Logout");
            System.out.println("=============================");

            int choice = InputUtil.readMenuChoice(9);
            switch (choice) {
                case 1 -> customerViewProducts();
                case 2 -> customerAddToCart();
                case 3 -> customerViewCart();
                case 4 -> customerModifyCart();
                case 5 -> customerCheckWallet();
                case 6 -> customerRequestMoney();
                case 7 -> customerCheckout();
                case 8 -> customerViewTransactions();
                case 9 -> { System.out.println("  Logging out..."); active = false; }
            }
        }
    }

    //  Customer: View Available Products
    private static void customerViewProducts() {
        List<Product> products = productService.getAvailableProducts();
        System.out.println("\n--- Available Products ---");
        if (products.isEmpty()) {
            System.out.println("  No products available at the moment.");
            return;
        }
        System.out.printf("  %-4s %-26s %-8s %-7s%n",
                "ID", "Name", "Price", "Stock");
        System.out.println("  " + "-".repeat(48));
        for (Product p : products) {
            System.out.printf("  %-4d %-26s %-8.2f %-7d%n",
                    p.getId(), p.getName(), p.getPrice(), p.getStock());
        }
    }

    //  Customer: Add to Cart
    private static void customerAddToCart() {
        customerViewProducts();
        int productId = InputUtil.readPositiveInt("  Enter Product ID to add: ");
        int quantity  = InputUtil.readPositiveInt("  Quantity: ");

        boolean ok = cartService.addToCart(currentUser.getId(), productId, quantity);
        System.out.println(ok
                ? "    Added to cart!"
                : "    Could not add item to cart.");
    }

    //  Customer: View Cart
    private static void customerViewCart() {
        Cart cart = cartService.getCartForUser(currentUser.getId());
        System.out.println("\n--- Your Cart ---");
        if (cart == null || cart.getItems().isEmpty()) {
            System.out.println("  Your cart is empty.");
            return;
        }
        BigDecimal total = BigDecimal.ZERO;
        System.out.printf("  %-4s %-26s %-8s %-7s %-10s%n",
                "CI#", "Product", "Price", "Qty", "Subtotal");
        System.out.println("  " + "-".repeat(58));
        for (CartItem ci : cart.getItems()) {
            System.out.printf("  %-4d %-26s %-8.2f %-7d %-10.2f%n",
                    ci.getId(), ci.getProductName(),
                    ci.getUnitPrice(), ci.getQuantity(), ci.getSubtotal());
            total = total.add(ci.getSubtotal());
        }
        System.out.println("  " + "-".repeat(58));
        System.out.printf("  %-40s %-10.2f%n", "TOTAL:", total);
    }

    //  Customer: Modify / Remove Cart Item
    private static void customerModifyCart() {
        customerViewCart();
        Cart cart = cartService.getCartForUser(currentUser.getId());
        if (cart == null || cart.getItems().isEmpty()) return;

        int itemId = InputUtil.readPositiveInt("  Enter Cart Item # (CI#) to modify: ");

        boolean owned = cart.getItems().stream().anyMatch(ci -> ci.getId() == itemId);
        if (!owned) {
            System.out.println("    Item not found in your cart.");
            return;
        }

        System.out.println("  1. Update quantity");
        System.out.println("  2. Remove item");
        int choice = InputUtil.readMenuChoice(2);

        if (choice == 1) {
            int newQty = InputUtil.readNonNegativeInt("  New quantity (0 to remove): ");
            boolean ok = cartService.updateCartItemQuantity(itemId, newQty);
            System.out.println(ok ? "  Cart updated." : "   Update failed.");
        } else {
            if (InputUtil.confirm("  Remove this item from cart?")) {
                boolean ok = cartService.removeCartItem(itemId);
                System.out.println(ok ? "    Item removed." : "    Removal failed.");
            }
        }
    }

    //  Customer: Check Wallet Balance
    private static void customerCheckWallet() {
        Wallet wallet = walletService.getWalletByUserId(currentUser.getId());
        if (wallet == null) {
            System.out.println("    Wallet not found.");
        } else {
            System.out.printf("%n  Your Wallet Balance: %.2f INR%n", wallet.getBalance());
        }
    }

    //  Customer: Request Money
    private static void customerRequestMoney() {
        System.out.println("\n--- Request Wallet Top-up ---");
        BigDecimal amount = InputUtil.readPositiveDecimal("  Amount to request: ");
        boolean ok = walletRequestService.submitRequest(currentUser.getId(), amount);
        System.out.println(ok
                ? "    Request submitted. Please wait for admin approval."
                : "    Failed to submit request.");
    }

    //  Customer: Checkout
    private static void customerCheckout() {
        customerViewCart();
        Cart cart = cartService.getCartForUser(currentUser.getId());
        if (cart == null || cart.getItems().isEmpty()) {
            System.out.println("    Your cart is empty. Add items before checking out.");
            return;
        }

        Wallet wallet = walletService.getWalletByUserId(currentUser.getId());
        if (wallet != null) {
            System.out.printf("  Your wallet balance: %.2f INR%n", wallet.getBalance());
        }

        if (!InputUtil.confirm("  Proceed to checkout?")) {
            System.out.println("  Checkout cancelled.");
            return;
        }

        Transaction tx = orderService.checkout(currentUser.getId());
        if (tx != null) {
            System.out.println("    Checkout successful!");
            invoiceService.printInvoice(tx);
        }
    }

    //  Customer: View Transactions
    private static void customerViewTransactions() {
        List<Transaction> txList = orderService.getTransactionsForUser(currentUser.getId());
        System.out.println("\n--- Your Order History ---");
        if (txList.isEmpty()) {
            System.out.println("  No transactions found.");
            return;
        }
        for (Transaction tx : txList) {
            invoiceService.printInvoice(tx);
        }
    }

}

