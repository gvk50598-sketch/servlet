# Shopping Cart Backend - Java Servlet + Oracle Database

A complete Java web application demonstrating CRUD operations using Servlet controllers and Oracle database integration.

## 📋 Project Structure

```
shopping-cart-backend/
├── src/main/
│   ├── java/com/shopping/
│   │   ├── config/
│   │   │   └── DatabaseConfig.java       # Database connection management
│   │   ├── model/
│   │   │   ├── Product.java              # Product model class
│   │   │   └── Order.java                # Order model class
│   │   ├── dao/
│   │   │   ├── ProductDAO.java           # Product CRUD operations
│   │   │   └── OrderDAO.java             # Order CRUD operations
│   │   └── servlet/
│   │       ├── ProductServlet.java       # Product REST API controller
│   │       └── OrderServlet.java         # Order REST API controller
│   └── webapp/
│       ├── WEB-INF/web.xml               # Servlet configuration
│       └── index.html                    # API documentation
├── pom.xml                                # Maven configuration
├── DATABASE_SETUP.sql                     # Oracle database schema
└── README.md                              # This file
```

## 🔧 Prerequisites

- Java Development Kit (JDK) 11+
- Apache Maven 3.6+
- Apache Tomcat 10+
- Oracle Database 19c+ (or higher)
- Oracle JDBC Driver (ojdbc11.jar)

## 📦 Dependencies

All dependencies are managed through Maven. Key libraries:

- **Servlet API 4.0.1** - Java Servlet support
- **Oracle JDBC 21.3.0.0** - Oracle database driver
- **Gson 2.10.1** - JSON serialization/deserialization
- **SLF4J 2.0.5** - Logging framework

## 🗄️ Database Setup

### 1. Connect to Oracle Database

```sql
sqlplus /nolog
CONNECT sys as sysdba
```

### 2. Create User

```sql
CREATE USER shopping_user IDENTIFIED BY password123;
GRANT CREATE SESSION, CREATE TABLE, UNLIMITED TABLESPACE TO shopping_user;
```

### 3. Execute Database Script

```sql
@DATABASE_SETUP.sql
```

This creates:
- `products` table - Product catalog
- `users` table - User accounts
- `orders` table - Customer orders
- `order_items` table - Individual items in orders
- Sequences and indexes for performance

## 🚀 Getting Started

### 1. Build the Project

```bash
cd shopping-cart-backend
mvn clean package
```

This generates `shopping-cart.war` in the `target/` directory.

### 2. Deploy to Tomcat

1. Copy `target/shopping-cart.war` to `TOMCAT_HOME/webapps/`
2. Start Tomcat:
   ```bash
   ./catalina.sh run
   ```

### 3. Access the Application

- **API Documentation**: http://localhost:8080/shopping-cart/
- **Product API**: http://localhost:8080/shopping-cart/api/products
- **Order API**: http://localhost:8080/shopping-cart/api/orders

## 📡 API Endpoints

### Products API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products` | Get all products |
| GET | `/api/products?id=1` | Get product by ID |
| GET | `/api/products?category=Electronics` | Get products by category |
| POST | `/api/products` | Create new product |
| PUT | `/api/products` | Update existing product |
| DELETE | `/api/products?id=1` | Delete product by ID |

### Orders API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/orders` | Get all orders |
| GET | `/api/orders?id=1` | Get order by ID |
| GET | `/api/orders?userId=1` | Get orders by user ID |
| POST | `/api/orders` | Create new order |
| PUT | `/api/orders` | Update existing order |
| DELETE | `/api/orders?id=1` | Delete order by ID |

## 📝 Example Requests

### Create Product
```bash
curl -X POST http://localhost:8080/shopping-cart/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "productName": "USB Hub",
    "description": "7-port USB hub",
    "price": 49.99,
    "stock": 100,
    "category": "Accessories",
    "imageUrl": "hub.jpg"
  }'
```

### Create Order
```bash
curl -X POST http://localhost:8080/shopping-cart/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "productId": 2,
    "quantity": 3
  }'
```

