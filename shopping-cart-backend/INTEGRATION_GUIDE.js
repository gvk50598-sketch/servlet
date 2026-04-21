/**
 * INTEGRATION GUIDE: Shopping Cart Frontend ↔ Backend Integration
 * 
 * This file shows how to modify your existing shopping cart application
 * to work with the Java Spring Backend API
 */

// ============================================================
// 1. UPDATED SCRIPT.JS - Add API Calls to Existing Frontend
// ============================================================

// Add this to your existing shopping-cart/script.js

// API BASE URL - Update this to match your Tomcat server
const API_BASE_URL = 'http://localhost:8080/shopping-cart/api';

// PRODUCTS API FUNCTIONS
const ProductAPI = {
    /**
     * Fetch all products from backend
     */
    async getAllProducts() {
        try {
            const response = await fetch(`${API_BASE_URL}/products`);
            if (!response.ok) throw new Error('Failed to fetch products');
            return await response.json();
        } catch (error) {
            console.error('Error fetching products:', error);
            return [];
        }
    },

    /**
     * Fetch product by ID
     */
    async getProduct(productId) {
        try {
            const response = await fetch(`${API_BASE_URL}/products?id=${productId}`);
            if (!response.ok) throw new Error('Product not found');
            return await response.json();
        } catch (error) {
            console.error('Error fetching product:', error);
            return null;
        }
    },

    /**
     * Fetch products by category
     */
    async getProductsByCategory(category) {
        try {
            const response = await fetch(`${API_BASE_URL}/products?category=${category}`);
            if (!response.ok) throw new Error('Failed to fetch products');
            return await response.json();
        } catch (error) {
            console.error('Error fetching products:', error);
            return [];
        }
    },

    /**
     * Create new product (Admin)
     */
    async createProduct(productData) {
        try {
            const response = await fetch(`${API_BASE_URL}/products`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(productData)
            });
            if (!response.ok) throw new Error('Failed to create product');
            return await response.json();
        } catch (error) {
            console.error('Error creating product:', error);
            return null;
        }
    },

    /**
     * Update product (Admin)
     */
    async updateProduct(productData) {
        try {
            const response = await fetch(`${API_BASE_URL}/products`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(productData)
            });
            if (!response.ok) throw new Error('Failed to update product');
            return await response.json();
        } catch (error) {
            console.error('Error updating product:', error);
            return null;
        }
    },

    /**
     * Delete product (Admin)
     */
    async deleteProduct(productId) {
        try {
            const response = await fetch(`${API_BASE_URL}/products?id=${productId}`, {
                method: 'DELETE'
            });
            if (!response.ok) throw new Error('Failed to delete product');
            return await response.json();
        } catch (error) {
            console.error('Error deleting product:', error);
            return null;
        }
    }
};

// ORDERS API FUNCTIONS
const OrderAPI = {
    /**
     * Fetch all orders
     */
    async getAllOrders() {
        try {
            const response = await fetch(`${API_BASE_URL}/orders`);
            if (!response.ok) throw new Error('Failed to fetch orders');
            return await response.json();
        } catch (error) {
            console.error('Error fetching orders:', error);
            return [];
        }
    },

    /**
     * Fetch orders by user ID
     */
    async getOrdersByUserId(userId) {
        try {
            const response = await fetch(`${API_BASE_URL}/orders?userId=${userId}`);
            if (!response.ok) throw new Error('Failed to fetch orders');
            return await response.json();
        } catch (error) {
            console.error('Error fetching orders:', error);
            return [];
        }
    },

    /**
     * Create new order
     */
    async createOrder(orderData) {
        try {
            const response = await fetch(`${API_BASE_URL}/orders`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(orderData)
            });
            if (!response.ok) throw new Error('Failed to create order');
            return await response.json();
        } catch (error) {
            console.error('Error creating order:', error);
            throw error;
        }
    },

    /**
     * Update order status
     */
    async updateOrder(orderId, status) {
        try {
            const order = { orderId, status };
            const response = await fetch(`${API_BASE_URL}/orders`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(order)
            });
            if (!response.ok) throw new Error('Failed to update order');
            return await response.json();
        } catch (error) {
            console.error('Error updating order:', error);
            return null;
        }
    },

    /**
     * Delete order
     */
    async deleteOrder(orderId) {
        try {
            const response = await fetch(`${API_BASE_URL}/orders?id=${orderId}`, {
                method: 'DELETE'
            });
            if (!response.ok) throw new Error('Failed to delete order');
            return await response.json();
        } catch (error) {
            console.error('Error deleting order:', error);
            return null;
        }
    }
};

// ============================================================
// 2. MODIFY EXISTING FUNCTIONS
// ============================================================

/**
 * Replace your existing renderProducts function to use API
 */
async function renderProducts() {
    const productGrid = document.getElementById('product-grid');
    
    try {
        // Fetch products from backend
        const products = await ProductAPI.getAllProducts();
        
        productGrid.innerHTML = products.map(product => `
            <div class="product-card">
                <div class="product-image">
                    <img src="${product.imageUrl || 'placeholder.jpg'}" alt="${product.productName}">
                    <span class="product-category">${product.category || 'Uncategorized'}</span>
                </div>
                <h3>${product.productName}</h3>
                <p class="product-description">${product.description || ''}</p>
                <p class="product-stock">
                    Stock: <strong>${product.stock}</strong> available
                </p>
                <div class="product-footer">
                    <span class="product-price">$${product.price.toFixed(2)}</span>
                    <button class="btn small" onclick="addToCart(${product.productId})">
                        Add to Cart
                    </button>
                </div>
            </div>
        `).join('');
        
    } catch (error) {
        console.error('Error rendering products:', error);
        productGrid.innerHTML = '<p class="error">Failed to load products</p>';
    }
}

