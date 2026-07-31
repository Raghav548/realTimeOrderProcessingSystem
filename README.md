# Video Demo link
https://drive.google.com/file/d/1645RXG7pRQOU7QFi1gHsz6TGtXBm64xc/view?usp=sharing

# Real-Time Order Notification System

A Spring Boot application that pushes real-time updates to connected clients whenever the `orders` table changes. Instead of clients continuously polling for updates, PostgreSQL `LISTEN/NOTIFY` and WebSockets are used to deliver database changes instantly.

---

## Tech Stack

- Java 24
- Spring Boot
- PostgreSQL
- Spring WebSocket (STOMP + SockJS)
- Maven

---

## Architecture

```
                INSERT / UPDATE / DELETE
                           │
                           ▼
                 PostgreSQL Trigger
                           │
                  NOTIFY order_changes
                           │
                           ▼
          PostgreSQL LISTEN (Spring Boot)
                           │
                           ▼
                 WebSocket Publisher
                           │
                           ▼
                  Connected Web Clients
```

---

## Approach

1. A PostgreSQL trigger is attached to the `orders` table.
2. Whenever a row is inserted, updated, or deleted, the trigger sends a notification using `pg_notify`.
3. Spring Boot maintains a dedicated PostgreSQL connection that continuously listens on the `order_changes` channel.
4. On receiving a notification, it is immediately published to all connected WebSocket clients.
5. Clients receive updates in real time without polling.

---

## Why This Approach?

- **Event-driven:** Updates are pushed only when data changes.
- **No Client Polling:** Eliminates unnecessary API requests.
- **Lightweight:** PostgreSQL's built-in `LISTEN/NOTIFY` avoids introducing external messaging systems like Kafka or RabbitMQ for this use case.
- **Simple & Scalable:** Suitable for small to medium real-time applications while keeping the architecture clean.

---

## Project Structure

```
src
├── config
│   └── WebSocketConfig
├── controller
├── dto
├── entity
├── listener
├── repository
├── websocket
└── resources
    └── db
        └── trigger.sql
```

---

## Setup

### 1. Clone the project

```bash
git clone <repository-url>
cd realTimeNotification
```

### 2. Create PostgreSQL Database

```sql
CREATE DATABASE realtime_notification;
```

### 3. Configure Database

Update `application.properties`

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/realtime_notification
spring.datasource.username=postgres
spring.datasource.password=your_password
```

### 4. Create the Database Trigger

Open a terminal and connect to PostgreSQL:

```bash
psql -U postgres -d realtime_notification
```

Run the following command to execute the trigger script:

```sql
\i src/main/resources/db/trigger.sql
```

If the file path doesn't work (because you're running `psql` from a different directory), provide the absolute path instead:

```sql
\i C:/path/to/project/src/main/resources/db/trigger.sql
```

After execution, you should see messages indicating that the function and trigger were created successfully.
### 5. Run the Application

```bash
mvn spring-boot:run
```

The application starts on:

```
http://localhost:8085
```

---

## Testing

Open the application in your browser:

```
http://localhost:8085
```

Click **Connect** to establish the WebSocket connection. Any changes to the `orders` table will now be displayed in real time.

---

### Option 1 - Test Using REST APIs

You can use Postman, cURL, or any REST client.

#### 1. Create Order

```http
POST /api/orders
```

Request Body:

```json
{
  "customerName": "John",
  "productName": "Laptop",
  "status": "PENDING"
}
```

---

#### 2. Update Order

```http
PUT /api/orders/{id}
```

Example:

```http
PUT /api/orders/1
```

Request Body:

```json
{
  "customerName": "John",
  "productName": "Laptop",
  "status": "SHIPPED"
}
```

---

#### 3. Delete Order

```http
DELETE /api/orders/{id}
```

Example:

```http
DELETE /api/orders/1
```

---

### Option 2 - Test Using PostgreSQL
Open a terminal and connect to PostgreSQL:

```bash
psql -U postgres -d realtime_notification
```

#### Insert

```sql
INSERT INTO orders(customer_name, product_name, status, updated_at)
VALUES ('John', 'Laptop', 'PENDING', NOW());
```

#### Update

```sql
UPDATE orders
SET status = 'SHIPPED',
    updated_at = NOW()
WHERE id = 1;
```

#### Delete

```sql
DELETE FROM orders
WHERE id = 1;
```

---

Any change made through either the REST APIs or directly in PostgreSQL will be pushed instantly to all connected WebSocket clients without requiring a page refresh.
---

## WebSocket Endpoint

```
ws://localhost:8085/ws
```

Subscription Topic:

```
/topic/orders
```

---

## Sample Notification

```json
{
  "operation": "UPDATE",
  "order": {
    "id": 1,
    "customerName": "John",
    "productName": "Laptop",
    "status": "SHIPPED",
    "updatedAt": "2026-07-24T17:15:30"
  }
}
```

---

## Future Improvements

- Automatic trigger creation using Flyway/Liquibase.
- Authentication for WebSocket connections.
- Horizontal scaling using Redis/Kafka for multiple application instances.
- Automatic reconnect for database listener.
