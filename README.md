# E-commerce Service (Customer & Order API)

A basic end-to-end **Spring Boot** REST API for managing customers and their orders, built as a training project.

It shows how the usual layers of a Spring Boot application fit together:

| Concern | Used here |
|---|---|
| Framework | Spring Boot 4.2 (Spring Web MVC) |
| Language | Java 21 |
| Persistence | Spring Data JPA / Hibernate |
| Database | PostgreSQL |
| Validation | Jakarta Bean Validation (`@NotBlank`, `@Email`, `@Size`, ...) |
| Entity ↔ DTO mapping | MapStruct 1.6.3 |
| Boilerplate reduction | Lombok |
| Build tool | Maven (wrapper included, no install needed) |

---

## Table of contents

1. [Project structure](#1-project-structure)
2. [Prerequisites](#2-prerequisites)
3. [Clone the project](#3-clone-the-project)
4. [Set up the database](#4-set-up-the-database)
5. [Configure database credentials](#5-configure-database-credentials)
6. [Build the project](#6-build-the-project)
7. [Run the application](#7-run-the-application)
8. [Open in an IDE (Eclipse / STS / IntelliJ)](#8-open-in-an-ide)
9. [API reference](#9-api-reference)
10. [Sample requests](#10-sample-requests)
11. [Error responses](#11-error-responses)
12. [Troubleshooting](#12-troubleshooting)

---

## 1. Project structure

```
ecommerce-service/
├── pom.xml                         # Maven dependencies and build config
├── mvnw, mvnw.cmd, .mvn/           # Maven wrapper (use instead of installing Maven)
└── src/main/
    ├── java/com/vc/ecom2/
    │   ├── Ecommerce02Application.java   # Main class – starts the app
    │   ├── constants/    OrderStatus.java                      # PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED
    │   ├── model/        Customer.java, Order.java             # JPA entities (database tables)
    │   ├── dto/          CustomerDto.java, OrderDto.java       # Request/response objects with validation rules
    │   ├── mapper/       CustomerMapper.java, OrderMapper.java # MapStruct: entity <-> DTO
    │   ├── repository/   CustomerRepository.java, OrderRepository.java  # Spring Data JPA
    │   ├── service/      CustomerService.java, OrderService.java        # Service interfaces
    │   │   └── impl/     CustomerServiceImpl.java, OrderServiceImpl.java # Business logic
    │   ├── controller/   CustomerController.java, OrderController.java  # REST endpoints
    │   └── exception/    GlobalExceptionHandler.java, ...      # JSON error responses
    └── resources/
        └── application.properties   # DB connection and JPA settings
```

**Data model**

- A `Customer` has many `Order`s (one-to-many).
- Each `Order` belongs to one `Customer` (`customer_id` foreign key).
- `email` and `phoneNumber` are unique per customer.
- Tables are created in the PostgreSQL schema **`cust-order`** of the database **`ecom`**.

---

## 2. Prerequisites

Install these before you start:

| Tool | Version | Check with |
|---|---|---|
| Git | any recent | `git --version` |
| JDK | **21** | `java -version` |
| PostgreSQL | 14 or newer | `psql --version` |
| IDE (optional) | Eclipse / Spring Tool Suite / IntelliJ IDEA | – |
| API client (optional) | Postman, or `curl` | – |

> Maven does **not** need to be installed. The project ships with the Maven wrapper (`mvnw` / `mvnw.cmd`), which downloads the correct Maven version on first use.

**Download links**

- Git: https://git-scm.com/downloads
- JDK 21: https://adoptium.net/ (Eclipse Temurin)
- PostgreSQL: https://www.postgresql.org/download/ (remember the password you set for the `postgres` user during installation)

Make sure `JAVA_HOME` points to your JDK 21 folder, and that `java` and `psql` work from a terminal. On Windows, you may need to add PostgreSQL's `bin` folder (for example `C:\Program Files\PostgreSQL\17\bin`) to your `PATH`.

---

## 3. Clone the project

```bash
git clone https://github.com/visitraj-sekar/ecommerce-service.git
cd ecommerce-service
```

---

## 4. Set up the database

The application expects:

| Setting | Value |
|---|---|
| Host / port | `localhost:5432` |
| Database | `ecom` |
| Schema | `cust-order` |

Hibernate creates the **tables** automatically on startup (`spring.jpa.hibernate.ddl-auto=update`), but it does **not** create the database or the schema. Create them once:

**Step 1 – open the PostgreSQL shell**

```bash
psql -U postgres
```

Enter the password for the `postgres` user when prompted.

**Step 2 – run these commands inside `psql`**

```sql
CREATE DATABASE ecom;
\c ecom
CREATE SCHEMA "cust-order";
\q
```

> The double quotes around `"cust-order"` are required because the name contains a hyphen.

**Prefer a GUI?** In **pgAdmin**: right-click *Databases → Create → Database…* and name it `ecom`. Then expand `ecom`, right-click *Schemas → Create → Schema…* and name it `cust-order`.

---

## 5. Configure database credentials

The connection settings are in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/ecom
spring.datasource.username=postgres
spring.datasource.password=<password>
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.default_schema=cust-order
```

Use your **own** PostgreSQL username and password. The recommended way is environment variables. Spring Boot reads them automatically and they override `application.properties`, so you don't have to edit (or accidentally commit) the file.

**Windows – Command Prompt**

```bat
set SPRING_DATASOURCE_USERNAME=postgres
set SPRING_DATASOURCE_PASSWORD=your_password
```

**Windows – PowerShell**

```powershell
$env:SPRING_DATASOURCE_USERNAME="postgres"
$env:SPRING_DATASOURCE_PASSWORD="your_password"
```

**macOS / Linux**

```bash
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=your_password
```

> These variables only last for the current terminal window. Run the app (step 7) from the **same** window.
> If your PostgreSQL runs on a different host or port, also set `SPRING_DATASOURCE_URL`, e.g. `jdbc:postgresql://localhost:5433/ecom`.

---

## 6. Build the project

From the project folder (`ecommerce-service`):

**Windows**

```bash
mvnw.cmd clean install
```

**macOS / Linux**

```bash
chmod +x mvnw
./mvnw clean install
```

This downloads all dependencies, generates the MapStruct mapper implementations, compiles the code and runs the tests.

> The tests start the full application, so they need the database from step 4 and the credentials from step 5. To build without running tests, add `-DskipTests`:
> `mvnw.cmd clean install -DskipTests` (Windows) or `./mvnw clean install -DskipTests` (macOS / Linux).

---

## 7. Run the application

**Option A – with Maven (from the same terminal as step 5)**

```bash
# Windows
mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

**Option B – run the built JAR**

```bash
java -jar target/vc-ecom-1-0.0.1-SNAPSHOT.jar
```

When you see a line like `Started Ecommerce02Application in ... seconds`, the API is running at:

```
http://localhost:8080
```

Check the database: the tables `customers` and `orders` now exist in the `cust-order` schema.

To stop the application, press `Ctrl + C` in the terminal.

---

## 8. Open in an IDE

### Eclipse / Spring Tool Suite (STS)

1. **Install Lombok into the IDE** (one time only; without it, the IDE shows errors such as *"Unknown property ... in result type OrderDto"* in the mappers):
   - After step 6, Lombok's JAR is in your local Maven repository:
     `~/.m2/repository/org/projectlombok/lombok/<version>/lombok-<version>.jar`
     (on Windows: `C:\Users\<you>\.m2\repository\org\projectlombok\lombok\<version>\`)
   - Run it: `java -jar lombok-<version>.jar`
   - In the installer, select your Eclipse/STS installation, click **Install / Update**, and **restart the IDE**.
2. **File → Import → Maven → Existing Maven Projects** → browse to the `ecommerce-service` folder → **Finish**.
3. Right-click the project → **Maven → Update Project…** → tick **Force Update of Snapshots/Releases** → **OK**.
4. **Project → Clean…** → select the project → **Clean**.
5. Set the DB password: **Run → Run Configurations… → Spring Boot App** (or Java Application) → **Environment** tab → add `SPRING_DATASOURCE_PASSWORD` = `your_password`.
6. Right-click `Ecommerce02Application.java` → **Run As → Spring Boot App**.

### IntelliJ IDEA

1. **File → Open** → select the `ecommerce-service` folder (open it as a Maven project).
2. Lombok support is built in. When asked, click **Enable annotation processing** (or turn it on in *Settings → Build, Execution, Deployment → Compiler → Annotation Processors*).
3. In the Maven tool window, click **Reload All Maven Projects**.
4. Set the DB password: **Run → Edit Configurations…** → select `Ecommerce02Application` → **Environment variables** → `SPRING_DATASOURCE_PASSWORD=your_password`.
5. Run `Ecommerce02Application`.

---

## 9. API reference

Base URL: `http://localhost:8080`

### Customers

| Method | Endpoint | Description | Success status |
|---|---|---|---|
| POST | `/api/customers` | Create a customer (optionally with orders) | 201 Created |
| GET | `/api/customers` | List all customers | 200 OK |
| GET | `/api/customers/{id}` | Get one customer with their orders | 200 OK |
| GET | `/api/customers/{id}/orders` | Get all orders of a customer | 200 OK |
| PUT | `/api/customers/{id}` | Update a customer | 200 OK |
| DELETE | `/api/customers/{id}` | Delete a customer **and their orders** | 204 No Content |

### Orders

| Method | Endpoint | Description | Success status |
|---|---|---|---|
| POST | `/api/orders` | Create an order | 201 Created |
| GET | `/api/orders` | List all orders | 200 OK |
| GET | `/api/orders?status=PENDING` | List orders with a given status | 200 OK |
| GET | `/api/orders/{id}` | Get one order | 200 OK |
| PUT | `/api/orders/{id}` | Update an order's description and status | 200 OK |
| DELETE | `/api/orders/{id}` | Delete an order | 204 No Content |

### Field rules

**Customer**

| Field | Required | Rules |
|---|---|---|
| `customerId` | – | Read-only, generated by the database |
| `customerName` | Yes | 2–100 characters |
| `email` | Yes | Valid email, max 150 characters, must be unique |
| `phoneNumber` | Yes | 10-digit number from `6000000000` to `9999999999` (send as a number, not a string), must be unique |
| `active` | No | `true` / `false`, defaults to `true` |
| `orders` | No | List of orders to create together with the customer |

**Order**

| Field | Required | Rules |
|---|---|---|
| `orderId` | – | Read-only, generated by the database |
| `orderDescription` | Yes | Max 255 characters |
| `orderStatus` | No | `PENDING`, `CONFIRMED`, `SHIPPED`, `DELIVERED` or `CANCELLED`; defaults to `PENDING` |
| `orderDate` | – | Read-only, set automatically when the order is created (format `dd-MM-yyyy HH:mm:ss`) |
| `customer` | Yes, for `/api/orders` | The customer placing the order. Leave it out for orders inside a customer request |

**How an order finds its customer:** `POST /api/orders` matches the customer by **email**. If a customer with that email exists, the order is added to them; otherwise a new customer is created first.

---

## 10. Sample requests

### Create a customer with orders

`POST /api/customers`

```json
{
  "customerName": "Rahul Sharma",
  "email": "rahul.sharma@example.com",
  "phoneNumber": 9876543210,
  "active": true,
  "orders": [
    {
      "orderDescription": "Samsung Galaxy S25 - 256GB, Black"
    },
    {
      "orderDescription": "boAt Airdopes 141 Wireless Earbuds",
      "orderStatus": "CONFIRMED"
    }
  ]
}
```

Response – `201 Created`:

```json
{
  "customerId": 1,
  "customerName": "Rahul Sharma",
  "email": "rahul.sharma@example.com",
  "phoneNumber": 9876543210,
  "active": true,
  "orders": [
    {
      "orderId": 1,
      "orderDescription": "Samsung Galaxy S25 - 256GB, Black",
      "orderStatus": "PENDING",
      "orderDate": "27-11-2026 10:30:15"
    },
    {
      "orderId": 2,
      "orderDescription": "boAt Airdopes 141 Wireless Earbuds",
      "orderStatus": "CONFIRMED",
      "orderDate": "27-11-2026 10:30:15"
    }
  ]
}
```

### Create an order for a customer

`POST /api/orders`

```json
{
  "orderDescription": "Dell Inspiron 15 Laptop",
  "orderStatus": "PENDING",
  "customer": {
    "customerName": "Rahul Sharma",
    "email": "rahul.sharma@example.com",
    "phoneNumber": 9876543210
  }
}
```

### Update an order's status

`PUT /api/orders/1`

```json
{
  "orderDescription": "Samsung Galaxy S25 - 256GB, Black",
  "orderStatus": "SHIPPED",
  "customer": {
    "customerName": "Rahul Sharma",
    "email": "rahul.sharma@example.com",
    "phoneNumber": 9876543210
  }
}
```

> Updating an order only changes `orderDescription` and `orderStatus`. The `customer` block is required by validation but is not changed.

### Using curl

**macOS / Linux / Git Bash**

```bash
# Create a customer
curl -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{"customerName":"Rahul Sharma","email":"rahul.sharma@example.com","phoneNumber":9876543210,"orders":[{"orderDescription":"Samsung Galaxy S25"}]}'

# List customers
curl http://localhost:8080/api/customers

# Get pending orders
curl "http://localhost:8080/api/orders?status=PENDING"

# Delete an order
curl -X DELETE http://localhost:8080/api/orders/1
```

**Windows PowerShell**

```powershell
# Create a customer
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/customers -ContentType "application/json" -Body '{"customerName":"Rahul Sharma","email":"rahul.sharma@example.com","phoneNumber":9876543210,"orders":[{"orderDescription":"Samsung Galaxy S25"}]}'

# List customers
Invoke-RestMethod http://localhost:8080/api/customers

# Get pending orders
Invoke-RestMethod "http://localhost:8080/api/orders?status=PENDING"

# Delete an order
Invoke-RestMethod -Method Delete -Uri http://localhost:8080/api/orders/1
```

### Using Postman

1. Create a new request, choose the method (e.g. **POST**) and enter the URL (e.g. `http://localhost:8080/api/customers`).
2. Open **Body → raw**, select **JSON**, and paste one of the JSON samples above.
3. Click **Send**.

---

## 11. Error responses

Every error is returned as JSON in the same format.

**Validation error – `400 Bad Request`**

```json
{
  "timestamp": "27-11-2026 10:35:02",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "fieldErrors": {
    "email": "Email must be a valid email address",
    "phoneNumber": "Phone number must be a valid 10-digit mobile number"
  }
}
```

| Status | When |
|---|---|
| 400 Bad Request | A field breaks a validation rule (see the field rules above) |
| 404 Not Found | No customer or order exists with the given id |
| 409 Conflict | Email or phone number is already used by another customer, or a database constraint failed (e.g. an order inside a customer request has no `orderDescription`) |

---

## 12. Troubleshooting

| Problem | Fix |
|---|---|
| `'java' is not recognized` / `java: command not found` | Install JDK 21 and add it to `PATH`; set `JAVA_HOME`. |
| `release version 21 not supported` | Your terminal is using an older JDK. Check `java -version` and point `JAVA_HOME` to JDK 21. |
| `'psql' is not recognized` | Add PostgreSQL's `bin` folder to `PATH`, or use pgAdmin instead. |
| `password authentication failed for user "postgres"` | Wrong DB credentials. Set `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD` (step 5) in the same terminal you run the app from. |
| `Connection to localhost:5432 refused` | PostgreSQL is not running, or uses another port. Start the PostgreSQL service, or set `SPRING_DATASOURCE_URL`. |
| `database "ecom" does not exist` | Run the SQL in step 4. |
| `schema "cust-order" does not exist` | Run `CREATE SCHEMA "cust-order";` while connected to `ecom` (step 4). |
| `Port 8080 was already in use` | Stop the other app using port 8080, or run on another port: `mvnw.cmd spring-boot:run -Dspring-boot.run.arguments=--server.port=8081` |
| IDE shows *"Unknown property ... in result type ..."* or missing getters/setters | Lombok is not installed in the IDE. Follow step 8, then **Maven → Update Project** and **Project → Clean**. |
| `./mvnw: Permission denied` (macOS / Linux) | Run `chmod +x mvnw`. |
| Build fails while running tests | The tests need the database. Complete steps 4–5, or build with `-DskipTests`. |
| `409 Conflict` when creating a customer | The email or phone number already exists. Use different values. |
