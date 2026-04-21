package com.shopping.servlet;

import com.shopping.dao.OrderDAO;
import com.shopping.dao.ProductDAO;
import com.shopping.model.Order;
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

@WebServlet("/api/orders")
public class OrderServlet extends HttpServlet {
    
    private OrderDAO orderDAO;
    private ProductDAO productDAO;
    private Gson gson;
    
    @Override
    public void init() throws ServletException {
        super.init();
        orderDAO = new OrderDAO();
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
            String orderId = request.getParameter("id");
            String userId = request.getParameter("userId");
            
            if (orderId != null && !orderId.isEmpty()) {
                int id = Integer.parseInt(orderId);
                Order order = orderDAO.getOrderById(id);
                
                if (order != null) {
                    response.setStatus(HttpServletResponse.SC_OK);
                    out.println(gson.toJson(order));
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.println("{\"error\": \"Order not found\"}");
                }
                
            } else if (userId != null && !userId.isEmpty()) {
                int uId = Integer.parseInt(userId);
                List<Order> orders = orderDAO.getOrdersByUserId(uId);
                response.setStatus(HttpServletResponse.SC_OK);
                out.println(gson.toJson(orders));
                
            } else {
                List<Order> orders = orderDAO.getAllOrders();
                response.setStatus(HttpServletResponse.SC_OK);
                out.println(gson.toJson(orders));
            }
            
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.println("{\"error\": \"Invalid ID format\"}");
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
            Order order = gson.fromJson(request.getReader(), Order.class);
            
            if (order == null || order.getUserId() <= 0 || order.getProductId() <= 0) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println("{\"error\": \"User ID and Product ID are required\"}");
                return;
            }
            
            Product product = productDAO.getProductById(order.getProductId());
            if (product == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println("{\"error\": \"Product not found\"}");
                return;
            }
            
            if (product.getStock() < order.getQuantity()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println("{\"error\": \"Insufficient stock. Available: " + product.getStock() + "\"}");
                return;
            }
            
            order.setStatus("PENDING");
            order.setTotalPrice(product.getPrice() * order.getQuantity());
            
            boolean orderSuccess = orderDAO.createOrder(order);
            
            if (orderSuccess) {
                boolean stockSuccess = productDAO.updateStock(order.getProductId(), order.getQuantity());
                if (stockSuccess) {
                    response.setStatus(HttpServletResponse.SC_CREATED);
                    out.println("{\"message\": \"Order created successfully\"}");
                } else {
                    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    out.println("{\"error\": \"Order created but failed to update stock\"}");
                }
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.println("{\"error\": \"Failed to create order\"}");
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
            Order order = gson.fromJson(request.getReader(), Order.class);
            
            if (order == null || order.getOrderId() <= 0) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println("{\"error\": \"Order ID is required\"}");
                return;
            }
            
            Order existingOrder = orderDAO.getOrderById(order.getOrderId());
            if (existingOrder == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.println("{\"error\": \"Order not found\"}");
                return;
            }
            
            boolean success = orderDAO.updateOrder(order);
            if (success) {
                response.setStatus(HttpServletResponse.SC_OK);
                out.println("{\"message\": \"Order updated successfully\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.println("{\"error\": \"Failed to update order\"}");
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
            String orderId = request.getParameter("id");
            
            if (orderId == null || orderId.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println("{\"error\": \"Order ID is required\"}");
                return;
            }
            
            int id = Integer.parseInt(orderId);
            boolean success = orderDAO.deleteOrder(id);
            
            if (success) {
                response.setStatus(HttpServletResponse.SC_OK);
                out.println("{\"message\": \"Order deleted successfully\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.println("{\"error\": \"Order not found\"}");
            }
            
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.println("{\"error\": \"Invalid order ID format\"}");
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
}
