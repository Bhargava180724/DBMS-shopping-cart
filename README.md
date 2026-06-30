# Shopping Cart System — Java + JDBC + MySQL

## Quick Start

### 1. Prerequisites
- Java JDK 17+
- MySQL 8.x running locally
- `mysql-connector-j.jar` downloaded from https://dev.mysql.com/downloads/connector/j/

### 2. Download the MySQL Connector JAR
Place it in the `lib/` directory and name it exactly:
```
lib/mysql-connector-j.jar
```

### 3. Set up the Database
Open MySQL and run:
```bash
mysql -u root -p < db/schema.sql
```
This creates the `shopping_cart_db` database with all tables and seed data.

### 4. Configure DB Credentials
Edit `src/config/DBConnection.java`:
```java
private static final String USERNAME = "root";
private static final String PASSWORD = "your_password_here";
```

### 5. Compile & Run

**Using Makefile (recommended):**
```bash
make run
```

**Manual compile + run (Windows PowerShell):**
```powershell
# Compile
javac -cp "lib/mysql-connector-j.jar" -d out -sourcepath src `
  src/model/*.java src/config/*.java src/util/*.java src/service/*.java src/Main.java

# Run
java -cp "out;lib/mysql-connector-j.jar" Main
```

**Manual compile + run (Linux/macOS):**
```bash
javac -cp "lib/mysql-connector-j.jar" -d out -sourcepath src \
  src/model/*.java src/config/*.java src/util/*.java src/service/*.java src/Main.java

java -cp "out:lib/mysql-connector-j.jar" Main
```

---

## Default Login

| Role  | Username | Password |
|-------|----------|----------|
| Admin | admin    | admin123 |

---

## Feature Summary

### Admin (7 options)
1. Add Product (name, price, stock, expiry)
2. Modify Product (stock + expiry)
3. Delete Product (soft delete — sets `is_active=FALSE`)
4. View All Products (all states)
5. View All Transactions (all customers)
6. Handle Wallet Requests (view/approve/reject)
7. Logout

### Customer (9 options)
1. View Products (only active, non-expired, in-stock)
2. Add to Cart (with stock validation)
3. View Cart (with subtotals and grand total)
4. Modify / Remove Cart Items
5. Check Wallet Balance
6. Request Money (creates a `WalletRequest`)
7. Checkout (JDBC transaction — all-or-nothing)
8. View My Transactions (with full invoice)
9. Logout

---

## Checkout Transaction Safety

The checkout uses `setAutoCommit(false)` and either commits or rolls back:

1. Lock wallet row with `SELECT ... FOR UPDATE`
2. Validate sufficient balance → rollback on failure
3. Debit wallet + log to `wallet_transactions`
4. Insert `transactions` record
5. Insert `transaction_items` rows
6. Reduce `products.stock` for each item
7. Clear `cart_items`
8. `COMMIT`
