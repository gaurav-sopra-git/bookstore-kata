# Online Bookstore

A small online bookstore with a React frontend and a Spring Boot backend.

Users can browse and search for books, create an account, manage their cart, and place orders.

## Project layout

- `bookstore-backend/` – Spring Boot backend.
- `bookstore-frontend/` – React frontend built with Vite.

## Tech stack

**Backend:** Java 21, Spring Boot, Spring Security, Spring Data JPA, MySQL, MapStruct and Lombok.  
**Frontend:** React, React Router and Vite.

## Requirements

- Java 21
- Maven
- MySQL 8
- Node.js and npm

## Running the application

### 1. Set up the database

Create the database in MySQL:

```sql
CREATE DATABASE bookstore_kata;
```

The backend reads its connection details from environment variables:

| Variable       | Example                                 |
| -------------- | --------------------------------------- |
| `DB_URL`       | `jdbc:mysql://localhost:3306/bookstore` |
| `DB_USER_NAME` | `root`                                  |
| `DB_PASSWORD`  | Your MySQL password                     |

For PowerShell, you can set them like this:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/bookstore"
$env:DB_USER_NAME="root"
$env:DB_PASSWORD="your_password"
```

### 2. Start the backend

  From the `bookstore-backend` directory, run:

```bash
mvn spring-boot:run
```

The backend starts at `http://localhost:8080`.

To run the backend tests:

```bash
mvn test
```

Hibernate creates or updates the tables when the application starts. There is no book seed data included, so add books and their EUR prices to the database before trying the catalogue.

### 3. Start the frontend

Open another terminal, go to the `bookstore-frontend` directory and run:

```bash
npm install
npm run dev
```

Open `http://localhost:5173` in your browser. The Vite development server forwards `/api` requests to the backend at `http://localhost:8080`, so keep the backend running as well.

## How a request moves through the application

The frontend makes requests through the shared API client. The backend handles them in the controller and service layers, then uses repositories to access MySQL.

```text
  Browser
     |
     v
  React pages and components (fe)
     |
     v
  API functions: src/api/endpoints.js
     |
     v
  Shared API client: src/api/client.js
     |
     |  /api requests (Vite proxy)
     v
  Spring Boot controllers (be)
     |
     v
  Services
     |-------------------- OrderService -> PaymentService
     |                                         |
     |                                         v
     |                                  PaymentStrategy
     |                                  (Stripe / PayPal)
     v
  Repositories
     |
     v
  MySQL

  The response follows the same path back to the frontend.
```

## Main API endpoints

| Method   | Endpoint                                 | What it does                 |
| -------- | ---------------------------------------- | ---------------------------- |
| `POST`   | `/api/auth/register`                     | Register a user              |
| `POST`   | `/api/auth/login`                        | Log in                       |
| `POST`   | `/api/auth/logout`                       | Log out                      |
| `GET`    | `/api/auth/me`                           | Get the logged-in user       |
| `GET`    | `/api/auth/csrf`                         | Get a CSRF token             |
| `GET`    | `/api/books`                             | Get books (paginated)        |
| `GET`    | `/api/books/search?searchTerm={term}`    | Search books                 |
| `GET`    | `/api/books/{id}`                        | Get book details             |
| `GET`    | `/api/cart`                              | Get the current cart         |
| `POST`   | `/api/cart/add?bookId={id}&quantity={n}` | Add a book to the cart       |
| `PATCH`  | `/api/cart/items/{bookId}?quantity={n}`  | Change an item quantity      |
| `DELETE` | `/api/cart/items/{bookId}`               | Remove an item from the cart |
| `POST`   | `/api/orders`                            | Place an order               |
| `GET`    | `/api/orders`                            | Get order history            |
| `GET`    | `/api/orders/{orderNumber}`              | Get order details            |

Book browsing, registration and login are public. Cart and order endpoints require an authenticated user.

## A few examples of SOLID in the code

The intention is to keep each part focused and make it easier to change one area without having to rewrite the rest of the application. Some examples from the backend:

- **Single Responsibility:** Controllers such as `BookController`, `CartController` and `OrderController` handle HTTP requests. Their corresponding service classes contain the application logic. Classes such as `BookMapper` and `OrderMapper` take care of mapping entities to DTOs. The `Cart` and `Order` entities also keep their own domain operations.
- **Open/Closed:** `PaymentServiceImpl` works with the `PaymentStrategy` interface. `StripePaymentStrategy` and `PaypalPaymentStrategy` provide the implementations. A new provider can be added with another strategy class and a `PaymentProvider` value, without adding provider-specific logic to `PaymentServiceImpl`.
- **Liskov Substitution:** Both payment strategy classes can be used through `PaymentStrategy`. `PaymentServiceImpl` does not need to know which concrete strategy it has selected.
- **Interface Segregation:** Services are split by area: `BookService`, `CartService`, `OrderService`, `AuthService` and `PaymentService`. Controllers only depend on the service they need.
- **Dependency Inversion:** Controllers depend on service interfaces, for example `BookController` uses `BookService` rather than `BookServiceImpl`. `OrderServiceImpl` uses `PaymentService`, and `PaymentServiceImpl` works with a list of `PaymentStrategy` implementations. Dependencies are supplied through constructors.

There is a similar separation on the frontend: pages and components handle the UI, `src/api/endpoints.js` groups the API calls, `src/api/client.js` handles the common request logic, and the contexts keep shared auth and cart state.

## Notes

- Login uses a server-side session (`JSESSIONID`).
- CSRF protection is enabled. The frontend gets a CSRF token and sends it with requests that change data.
- Users choose `STRIPE` or `PAYPAL` when placing an order. The strategy classes are in place, but the external payment APIs are not integrated yet; both currently return a pending result.
- The application currently uses EUR for book prices and orders.
- API documentation is available at `http://localhost:8080/swagger-ui/index.html`.
