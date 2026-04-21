-- =====================================================
-- DATABASE VERIFICATION SCRIPT
-- Run this AFTER DATABASE_SETUP.sql has been executed
-- =====================================================

SET ECHO ON;
SET LINESIZE 200;
SET PAGESIZE 50;

PRINT '========================================';
PRINT 'SHOPPING CART DATABASE VERIFICATION';
PRINT '========================================';

PRINT '';
PRINT '--- PRODUCTS TABLE ---';
SELECT product_id, product_name, price, stock, category FROM products ORDER BY product_id;

PRINT '';
PRINT '--- USERS TABLE ---';
SELECT user_id, username, email, full_name, phone FROM users ORDER BY user_id;

PRINT '';
PRINT '--- ORDERS TABLE ---';
SELECT order_id, user_id, product_id, quantity, total_price, status, order_date FROM orders ORDER BY order_id;

PRINT '';
PRINT '--- ORDER SUMMARY VIEW ---';
SELECT * FROM order_summary ORDER BY order_id;

PRINT '';
PRINT '--- PRODUCT COUNT ---';
SELECT COUNT(*) AS total_products FROM products;

PRINT '';
PRINT '--- USER COUNT ---';
SELECT COUNT(*) AS total_users FROM users;

PRINT '';
PRINT '--- ORDER COUNT ---';
SELECT COUNT(*) AS total_orders FROM orders;

PRINT '';
PRINT '--- TOTAL REVENUE ---';
SELECT SUM(total_price) AS total_revenue FROM orders;

PRINT '';
PRINT '--- ORDERS BY STATUS ---';
SELECT status, COUNT(*) AS count FROM orders GROUP BY status;

PRINT '';
PRINT '--- PRODUCT AVAILABILITY ---';
SELECT product_name, stock, price FROM products WHERE stock > 0 ORDER BY stock DESC;

PRINT '';
PRINT '========================================';
PRINT 'VERIFICATION COMPLETE';
PRINT '========================================';
