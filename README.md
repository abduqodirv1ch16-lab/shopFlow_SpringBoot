# ShopFlow Backend (Spring Boot)

RESTful e-commerce backend built with **Java 21**, **Spring Boot**, **Spring Security (JWT)**, **Spring Data JPA**, and **PostgreSQL**.

## Tech Stack
- **Java 21** & **Spring Boot 4**
- **Spring Security** with stateless JWT authentication (`RBAC`: `USER`, `ADMIN`)
- **Spring Data JPA / Hibernate** + **PostgreSQL**
- **Springdoc OpenAPI (Swagger UI)** at `/swagger-ui.html`
- **Local Multipart File Storage** for product images & user avatars (`/uploads/**`)

## GitHub Codespaces

[Create a ShopFlow Codespace](https://codespaces.new/abduqodirv1ch16-lab/shopFlow_SpringBoot?ref=main)

1. Create a Codespace on `main`. The container installs Java 21 and PostgreSQL, initializes an empty database, and starts the API automatically. The first build downloads Maven dependencies.
2. In **Ports**, open the private URL for port **8080** and append `/swagger-ui/index.html`. The root URL has no page. Use `/v3/api-docs` for the OpenAPI JSON.
3. Register a user through Swagger. To bootstrap an administrator, set both Codespaces secrets described below before creating the environment.

Check startup with `tail -f logs/codespaces.log`. Retry with `bash .devcontainer/shopflow.sh start`. Run tests with `bash .devcontainer/shopflow.sh mvn test`.

This is a development environment. PostgreSQL and generated credentials live inside the container. They survive a stop and resume, but rebuilding or deleting the container can erase them. Keep port 8080 private. Stop the Codespace when finished.

## Local setup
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
