package com.shopping.dao;

import com.shopping.config.DatabaseConfig;
import com.shopping.model.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    
    public boolean createProduct(Product product) {
        String sql = "INSERT INTO products (product_name, description, price, stock, category, image_url) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, product.getProductName());
            pstmt.setString(2, product.getDescription());
            pstmt.setDouble(3, product.getPrice());
            pstmt.setInt(4, product.getStock());
            pstmt.setString(5, product.getCategory());
            pstmt.setString(6, product.getImageUrl());
            
            int rowsAffected = pstmt.executeUpdate();
            System.out.println("✓ Product created: " + product.getProductName());
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("✗ Error creating product: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public Product getProductById(int productId) {
        String sql = "SELECT * FROM products WHERE product_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, productId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToProduct(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("✗ Error reading product: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * READ: Get all products
     * @return List of all products
     */
    public List<Product> getAllProducts() {
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
            System.out.println("✓ Retrieved " + products.size() + " products");
            
        } catch (SQLException e) {
            System.err.println("✗ Error reading all products: " + e.getMessage());
            e.printStackTrace();
        }
        return products;
    }
    
    /**
     * READ: Get products by category
     * @param category Category name
     * @return List of products in that category
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, category);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("✗ Error reading products by category: " + e.getMessage());
            e.printStackTrace();
        }
        return products;
    }
    
    /**
     * UPDATE: Update an existing product
     * @param product Product object with updated fields
     * @return true if update successful, false otherwise
     */
    public boolean updateProduct(Product product) {
        String sql = "UPDATE products SET product_name=?, description=?, price=?, stock=?, category=?, image_url=? " +
                     "WHERE product_id=?";
        
            pstmt.setDouble(3, product.getPrice());
            pstmt.setInt(4, product.getStock());
            pstmt.setString(5, product.getCategory());
            pstmt.setString(6, product.getImageUrl());
            pstmt.setInt(7, product.getProductId());
            
            int rowsAffected = pstmt.executeUpdate();
            System.out.println("✓ Product updated: " + product.getProductName());
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("✗ Error updating product: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * DELETE: Delete a product by ID
     * @param productId ID of the product to delete
     * @return true if deletion successful, false otherwise
     */
    public boolean deleteProduct(int productId) {
        String sql = "DELETE FROM products WHERE product_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
        } catch (SQLException e) {
            System.err.println("✗ Error deleting product: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * UPDATE: Update product stock
     * @param productId ID of the product
     * @param quantity Quantity to subtract from stock
     * @return true if update successful, false otherwise
     */
    public boolean updateStock(int productId, int quantity) {
        String sql = "UPDATE products SET stock = stock - ? WHERE product_id = ? AND stock >= ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, quantity);
            pstmt.setInt(2, productId);
            pstmt.setInt(3, quantity);
            System.err.println("✗ Error updating stock: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Helper method to map ResultSet to Product object
     */
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setProductId(rs.getInt("product_id"));
        product.setProductName(rs.getString("product_name"));
        product.setDescription(rs.getString("description"));
        product.setPrice(rs.getDouble("price"));
        product.setStock(rs.getInt("stock"));
        product.setCategory(rs.getString("category"));
        product.setImageUrl(rs.getString("image_url"));
        return product;
    }
}