### Update Order Status
```bash
curl -X PUT http://localhost:8080/shopping-cart/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 1,
    "userId": 1,
    "productId": 2,
    "quantity": 3,
    "totalPrice": 89.97,
    "status": "SHIPPED"
  }'
```

### Get All Products
```bash
curl http://localhost:8080/shopping-cart/api/products
```

## 🏗️ Architecture

### Layered Architecture

```
┌─────────────────────────────────────┐
│      Servlet Controllers            │← HTTP Request/Response
│  (ProductServlet, OrderServlet)     │
├─────────────────────────────────────┤
│      Model Classes                  │← Data Structures
│  (Product, Order)                   │
├─────────────────────────────────────┤
│      DAO Layer                      │← Database Operations
│  (ProductDAO, OrderDAO)             │
├─────────────────────────────────────┤
│      Database Config                │← Connection Management
│  (DatabaseConfig)                   │
├─────────────────────────────────────┤
│      Oracle Database                │← Data Storage
└─────────────────────────────────────┘
```

## 🔐 Features

✅ **CRUD Operations** - Complete Create, Read, Update, Delete functionality
✅ **RESTful API** - Standard HTTP methods for data manipulation
✅ **Stock Management** - Automatic stock updates on order creation
✅ **Error Handling** - Comprehensive error responses with status codes
✅ **JSON Support** - Easy integration with frontend applications
✅ **Connection Pooling** - Efficient database connection management
✅ **Input Validation** - Server-side validation of all inputs

## 🛠️ Configuration

### Database Connection

Edit `src/main/java/com/shopping/config/DatabaseConfig.java`:

```java
private static final String DB_URL = "jdbc:oracle:thin:@localhost:1521:orcl";
private static final String DB_USER = "shopping_user";
private static final String DB_PASSWORD = "password123";
```

### Tomcat Port

Modify `TOMCAT_HOME/conf/server.xml`:

```xml
<Connector port="8080" protocol="HTTP/1.1" connectionTimeout="20000" redirectPort="8443" />
```

## 📊 Database Schema

### Products Table
```sql
product_id      Number (Primary Key)
product_name    Varchar2
description     Varchar2
price           Number (Decimal)
stock           Number
category        Varchar2
image_url       Varchar2
created_date    Timestamp
```

### Orders Table
```sql
order_id        Number (Primary Key)
user_id         Number (Foreign Key)
product_id      Number (Foreign Key)
quantity        Number
total_price     Number (Decimal)
status          Varchar2
order_date      Timestamp
delivery_date   Timestamp
```

## 🐛 Troubleshooting

### Connection Failed
- Verify Oracle service is running
- Check database credentials in `DatabaseConfig.java`
- Ensure JDBC driver is in classpath

### Servlet Not Found
- Verify WAR file is deployed to Tomcat/webapps
- Check @WebServlet annotations are correct
- Restart Tomcat server

### Stock Not Updating
- Verify foreign key relationships
- Check transaction isolation level
- Review database logs

## 📚 Learning Resources

- [Oracle JDBC Documentation](https://docs.oracle.com/en/database/oracle/oracle-database/21/jjdbc/)
- [Servlet 4.0 Specification](https://javaee.github.io/servlet-spec/)
- [JDBC Best Practices](https://docs.oracle.com/en/java/javase/11/docs/api/java.sql/)

## 🔄 Integration with Frontend

The API can be easily integrated with the shopping cart frontend using JavaScript fetch:

```javascript
// Get all products
fetch('http://localhost:8080/shopping-cart/api/products')
  .then(response => response.json())
  .then(data => console.log(data));

// Create order
fetch('http://localhost:8080/shopping-cart/api/orders', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ userId: 1, productId: 1, quantity: 2 })
})
.then(response => response.json())
.then(data => console.log(data));
```

## 📝 License

This project is for educational purposes.

## 💡 Future Enhancements

- [ ] Implement Spring Framework
- [ ] Add authentication & authorization
- [ ] Implement pagination
- [ ] Add search and filtering
- [ ] Implement caching layer
- [ ] Add transaction management
- [ ] Create admin dashboard
- [ ] Add payment integration

---

**Created for WAD Lab - Week 7-9 Assignment**
