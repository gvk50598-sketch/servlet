# Quick Start Guide - Shopping Cart Backend

## Prerequisites Check

```bash
# Check Java version (should be 11+)
java -version

# Check Maven version (should be 3.6+)
mvn -version

# Check Tomcat is installed
echo $CATALINA_HOME
```

## Step-by-Step Setup

### 1. Oracle Database Setup (One Time)

```bash
# Connect to Oracle as SYSDBA
sqlplus /nolog
CONNECT sys as sysdba

# Create shopping user
CREATE USER shopping_user IDENTIFIED BY password123;
GRANT CREATE SESSION, CREATE TABLE, UNLIMITED TABLESPACE TO shopping_user;

# Exit and reconnect as shopping_user
CONNECT shopping_user/password123

# Run database setup script
@path/to/DATABASE_SETUP.sql

# Verify tables created
SELECT * FROM user_tables;
```

### 2. Build the Project

```bash
cd "c:\Users\vamkr\OneDrive\Desktop\WAD Lab\Week-7\shopping-cart-backend"

# Clean previous builds
mvn clean

# Build the WAR file
mvn package

# Should create: target/shopping-cart.war
```

### 3. Deploy to Tomcat

```bash
# Copy WAR to Tomcat
cp target/shopping-cart.war %CATALINA_HOME%\webapps\

# OR manually copy the file to Tomcat/webapps/ directory
```

### 4. Start Tomcat

```bash
# Navigate to Tomcat bin directory
cd %CATALINA_HOME%\bin

# Start Tomcat
# On Windows
catalina.bat run

# On Linux/Mac
./catalina.sh run
```

### 5. Test the Application

```bash
# Open browser and visit:
http://localhost:8080/shopping-cart/

# Or test via curl:
curl http://localhost:8080/shopping-cart/api/products
```

## Common Issues & Solutions

### Issue: Connection refused
**Solution:** 
- Verify Oracle service is running
- Check connection string in DatabaseConfig.java
- Ensure port 1521 is accessible

### Issue: WAR not deploying
**Solution:**
- Check Tomcat is running
- Verify WAR file is in CATALINA_HOME/webapps/
- Check Tomcat logs: CATALINA_HOME/logs/catalina.out

### Issue: 404 Page Not Found
**Solution:**
- Wait 10-15 seconds for application to deploy
- Verify URL: http://localhost:8080/shopping-cart/
- Check Tomcat console for errors

### Issue: Database connection error
**Solution:**
- Test Oracle connection: sqlplus shopping_user/password123@localhost:1521/orcl
- Update DB_URL in DatabaseConfig.java if needed
- Check Oracle JDBC driver version

## Configuration Files Reference

### DatabaseConfig.java
```java
// Update these if your Oracle setup is different:
private static final String DB_URL = "jdbc:oracle:thin:@localhost:1521:orcl";
private static final String DB_USER = "shopping_user";
private static final String DB_PASSWORD = "password123";
```

### Tomcat server.xml
Location: %CATALINA_HOME%\conf\server.xml
```xml
<!-- Default port is 8080, change <Connector port="8080"> if needed -->
```

## API Quick Reference

### Get All Products
```bash
curl http://localhost:8080/shopping-cart/api/products
```

### Get Product by ID
```bash
curl http://localhost:8080/shopping-cart/api/products?id=1
```

### Create Product
```bash
curl -X POST http://localhost:8080/shopping-cart/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "productName": "Test Product",
    "description": "Test Description",
    "price": 99.99,
    "stock": 50,
    "category": "Test",
    "imageUrl": "test.jpg"
  }'
```

### Create Order
```bash
curl -X POST http://localhost:8080/shopping-cart/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "productId": 1,
    "quantity": 2
  }'
```

## Project Structure

```
shopping-cart-backend/
├── src/main/
│   ├── java/com/shopping/
│   │   ├── config/DatabaseConfig.java
│   │   ├── model/Product.java, Order.java
│   │   ├── dao/ProductDAO.java, OrderDAO.java
│   │   └── servlet/ProductServlet.java, OrderServlet.java
│   └── webapp/
│       ├── WEB-INF/web.xml
│       └── index.html
├── pom.xml
├── DATABASE_SETUP.sql
└── README.md
```

## Next Steps

1. ✅ Database setup complete
2. ✅ Application deployed
3. 📝 Test all CRUD operations
4. 🔗 Integrate with frontend (shopping-cart/index.html)
5. 📊 Monitor performance
6. 🔒 Add authentication/authorization

## Additional Resources

- [README.md](README.md) - Full documentation
- [DATABASE_SETUP.sql](DATABASE_SETUP.sql) - Database schema
- [pom.xml](pom.xml) - Maven dependencies

## Support

If issues arise:
1. Check Tomcat logs: `%CATALINA_HOME%\logs\catalina.out`
2. Check database connectivity
3. Review error messages in browser console
4. Ensure all files are properly deployed

---

**Happy coding! 🚀**
