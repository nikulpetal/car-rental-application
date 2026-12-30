# Car Rental Application

Task ID: JV-BN-002 | Student Code: DAS-BN-002 | Data Alcott Systems
Internship blog: https://www.freeinternships.in/blog/

Java 17, Spring Boot 3.3, Spring Data JPA, Spring Security, Thymeleaf, Bootstrap 5, MySQL 8.

## Setup
1. Install JDK 17, Maven (or use IntelliJ's bundled Maven) and MySQL 8.
2. In MySQL Workbench, logged in as root (choose your own password):
```sql
CREATE DATABASE carrental_db CHARACTER SET utf8mb4;
CREATE USER IF NOT EXISTS 'Nikul_user'@'localhost' IDENTIFIED BY 'your_password_here';
GRANT ALL PRIVILEGES ON carrental_db.* TO 'Nikul_user'@'localhost';
```
3. In the project root (next to pom.xml) create `application-local.properties`:
```
spring.datasource.password=your_password_here
```
This file is in .gitignore. You can instead set the `DB_PASSWORD` environment variable.
4. Run `mvn spring-boot:run`, or run `CarrentalApplication` in IntelliJ.
5. Open http://localhost:8081

Tables, the admin user and sample vehicles are created on startup. `database.sql` is optional.

## Default login
| Role | Username | Password |
|---|---|---|
| Admin | admin | Admin@123 |

Demo only. Set `ADMIN_PASSWORD` before the first run to change it. Customers use Register.

## Notes
- Payments are simulated. No real Razorpay or Stripe call is made.
- Total = days (minimum 1) x price per day + security deposit.
- Deleting a vehicle retires it, so booking history is kept.
