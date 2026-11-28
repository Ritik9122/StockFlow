# StockFlow — Smart Inventory & Order Management System
Local portfolio demo: Java 25 (LTS), Spring Boot, Spring Data JPA, REST, H2 or MySQL, HTML/CSS/JS.

## Windows / VS Code quick start
1. Install JDK 25 (LTS) and Apache Maven 3.9+ (add both to PATH). Install VS Code and Extension Pack for Java.
2. Extract ZIP, open the StockFlow folder (the one containing pom.xml) in VS Code.
3. Open Terminal > New Terminal (PowerShell). Check `java -version` and `mvn -version`.
4. Run `mvn spring-boot:run`. First run needs internet to download dependencies.
5. Open http://localhost:8080 in your browser. Do not use Live Server. H2 creates a persistent local database automatically; no MySQL installation needed for this mode.
6. Add a product (SKU M001, Mouse, price 500, stock 20, threshold 5). Place an order for 16; stock becomes 4 and a low-stock alert appears. Try ordering 5 more; it should fail. Stop with Ctrl+C.

## MySQL mode (recommended for SQL practice)
Install/start MySQL Server, run database/setup.sql in MySQL Workbench, then in PowerShell:
```powershell
$env:DB_USER="root"
$env:DB_PASSWORD="your_mysql_password"
$env:SPRING_PROFILES_ACTIVE="mysql"
mvn spring-boot:run
```
The MySQL database is separate from H2. Hibernate creates tables. Never commit passwords. To return to H2: `Remove-Item Env:SPRING_PROFILES_ACTIVE`.

## API reference (Postman, base http://localhost:8080/api)
- GET /products?q=mouse — search and sort
- POST /products — JSON: {"sku":"M001","name":"Mouse","price":500,"stock":20,"reorderLevel":5}
- PUT /products/1 — same JSON fields, replace product values
- DELETE /products/1 — delete product, preserve sales history
- POST /orders — JSON: {"productId":1,"quantity":2}
- GET /orders — order history
- GET /alerts — priority queue of low stock products
- GET /stats — dashboard totals
Use actual IDs returned by POST. Set Content-Type: application/json.

## Interview preparation
Controller handles HTTP; service handles business logic; repositories handle persistence; entities map to tables. ArrayList and comparator support search/sort (linear scan and O(n log n) sorting). PriorityQueue prioritizes stock deficits (O(n log n) worst case). A transactional order uses a pessimistic database row lock to prevent concurrent overselling. BigDecimal represents money. Sales retain product name and price total even if a product is deleted. The frontend calls APIs using fetch.

## Scope and limitations
Single-product orders, local single-admin demo, no authentication, no payments, no supplier management or stock adjustment audit trail. Do not expose publicly without authentication and security hardening. Search loads all products; production systems should use database filtering and pagination. Source supplied as starter project; understand and test before claiming it on your resume. Maven is not bundled; build/runtime not verified in the generation environment.
