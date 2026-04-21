# 🧪 Testing Guide - Shopping Cart Backend API

## Version Check ✓
- **Credentials Updated**: ✓ 
  - Username: `24071A0527`
  - Password: `24071A0527`
  - Connection String: `jdbc:oracle:thin:@localhost:1521:orcl11g`

- **Comments Removed**: ✓ All JavaDoc and inline comments removed from Java files

## Prerequisites for Testing

### 1. Install Maven (if not installed)

**Windows:**
```powershell
# Download Maven from https://maven.apache.org/download.cgi
# Extract to C:\maven
# Add to PATH: C:\maven\bin
# Verify:
mvn --version
```

**Linux/Mac:**
```bash
sudo apt-get install maven  # Ubuntu/Debian
brew install maven           # macOS
```

### 2. Verify Java Installation
```bash
java -version  # Should be 11 or higher
```

### 3. Verify Oracle Connection
```bash
sqlplus 24071A0527/24071A0527@localhost:1521:orcl11g
```

## Build Steps

### Step 1: Navigate to Project
```bash
cd "c:\Users\vamkr\OneDrive\Desktop\WAD Lab\Week-7\shopping-cart-backend"
```

### Step 2: Clean Previous Builds
```bash
mvn clean
```

### Step 3: Build the Project
```bash
mvn package
```

Expected output:
```
[INFO] BUILD SUCCESS
[INFO] Total time: XX.XXs
[INFO] Finished at: ...
```

### Step 4: Verify WAR File
```bash
dir target\shopping-cart.war
```

Output should show: `shopping-cart.war` file

## Deployment Steps

### Step 1: Copy WAR to Tomcat
```bash
# Copy from:
target\shopping-cart.war

# To:
%CATALINA_HOME%\webapps\shopping-cart.war
```

### Step 2: Start Tomcat
```bash
# Navigate to Tomcat bin directory
cd %CATALINA_HOME%\bin

# Start Tomcat
catalina.bat run
```

Expected console output:
```
Server startup in XX ms
```

### Step 3: Wait for Deployment
- Wait 10-15 seconds for application to fully deploy
- Application should auto-expand to `webapps\shopping-cart\`

## Test Endpoints

### Test 1: Check if Server is Running
```bash
curl http://localhost:8080/shopping-cart/

# Expected: HTML page with API documentation
```

### Test 2: Get All Products
```bash
curl http://localhost:8080/shopping-cart/api/products

# Expected Status: 200 OK
# Expected Response: JSON array of products
```

### Test 3: Get Product by ID
```bash
curl http://localhost:8080/shopping-cart/api/products?id=1

# Expected Status: 200 OK if exists, 404 if not
```

### Test 4: Create Product
```bash
curl -X POST http://localhost:8080/shopping-cart/api/products ^
  -H "Content-Type: application/json" ^
  -d "{\"productName\":\"Laptop\",\"price\":999.99,\"stock\":50,\"category\":\"Electronics\",\"description\":\"High-performance laptop\",\"imageUrl\":\"laptop.jpg\"}"

# Expected Status: 201 Created
```

### Test 5: Get Product by Category
```bash
curl http://localhost:8080/shopping-cart/api/products?category=Electronics

# Expected Status: 200 OK
```

### Test 6: Update Product
```bash
curl -X PUT http://localhost:8080/shopping-cart/api/products ^
  -H "Content-Type: application/json" ^
  -d "{\"productId\":1,\"productName\":\"Laptop Pro\",\"price\":1199.99,\"stock\":40,\"category\":\"Electronics\",\"description\":\"High-performance laptop\",\"imageUrl\":\"laptop.jpg\"}"

# Expected Status: 200 OK
```

### Test 7: Delete Product
```bash
curl -X DELETE http://localhost:8080/shopping-cart/api/products?id=1

# Expected Status: 200 OK if exists, 404 if not
```

### Test 8: Create Order
```bash
curl -X POST http://localhost:8080/shopping-cart/api/orders ^
  -H "Content-Type: application/json" ^
  -d "{\"userId\":1,\"productId\":1,\"quantity\":2}"

