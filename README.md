# Bookstore

A simple online bookstore built with Spring Boot and React.

## Tech stack

- Java 21, Spring Boot, Spring Data JPA, Spring Security
- MySQL 8
- React 19, Vite, React Router
- Maven

## Prerequisites

- Java 21
- Maven
- Node.js and npm
- MySQL 8

## Run the backend

Create a MySQL database:

```sql
CREATE DATABASE bookstore_kata;
```

Set the database environment variables before starting the application:

- `DB_URL` — for example, `jdbc:mysql://localhost:3306/bookstore`
- `DB_USER_NAME` — your MySQL username
- `DB_PASSWORD` — your MySQL password

From the backend project directory, run:

```bash
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run` (or `mvn spring-boot:run` if Maven is installed).

The backend runs at `http://localhost:8080`. API documentation is available at `http://localhost:8080/swagger-ui/index.html`.

## Run the frontend

From the frontend project directory:

```bash
npm install
npm run dev
```

Open `http://localhost:5173`.

The Vite development server proxies `/api` requests to the backend at `http://localhost:8080`.

## Notes

- Users need to register and log in to use the cart and place orders.
- Authentication uses a server-side session (`JSESSIONID`).
- Prices are handled in EUR.
- Stripe and PayPal payment provider flows are represented, but external payment gateway integration is not included. Strategy pattern based extension points are present for easy integration with any payment provider in future.
- Add books to the database before using the catalogue.
