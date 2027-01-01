# 🎟️ High-Concurrency Ticket Booking System

A production-grade backend REST API built with **Java, Spring Boot, Spring Security (JWT), and PostgreSQL**, engineered to eliminate double-bookings during flash-sale traffic and guarantee safe, idempotent payment processing.

---

## 🏗️ System Architecture

```mermaid
flowchart LR
    Client[Client / Swagger UI] -->|Bearer JWT| Security[Spring Security Filter]
    Security --> Controllers[REST Controllers]
    Controllers --> BookingSvc[Booking Service<br/>DB Row Locking]
    Controllers --> PaymentSvc[Payment Service<br/>Idempotency Guard]
    BookingSvc --> DB[(PostgreSQL)]
    PaymentSvc --> DB
    ExpiryJob[BookingExpiryJob<br/>Scheduled Cleanup] -->|Releases Expired Locks| DB
```

---

## 🚀 Key Engineering Highlights

* **Zero Double-Bookings Under High Concurrency (`BookingConcurrencyTest`):**
  * Implemented database-level locking on seat reservations so concurrent requests for the same seat are safely serialized.
  * **Verified Benchmark:** Simulated **500 concurrent threads** attempting to book Seat `S1` simultaneously—resulting in **1 confirmed booking, 499 safe rejections, and 0 race conditions**.
* **Idempotent Payment Processing (`PaymentIdempotencyTest`):**
  * Enforced idempotency key validation in `PaymentController` so duplicate payment requests caused by double-clicks or network retries never charge a user twice.
* **Automated Seat Lock Expiry (`BookingExpiryJob`):**
  * Built a background scheduled job that automatically releases unpaid seat locks after timeout so inventory is never permanently stranded.
* **Stateless JWT Authentication & Role-Based Access (`AuthController`):**
  * Secured APIs using Spring Security and JWT bearer tokens with clean DTO validation and global exception handling.

---

## 🧩 API Modules

| Controller | Responsibilities |
| :--- | :--- |
| **`AuthController` / `UserController`** | User registration, login, and JWT token generation |
| **`MovieController` / `ShowController`** | Movie catalog and showtime scheduling |
| **`SeatController` / `BookingController`** | Real-time seat availability, atomic seat locking, and ticket confirmation |
| **`PaymentController`** | Idempotent payment processing and transaction verification |

---

## 🛠️ Tech Stack

* **Language & Framework:** Java 21+, Spring Boot 4, Spring Security, Spring Data JPA
* **Database:** PostgreSQL
* **Documentation & Testing:** OpenAPI 3 / Swagger UI, JUnit 5, `ExecutorService` Multi-Threaded Stress Testing

---

## ⚙️ How to Run Locally

1. **Clone the repository:**
   ```bash
   git clone https://github.com/sohailkhanam7860-eng/ticket-booking-system.git
   cd ticket-booking-system
   ```
2. **Set up PostgreSQL:**
   Create a PostgreSQL database named `ticket_booking` running on `localhost:5432` and configure your environment variables (`DB_PASSWORD`, `JWT_SECRET`).
3. **Run the application:**
   ```bash
   ./mvnw spring-boot:run
   ```
4. **Run the Concurrency & Idempotency Test Suite:**
   ```bash
   ./mvnw test
   ```
5. **Explore Interactive API Docs:**
   Open `http://localhost:8080/swagger-ui/index.html` in your browser.
