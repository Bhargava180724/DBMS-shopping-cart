# ============================================================
#  Makefile for Shopping Cart System (Java + JDBC + MySQL)
#  Usage:
#    make compile   - compile all Java sources
#    make run       - compile + run
#    make clean     - remove compiled class files
# ============================================================

# Directories
SRC_DIR   = src
OUT_DIR   = out
LIB_DIR   = lib

# Connector JAR (adjust filename if yours differs)
CONNECTOR = $(LIB_DIR)/mysql-connector-j.jar

# Detect OS for path separator
ifeq ($(OS),Windows_NT)
    SEP = ;
    RM  = rmdir /s /q
else
    SEP = :
    RM  = rm -rf
endif

# Java source files (order matters: models first, then services, then main)
SOURCES = \
    $(SRC_DIR)/model/User.java \
    $(SRC_DIR)/model/Product.java \
    $(SRC_DIR)/model/Cart.java \
    $(SRC_DIR)/model/CartItem.java \
    $(SRC_DIR)/model/Wallet.java \
    $(SRC_DIR)/model/WalletTransaction.java \
    $(SRC_DIR)/model/WalletRequest.java \
    $(SRC_DIR)/model/Transaction.java \
    $(SRC_DIR)/model/TransactionItem.java \
    $(SRC_DIR)/config/DBConnection.java \
    $(SRC_DIR)/util/InputUtil.java \
    $(SRC_DIR)/service/AuthService.java \
    $(SRC_DIR)/service/ProductService.java \
    $(SRC_DIR)/service/CartService.java \
    $(SRC_DIR)/service/WalletService.java \
    $(SRC_DIR)/service/WalletRequestService.java \
    $(SRC_DIR)/service/OrderService.java \
    $(SRC_DIR)/service/InvoiceService.java \
    $(SRC_DIR)/Main.java

.PHONY: all compile run clean

all: compile

compile:
	@mkdir -p $(OUT_DIR)
	@javac -cp "$(CONNECTOR)" -d $(OUT_DIR) -sourcepath $(SRC_DIR) $(SOURCES)

run: compile
	@java -cp "$(OUT_DIR)$(SEP)$(CONNECTOR)" Main

clean:
	@echo "==> Cleaning compiled classes..."
	@if exist $(OUT_DIR) $(RM) $(OUT_DIR)
	@echo "==> Clean done."
