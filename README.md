# ShopFlow Backend (Spring Boot)

RESTful e-commerce backend built with **Java 21**, **Spring Boot**, **Spring Security (JWT)**, **Spring Data JPA**, and **PostgreSQL**.

## Tech Stack
- **Java 21** & **Spring Boot 4**
- **Spring Security** with stateless JWT authentication (`RBAC`: `USER`, `ADMIN`)
- **Spring Data JPA / Hibernate** + **PostgreSQL**
- **Springdoc OpenAPI (Swagger UI)** at `/swagger-ui.html`
- **Local Multipart File Storage** for product images & user avatars (`/uploads/**`)

## Setup & Running
1. Create a PostgreSQL database named `shopflow`.
2. Copy `src/main/resources/application.properties.example` to `src/main/resources/application.properties` and set the environment variables `DB_PASSWORD` and `JWT_SECRET` (a fresh Base64-encoded key of at least 32 random bytes). Override `DB_URL` and `DB_USERNAME` if needed. Keep the local properties file out of Git.
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
4. Access Swagger API documentation at `http://localhost:8080/swagger-ui.html`.

## Account setup and API changes

- To create an initial administrator, set both `ADMIN_EMAIL` and `ADMIN_PASSWORD` for the first startup. Use a unique password and remove both variables afterwards. Existing accounts are never promoted or reset. Change any previously seeded default password.
- Sign in again after upgrading. JWT subjects now contain the account ID.
- To change a password with `PUT /api/v1/users/me`, include `oldPassword` and `password`. The dedicated `PATCH /api/v1/users/me/password` endpoint takes `oldPassword` and `newPassword`.
- Pages start at zero. Page size and top product limit range from 1 to 100.
- Orders progress through PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED. Cancellation before shipping restores inventory and marks successful simulated payments REFUNDED. No money is transferred.
