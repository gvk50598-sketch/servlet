package com.shopping.dao;

import com.shopping.config.DatabaseConfig;
import com.shopping.model.Order;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    
    public boolean createOrder(Order order) {
        String sql = "INSERT INTO orders (user_id, product_id, quantity, total_price, status, order_date) " +
                     "VALUES (?, ?, ?, ?, ?, SYSDATE)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, order.getUserId());
            pstmt.setInt(2, order.getProductId());
            pstmt.setInt(3, order.getQuantity());
            pstmt.setDouble(4, order.getTotalPrice());
            pstmt.setString(5, order.getStatus());
            
            int rowsAffected = pstmt.executeUpdate();
            System.out.println("✓ Order created for user ID: " + order.getUserId());
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("✗ Error creating order: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public Order getOrderById(int orderId) {
        String sql = "SELECT * FROM orders WHERE order_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToOrder(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("✗ Error reading order: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Order> getOrdersByUserId(int userId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY order_date DESC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }
            System.out.println("✓ Retrieved " + orders.size() + " orders for user ID: " + userId);
            
        } catch (SQLException e) {
            System.err.println("✗ Error reading orders: " + e.getMessage());
            e.printStackTrace();
        }
        return orders;
    }
    
    /**
     * READ: Get all orders
     * @return List of all orders
     */
    public List<Order> getAllOrders() {
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }
            System.out.println("✓ Retrieved " + orders.size() + " total orders");
            
        } catch (SQLException e) {
            System.err.println("✗ Error reading all orders: " + e.getMessage());
            e.printStackTrace();
        }
        return orders;
    }
    
    /**
     * UPDATE: Update an existing order
     * @param order Order object with updated fields
     * @return true if update successful, false otherwise
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, order.getProductId());
            pstmt.setInt(2, order.getQuantity());
            pstmt.setDouble(3, order.getTotalPrice());
            pstmt.setString(4, order.getStatus());
            pstmt.setTimestamp(5, order.getDeliveryDate() != null ? 
                Timestamp.valueOf(order.getDeliveryDate()) : null);
            pstmt.setInt(6, order.getOrderId());
            
            int rowsAffected = pstmt.executeUpdate();
            System.out.println("✓ Order updated: " + order.getOrderId());
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("✗ Error updating order: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * DELETE: Delete an order by ID
     * @param orderId ID of the order to delete
     * @return true if deletion successful, false otherwise
     */
            
            pstmt.setInt(1, orderId);
            int rowsAffected = pstmt.executeUpdate();
            System.out.println("✓ Order deleted with ID: " + orderId);
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("✗ Error deleting order: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * UPDATE: Update order status
     * @param orderId Order ID
     * @param status New status
     * @return true if update successful, false otherwise
     */
    public boolean updateOrderStatus(int orderId, String status) {
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
            System.out.println("✓ Order status updated to: " + status);
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("✗ Error updating order status: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Helper method to map ResultSet to Order object
     */
    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderId(rs.getInt("order_id"));
        order.setUserId(rs.getInt("user_id"));
        order.setProductId(rs.getInt("product_id"));
        order.setQuantity(rs.getInt("quantity"));
        order.setTotalPrice(rs.getDouble("total_price"));
        order.setStatus(rs.getString("status"));
            order.setOrderDate(orderDate.toLocalDateTime());
        }
        
        Timestamp deliveryDate = rs.getTimestamp("delivery_date");
        if (deliveryDate != null) {
            order.setDeliveryDate(deliveryDate.toLocalDateTime());
        }
        
        return order;
    }
}
