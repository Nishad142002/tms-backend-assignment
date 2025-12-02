# 🚛 Transport Management System (TMS) Backend Assignment

A robust, high-performance Spring Boot backend for managing logistics operations. This system orchestrates complex interactions between Transporters, Loads, and Bids while ensuring data integrity and concurrency control.

> **Assignment Submission for:** CargoPro - Software Development Internship

---

## 🛠️ Tech Stack
* **Language:** Java 17
* **Framework:** Spring Boot 3.x (Web, Data JPA, Validation)
* **Database:** PostgreSQL
* **Documentation:** Open API 3.0 (Swagger UI)
* **Build Tool:** Maven

---

## 📐 1. Database Schema Diagram
![TMS-Schema-Digram.png](TMS-Schema-Digram.png)
The database uses a normalized schema to handle strict capacity management and relationship integrity.

```mermaid
erDiagram
    LOAD ||--o{ BID : "receives"
    LOAD ||--o{ BOOKING : "has"
    TRANSPORTER ||--o{ TRANSPORTER_CAPACITY : "owns"
    TRANSPORTER ||--o{ BID : "places"
    TRANSPORTER ||--o{ BOOKING : "fulfills"
    BID ||--|| BOOKING : "becomes"

    LOAD {
        UUID loadId PK
        string status "POSTED/OPEN/BOOKED"
        int noOfTrucks
        long version "Optimistic Lock"
    }
    TRANSPORTER {
        UUID transporterId PK
        string name
        double rating
    }
    TRANSPORTER_CAPACITY {
        UUID id PK
        string truckType
        int totalCount
    }
    BID {
        UUID bidId PK
        double amount
        int trucksOffered
    }
```

## 📚 2. API Documentation

The API is fully documented using Swagger UI (OpenAPI 3.0).

**Live Documentation**

**Interactive Docs:** http://localhost:8080/swagger-ui/index.html
(Note: The application must be running locally via mvn spring-boot:run to view this)

### Key Endpoints Overview

| Method | Endpoint | Description | Key Logic Implemented |
| :--- | :--- | :--- | :--- |
| `POST` | `/transporter` | Register Company | - |
| `GET` | `/transporter/{id}` | Get Details | - |
| `PUT` | `/transporter/{id}/trucks` | Update Fleet | **Rule 1:** Updates normalized capacity table. |
| `POST` | `/load` | Create Load | **Rule 2:** Sets initial status to POSTED. |
| `GET` | `/load` | List Loads | Supports filtering by `shipperId` and `status`. |
| `GET` | `/load/{id}` | Get Load Details | - |
| `PATCH` | `/load/{id}/cancel` | Cancel Load | **Rule 2:** Cannot cancel if status is BOOKED. |
| `GET` | `/load/{id}/best-bids` | Get Smart Bids | **Rule 5:** Sorts by custom score algorithm. |
| `POST` | `/bid` | Place Bid | **Rule 1:** Validates `trucksOffered <= availableTrucks`. |
| `GET` | `/bid` | List Bids | Filter by `loadId`, `transporterId`, or `status`. |
| `GET` | `/bid/{id}` | Get Bid Details | - |
| `PATCH` | `/bid/{id}/reject` | Reject Bid | Sets status to REJECTED. |
| `POST` | `/booking` | Accept Bid | **Rule 3 & 4:** Handles Multi-truck allocation & Concurrency. |
| `GET` | `/booking/{id}` | Get Booking Details | - |
| `PATCH` | `/booking/{id}/cancel` | Cancel Booking | Restores trucks to transporter & updates load status. |

## ✅ 3. Test Coverage & Verification

The system logic has been verified using end-to-end integration scenarios via Postman.

Verified Scenario: "Multi-Truck Booking & Concurrency"

**1. Setup:** Registered "Happy Mover" with 5 VOLVO trucks.

**2. Action:** Posted a Load requiring 3 VOLVO trucks.

**3. Execution:** Transporter submitted a bid -> Shipper accepted the bid.

**4. Result:**

    Load Status transitioned to BOOKED.

    Transporter Capacity correctly reduced to 2.

    Optimistic Locking (@Version) active to prevent double-booking.

**Test Run Evidence:**
![Test-Coverage-Screenshot.png](Test-Coverage-Screenshot.png)


## 🚀 4. Setup & Execution Guide

**Prerequisites :** 

    Java 17+

    PostgreSQL (Running on port 5432)

    Maven

**Step 1: Database Setup**

Create a database named tms_db in your PostgreSQL instance.
(The application will automatically create the necessary tables on first run).

**Step 2: Configure Credentials**

Open src/main/resources/application.properties and update your DB username/password:

    spring.datasource.username=postgres
    spring.datasource.password=your_password


**Step 3: Run the Application**

    mvn spring-boot:run


## 💡 5. Technical Design Decisions

* **Why Normalized Capacity Table?**

Instead of storing availableTrucks as a JSON blob, I created a dedicated TransporterCapacity entity.

**Benefit:** Allows for row-level locking and efficient SQL updates (count = count - ?) to prevent race conditions during high-traffic booking.

* **Why Optimistic Locking?**

To satisfy Rule 4 (Concurrent Booking Prevention), I added a @Version column to the Load entity.

**Benefit:** If two transporters try to book the last truck at the exact same millisecond, one transaction commits, and the other throws ObjectOptimisticLockingFailureException, which is handled globally to return a clean `409 Conflict