# Expected Status: 201 Created
```

### Test 9: Get All Orders
```bash
curl http://localhost:8080/shopping-cart/api/orders

# Expected Status: 200 OK
```

### Test 10: Get Orders by User
```bash
curl http://localhost:8080/shopping-cart/api/orders?userId=1

# Expected Status: 200 OK
```

## Advanced Testing with Postman

### Import Collection
1. Open Postman
2. Create new Collection: "Shopping Cart API"
3. Add Requests (see below)

### Postman Requests

#### Create Product
- Method: POST
- URL: `http://localhost:8080/shopping-cart/api/products`
- Headers: `Content-Type: application/json`
- Body:
```json
{
  "productName": "USB Hub",
  "description": "7-port USB hub",
  "price": 49.99,
  "stock": 100,
  "category": "Accessories",
  "imageUrl": "hub.jpg"
}
```

#### Create Order
- Method: POST
- URL: `http://localhost:8080/shopping-cart/api/orders`
- Headers: `Content-Type: application/json`
- Body:
```json
{
  "userId": 1,
  "productId": 1,
  "quantity": 3
}
```

## Expected Test Results

### Successful Response Format (Products)
```json
{
  "productId": 1,
  "productName": "Laptop",
  "description": "High-performance laptop",
  "price": 999.99,
  "stock": 50,
  "category": "Electronics",
  "imageUrl": "laptop.jpg"
}
```

### Successful Response Format (Orders)
```json
{
  "orderId": 1,
  "userId": 1,
  "productId": 1,
  "quantity": 2,
  "totalPrice": 1999.98,
  "status": "PENDING",
  "orderDate": "2026-03-25T10:30:00",
  "deliveryDate": null
}
```

### Error Response Format
```json
{
  "error": "Product not found"
}
```

## Troubleshooting

### Issue: Connection Failed
**Solution:**
- Verify Oracle service is running
- Check credentials: `sqlplus 24071A0527/24071A0527@localhost:1521:orcl11g`
- Verify database connection string in DatabaseConfig.java

### Issue: 404 Page Not Found
**Solution:**
- Verify URL spelling
- Wait 15+ seconds for application deployment
- Check Tomcat logs in `%CATALINA_HOME%\logs\`

### Issue: Invalid JSON Request
**Solution:**
- Verify Content-Type header is set to `application/json`
- Validate JSON syntax using jsonlint.com
- Ensure all required fields are included

### Issue: 500 Internal Server Error
**Solution:**
- Check Tomcat console for error messages
- Verify Oracle credentials are correct
- Check database table exists: `SELECT * FROM products;`

## Performance Testing

### Load Test with Multiple Requests
```bash
# Get all products 100 times
for ($i=1; $i -le 100; $i++) {
  curl http://localhost:8080/shopping-cart/api/products
}
```

### Stress Test - Create Orders
```bash
# Create 10 orders
for ($i=1; $i -le 10; $i++) {
  curl -X POST http://localhost:8080/shopping-cart/api/orders `
    -H "Content-Type: application/json" `
    -d "{\"userId\":1,\"productId\":1,\"quantity\":1}"
}
```

## API Status Codes Reference

| Status | Meaning | Example |
|--------|---------|---------|
| 200 | OK | GET successful |
| 201 | Created | POST successful |
| 400 | Bad Request | Invalid parameters |
| 404 | Not Found | Product/Order doesn't exist |
| 500 | Server Error | Database connection failed |

## Summary Checklist

- [ ] Java 11+ installed
- [ ] Maven installed and configured
- [ ] Oracle database running
- [ ] Oracle user `24071A0527` created
- [ ] Database tables created (`DATABASE_SETUP.sql` executed)
- [ ] Project built successfully (`mvn package`)
- [ ] WAR file copied to Tomcat
- [ ] Tomcat started
- [ ] API documentation page accessible (http://localhost:8080/shopping-cart/)
- [ ] All 10 tests passing

## Next Steps

1. Install Maven
2. Build project: `mvn clean package`
3. Deploy to Tomcat
4. Run all tests
5. Monitor logs for errors

---

**Ready to Deploy & Test! 🚀**
