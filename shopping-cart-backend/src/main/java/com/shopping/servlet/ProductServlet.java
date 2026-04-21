package com.shopping.servlet;

import com.shopping.dao.ProductDAO;
import com.shopping.model.Product;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/api/products")
public class ProductServlet extends HttpServlet {
    
    private ProductDAO productDAO;
    private Gson gson;
    
    @Override
    public void init() throws ServletException {
        super.init();
        productDAO = new ProductDAO();
        gson = new GsonBuilder().setPrettyPrinting().create();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            String productId = request.getParameter("id");
            String category = request.getParameter("category");
            
            if (productId != null && !productId.isEmpty()) {
                int id = Integer.parseInt(productId);
                Product product = productDAO.getProductById(id);
                
                if (product != null) {
                    response.setStatus(HttpServletResponse.SC_OK);
                    out.println(gson.toJson(product));
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.println("{\"error\": \"Product not found\"}");
                }
                
            } else if (category != null && !category.isEmpty()) {
                List<Product> products = productDAO.getProductsByCategory(category);
                response.setStatus(HttpServletResponse.SC_OK);
                out.println(gson.toJson(products));
                
            } else {
                List<Product> products = productDAO.getAllProducts();
                response.setStatus(HttpServletResponse.SC_OK);
                out.println(gson.toJson(products));
            }
            
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.println("{\"error\": \"Invalid product ID format\"}");
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            Product product = gson.fromJson(request.getReader(), Product.class);
            
            if (product == null || product.getProductName() == null || product.getProductName().isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println("{\"error\": \"Product name is required\"}");
                return;
            }
            
            boolean success = productDAO.createProduct(product);
            
            if (success) {
                response.setStatus(HttpServletResponse.SC_CREATED);
                out.println("{\"message\": \"Product created successfully\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.println("{\"error\": \"Failed to create product\"}");
            }
            
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            Product product = gson.fromJson(request.getReader(), Product.class);
            
            if (product == null || product.getProductId() <= 0) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println("{\"error\": \"Product ID is required\"}");
                return;
            }
            
            Product existingProduct = productDAO.getProductById(product.getProductId());
            if (existingProduct == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.println("{\"error\": \"Product not found\"}");
                return;
            }
            
            boolean success = productDAO.updateProduct(product);
            if (success) {
                response.setStatus(HttpServletResponse.SC_OK);
                out.println("{\"message\": \"Product updated successfully\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.println("{\"error\": \"Failed to update product\"}");
            }
            
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            String productId = request.getParameter("id");
            
            if (productId == null || productId.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println("{\"error\": \"Product ID is required\"}");
                return;
            }
            
            int id = Integer.parseInt(productId);
            boolean success = productDAO.deleteProduct(id);
            
            if (success) {
                response.setStatus(HttpServletResponse.SC_OK);
                out.println("{\"message\": \"Product deleted successfully\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.println("{\"error\": \"Product not found\"}");
            }
            
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.println("{\"error\": \"Invalid product ID format\"}");
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
}
