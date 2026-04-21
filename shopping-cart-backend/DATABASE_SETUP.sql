-- =====================================================
-- SHOPPING CART DATABASE SETUP FOR ORACLE
-- =====================================================

-- Create User (Run as SYSDBA)
-- CREATE USER shopping_user IDENTIFIED BY password123;
-- GRANT CREATE SESSION TO shopping_user;
-- GRANT CREATE TABLE TO shopping_user;
-- GRANT UNLIMITED TABLESPACE TO shopping_user;

-- =====================================================
-- CREATE TABLES
-- =====================================================

-- Products Table
CREATE TABLE products (
    product_id NUMBER PRIMARY KEY,
    product_name VARCHAR2(100) NOT NULL,
    description VARCHAR2(500),
    price NUMBER(10,2) NOT NULL CHECK (price > 0),
    stock NUMBER(5) NOT NULL CHECK (stock >= 0),
    category VARCHAR2(50),
    image_url VARCHAR2(255),
    created_date TIMESTAMP DEFAULT SYSDATE
);

-- Create sequence for product_id
CREATE SEQUENCE products_seq
    START WITH 1
    INCREMENT BY 1
    NOCYCLE;

-- Users Table
CREATE TABLE users (
    user_id NUMBER PRIMARY KEY,
    username VARCHAR2(50) UNIQUE NOT NULL,
    email VARCHAR2(100) UNIQUE NOT NULL,
    password VARCHAR2(255) NOT NULL,
    full_name VARCHAR2(100),
    phone VARCHAR2(20),
    address VARCHAR2(255),
    created_date TIMESTAMP DEFAULT SYSDATE
);

-- Create sequence for user_id
CREATE SEQUENCE users_seq
    START WITH 1
    INCREMENT BY 1
    NOCYCLE;

-- Orders Table
CREATE TABLE orders (
    order_id NUMBER PRIMARY KEY,
    user_id NUMBER NOT NULL,
    product_id NUMBER NOT NULL,
    quantity NUMBER(5) NOT NULL CHECK (quantity > 0),
    total_price NUMBER(10,2) NOT NULL,
    status VARCHAR2(20) DEFAULT 'PENDING',
    order_date TIMESTAMP DEFAULT SYSDATE,
    delivery_date TIMESTAMP,
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT fk_orders_product FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- Create sequence for order_id
CREATE SEQUENCE orders_seq
    START WITH 1
    INCREMENT BY 1
    NOCYCLE;

-- Order Items Table (for multiple products in one order)
CREATE TABLE order_items (
    order_item_id NUMBER PRIMARY KEY,
    order_id NUMBER NOT NULL,
    product_id NUMBER NOT NULL,
    quantity NUMBER(5) NOT NULL,
    unit_price NUMBER(10,2) NOT NULL,
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(order_id),
    CONSTRAINT fk_order_items_product FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- Create sequence for order_item_id
CREATE SEQUENCE order_items_seq
    START WITH 1
    INCREMENT BY 1
    NOCYCLE;

-- =====================================================
-- CREATE INDEXES FOR BETTER PERFORMANCE
-- =====================================================

CREATE INDEX idx_products_category ON products(category);
CREATE INDEX idx_products_price ON products(price);
CREATE INDEX idx_orders_user ON orders(user_id);
CREATE INDEX idx_orders_product ON orders(product_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_date ON orders(order_date);

-- =====================================================
-- INSERT SAMPLE DATA
-- =====================================================

-- Insert Sample Products
INSERT INTO products (product_id, product_name, description, price, stock, category, image_url)
VALUES (products_seq.NEXTVAL, 'Laptop Pro 15', 'High-performance laptop with 16GB RAM', 999.99, 50, 'Electronics', 'laptop.jpg');

INSERT INTO products (product_id, product_name, description, price, stock, category, image_url)
VALUES (products_seq.NEXTVAL, 'Wireless Mouse', 'Ergonomic wireless mouse with USB receiver', 29.99, 200, 'Accessories', 'mouse.jpg');

INSERT INTO products (product_id, product_name, description, price, stock, category, image_url)
VALUES (products_seq.NEXTVAL, 'USB-C Cable', 'Premium USB-C charging cable 2 meters', 15.99, 500, 'Accessories', 'usb-c.jpg');

INSERT INTO products (product_id, product_name, description, price, stock, category, image_url)
VALUES (products_seq.NEXTVAL, 'Mechanical Keyboard', 'RGB mechanical gaming keyboard', 89.99, 100, 'Accessories', 'keyboard.jpg');

INSERT INTO products (product_id, product_name, description, price, stock, category, image_url)
VALUES (products_seq.NEXTVAL, '4K Monitor', '27-inch 4K UHD monitor', 399.99, 30, 'Electronics', 'monitor.jpg');

-- Insert Sample Users
INSERT INTO users (user_id, username, email, password, full_name, phone, address)
VALUES (users_seq.NEXTVAL, 'john_doe', 'john@example.com', 'hashed_pass_123', 'John Doe', '9876543210', '123 Main St');

INSERT INTO users (user_id, username, email, password, full_name, phone, address)
VALUES (users_seq.NEXTVAL, 'jane_smith', 'jane@example.com', 'hashed_pass_456', 'Jane Smith', '9876543211', '456 Oak Ave');

-- Insert Sample Orders
INSERT INTO orders (order_id, user_id, product_id, quantity, total_price, status)
VALUES (orders_seq.NEXTVAL, 1, 1, 1, 999.99, 'PENDING');

INSERT INTO orders (order_id, user_id, product_id, quantity, total_price, status)
VALUES (orders_seq.NEXTVAL, 1, 2, 2, 59.98, 'SHIPPED');

INSERT INTO orders (order_id, user_id, product_id, quantity, total_price, status)
VALUES (orders_seq.NEXTVAL, 2, 3, 3, 47.97, 'DELIVERED');

-- =====================================================
-- CREATE VIEWS FOR REPORTING
-- =====================================================

CREATE VIEW order_summary AS
SELECT 
    o.order_id,
    u.full_name,
    p.product_name,
    o.quantity,
    p.price,
    o.total_price,
    o.status,
    o.order_date
FROM orders o
JOIN users u ON o.user_id = u.user_id
JOIN products p ON o.product_id = p.product_id;

-- =====================================================
-- VERIFY DATA
-- =====================================================

SELECT * FROM products;
SELECT * FROM users;
SELECT * FROM orders;

COMMIT;

PRINT 'Database setup completed successfully!';
