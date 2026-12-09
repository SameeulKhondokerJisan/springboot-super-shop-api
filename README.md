# Retail Super Shop REST API

[![CI](https://github.com/SameeulKhondokerJisan/springboot-super-shop-api/actions/workflows/ci.yml/badge.svg)](https://github.com/SameeulKhondokerJisan/springboot-super-shop-api/actions/workflows/ci.yml)

A Spring Boot REST API for a retail shop: products with stock, customers, and orders that take units out of stock. An order checks the quantity, the product, the customer and the stock, then updates the stock and records the sale in one database transaction.

## Features

- Products with a price and a stock level, and customers
- Orders that reduce stock and store the total price (`BigDecimal`, two decimal places)
- Input checks: prices must have at most two decimal places, text fields have length limits, and an `id` sent when creating a product or customer is ignored, so it cannot overwrite an existing record
- Input checks: quantity must be at least 1 (400), an unknown product or customer returns 404, ordering more than the stock returns 409, and invalid product fields return 400 with the field errors. Errors use the RFC 9457 problem format.
- OpenAPI description and Swagger UI
- API tests with MockMvc against an in-memory H2 database, run by GitHub Actions on every push and pull request

## Tech stack

Java 17, Spring Boot 4.2 (Web MVC, Data JPA, Validation), MySQL, Lombok, springdoc-openapi, Maven; H2 and JUnit 5 for tests.

## API

| Method | Path | What it does |
|---|---|---|
| POST | `/shop/product` | Add a product: `{"name": "Rice 1kg", "price": 2.50, "stock": 100}` |
| POST | `/shop/customer` | Add a customer: `{"name": "Karim", "phone": "01700000000"}` |
| POST | `/shop/order?productId=1&customerId=1&qty=3` | Create an order |
| GET | `/shop/products` | List products |
| GET | `/shop/customers` | List customers |
| GET | `/shop/orders` | List orders |

## Run it

1. Start MySQL and create the database:

   ```sql
   CREATE DATABASE supershop;
   ```

2. Set the database credentials, which `application.yaml` reads from the environment:

   ```bash
   export DB_USERNAME=root
   export DB_PASSWORD=your_mysql_password
   ```

3. Start the API (the Maven wrapper downloads Maven if needed):

   ```bash
   cd advanced-retail-super-shop
   ./mvnw spring-boot:run
   ```

The API runs at `http://localhost:8080`. Swagger UI is at `http://localhost:8080/swagger-ui.html`.

## Tests

```bash
cd advanced-retail-super-shop
./mvnw verify
```

The tests use an in-memory H2 database, so they need no MySQL server. They cover stock and totals after an order, orders larger than the stock, zero and negative quantities, unknown products and customers, invalid product fields, prices with more than two decimals, and create requests that carry an existing id.

## Project structure

```text
advanced-retail-super-shop/src/main/java/com/supershop/
  controller/   REST endpoints
  service/      order rules and stock updates
  repository/   Spring Data JPA repositories
  entity/       Product, Customer, OrderSale
  exception/    domain exceptions
  config/       GlobalExceptionHandler (problem responses)
```

## Limitations

- No authentication or authorization.
- One product per order; there is no cart or order lines.
- Hibernate creates the schema (`ddl-auto=update`); there are no database migrations.

## License

MIT. See [LICENSE](LICENSE).