/**
 * Enhanced addToCart function
 */
function addToCart(productId) {
    // Get current user (assuming you have a user system)
    const userId = getCurrentUserId(); // Implement based on your auth
    
    if (!userId) {
        alert('Please log in to add items to cart');
        return;
    }
    
    // Add to cart in localStorage
    const cart = JSON.parse(localStorage.getItem('cart')) || {};
    cart[productId] = (cart[productId] || 0) + 1;
    localStorage.setItem('cart', JSON.stringify(cart));
    
    // Update cart count
    updateCartCount();
    
    // Show toast notification
    showToast('Added to cart!', 'success');
}

/**
 * Checkout function that creates orders
 */
async function checkout() {
    const cart = JSON.parse(localStorage.getItem('cart')) || {};
    const userId = getCurrentUserId();
    
    if (Object.keys(cart).length === 0) {
        alert('Cart is empty!');
        return;
    }
    
    if (!userId) {
        alert('Please log in to checkout');
        return;
    }
    
    try {
        // Create orders for each product in cart
        for (const [productId, quantity] of Object.entries(cart)) {
            const orderData = {
                userId: userId,
                productId: parseInt(productId),
                quantity: quantity
            };
            
            await OrderAPI.createOrder(orderData);
        }
        
        // Clear cart
        localStorage.removeItem('cart');
        updateCartCount();
        
        showToast('Order placed successfully!', 'success');
        window.location.href = 'order-confirmation.html';
        
    } catch (error) {
        console.error('Checkout error:', error);
        showToast('Failed to place order: ' + error.message, 'error');
    }
}

/**
 * View order history
 */
async function viewOrderHistory() {
    const userId = getCurrentUserId();
    
    if (!userId) {
        alert('Please log in to view orders');
        return;
    }
    
    try {
        const orders = await OrderAPI.getOrdersByUserId(userId);
        displayOrderHistory(orders);
    } catch (error) {
        console.error('Error fetching orders:', error);
        alert('Failed to load order history');
    }
}

// ============================================================
// 3. INITIALIZE ON PAGE LOAD
// ============================================================

// Add this to your existing DOMContentLoaded event
document.addEventListener('DOMContentLoaded', async () => {
    // Load and render products from backend
    await renderProducts();
    
    // Restore cart from localStorage
    updateCartCount();
    
    // Set up event listeners
    const searchInput = document.getElementById('search');
    const sortSelect = document.getElementById('sort');
    
    if (searchInput) {
        searchInput.addEventListener('input', handleSearch);
    }
    
    if (sortSelect) {
        sortSelect.addEventListener('change', handleSort);
    }
});

// ============================================================
// 4. ERROR HANDLING & NOTIFICATIONS
// ============================================================

/**
 * Show toast notifications
 */
function showToast(message, type = 'info') {
    const toast = document.getElementById('toast');
    if (toast) {
        toast.textContent = message;
        toast.className = `toast ${type}`;
        toast.classList.remove('hidden');
        
        setTimeout(() => {
            toast.classList.add('hidden');
        }, 3000);
    }
}

/**
 * Helper function - Get current user ID
 * Implement based on your authentication system
 */
function getCurrentUserId() {
    // Example: Get from localStorage, session, or JWT
    return localStorage.getItem('userId') || null;
}

/**
 * Helper function - Update cart count display
 */
function updateCartCount() {
    const cart = JSON.parse(localStorage.getItem('cart')) || {};
    const count = Object.values(cart).reduce((a, b) => a + b, 0);
    const cartCount = document.getElementById('nav-cart-count');
    if (cartCount) {
        cartCount.textContent = count;
    }
}

// ============================================================
// 5. CSS UPDATES - Add to your styles.css
// ============================================================

/*
.toast {
    position: fixed;
    top: 20px;
    right: 20px;
    padding: 15px 20px;
    background: #333;
    color: white;
    border-radius: 4px;
    z-index: 1000;
    animation: slideIn 0.3s ease-out;
}

.toast.success {
    background: #4caf50;
}

.toast.error {
    background: #f44336;
}

.toast.hidden {
    display: none;
}

@keyframes slideIn {
    from {
        transform: translateX(400px);
        opacity: 0;
    }
    to {
        transform: translateX(0);
        opacity: 1;
    }
}

.product-stock {
    color: #666;
    font-size: 0.9em;
    margin: 8px 0;
}

.error {
    color: #f44336;
    text-align: center;
    padding: 20px;
}
*/

// ============================================================
// 6. CORS CONFIGURATION
// ============================================================

/**
 * If you get CORS errors, add this to web.xml in the backend:
 * 
 * <filter>
 *     <filter-name>CORS</filter-name>
 *     <filter-class>org.apache.catalina.filters.CorsFilter</filter-class>
 *     <init-param>
 *         <param-name>cors.allowed.origins</param-name>
 *         <param-value>*</param-value>
 *     </init-param>
 * </filter>
 * <filter-mapping>
 *     <filter-name>CORS</filter-name>
 *     <url-pattern>/*</url-pattern>
 * </filter-mapping>
 */

console.log('✓ API integration loaded successfully');
console.log('API Base URL:', API_BASE_URL);
