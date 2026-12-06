# Gym Management System

![Java CI/CD with Docker](https://github.com/Achraf-Tata/Gym-Management-System/actions/workflows/ci-cd.yml/badge.svg)

A layered **Gym Management System** built with **Java 17**, **JavaFX 17**, **Spring Boot 3.2**, **MySQL**, **JasperReports**, and **Docker**. It provides both a desktop administrative interface and a RESTful web API backed by a shared service, domain, and repository layer.

---

## Key Features

- **Admin Authentication & Account Management:** Sign up, log in, view profile, change password, delete account, and recover forgotten passwords via email OTP verification with BCrypt password hashing.
- **Dashboard Analytics:** Live overview of active coaches, paid members, total revenue, and an income history chart grouped by start date.
- **Member Management:** Full CRUD with live table search, photo upload, automatic duration-based pricing, membership lifecycle tracking (`Active`, `Pending payment`, `Expired`, `Upcoming`), form draft recovery (**Revert Edits**), and operation history (**Undo Last Change**).
- **Membership Plans, Add-ons & Bundles:** Supports `StandardPlan`, `AnnualPlan`, promotional offers, `PlanBundle`, and optional add-ons (`Personal Trainer`, `Locker`, `Nutrition Plan`).
- **Coach Management:** Full CRUD with search, status badges, photo preview, and undo support for deletions.
- **Billing & Payments:** Supports multiple payment methods (`CASH`, `CARD`, `ONLINE` via gateway adapter) and discount strategies (`NONE`, `STUDENT`, `ANNUAL_PREPAY`, `VIP`), automatically marks members as `Paid`, dispatches email confirmations, and generates receipts.
- **Multi-Format Reports:** Generates Coach Directory, Member Directory, and Payment Receipt reports in **PDF**, **CSV**, **Excel (`.xlsx`)**, and **HTML** using Slate & Emerald JasperReports templates.
- **REST API & CI/CD:** Exposes all core workflows over HTTP/JSON, runs with MySQL via Docker Compose, and is automatically tested and containerized on GitHub Actions.

---

## Screenshots

### Login Screen
![Login Screen](Docs/screenshots/login.png)

### Dashboard
![Dashboard](Docs/screenshots/dashboard.png)

### Members Management (with Plan Add-ons, Lifecycle Status & Revert Edits)
![Members Management](Docs/screenshots/members.png)

### Coaches Management
![Coaches Management](Docs/screenshots/coaches.png)

### Payments & Billing
![Payments and Billing](Docs/screenshots/payment.png)

### Settings
![Settings](Docs/screenshots/settings.png)

### Report Templates (PDF / HTML / Excel / CSV)
![Report Templates](Docs/screenshots/reports-preview.jpg)

---

## Architecture & Design Patterns

The application separates presentation (JavaFX controllers and Spring Boot REST controllers) from business logic (`gym3.service`), domain models (`gym3.model`), validation (`gym3.validator`), external integrations (`gym3.adapter`), and persistence (`gym3.repository`).

| Category | Pattern / Principle | Implementation in Codebase |
| --- | --- | --- |
| **Creational** | Singleton | `DatabaseConnectionManager` |
| **Creational** | Factory Method | `NotificationFactory`, `ReportFactory`, `PaymentProcessorFactory`, `DiscountStrategyFactory` |
| **Creational** | Abstract Factory | `DAOFactory`, `MySQLDAOFactory`, `H2DAOFactory` |
| **Creational** | Builder | `Member.Builder`, `Coach.Builder`, `Receipt.Builder` |
| **Creational** | Prototype | `MembershipPlan.copy()`, `StandardPlan`, `AnnualPlan`, `PlanRegistry` |
| **Structural** | Adapter | `JavaMailNotificationAdapter`, `PaymentGatewayAdapter` (`ExternalPaymentGateway`) |
| **Structural** | Decorator | `MembershipPlanDecorator`, `TrainerSessionDecorator`, `LockerDecorator`, `NutritionPlanDecorator` |
| **Structural** | Composite | `PlanBundle`, `CompositeValidator` |
| **Structural** | Flyweight | `ScheduleFlyweight`, `ScheduleFlyweightFactory` |
| **Behavioral** | Strategy | `PaymentProcessor` (`Cash`, `Card`, `PaymentGatewayAdapter`), `DiscountStrategy` (`NoDiscount`, `Student`, `AnnualPrepay`, `VIP`) |
| **Behavioral** | Template Method | `AbstractReport` (`CoachListReport`, `MemberListReport`, `PaymentReport`) |
| **Behavioral** | Command | `Command`, `CommandHistory`, `AddMemberCommand`, `UpdateMemberCommand`, `DeleteMemberCommand`, `DeleteCoachCommand` |
| **Behavioral** | Memento | `MemberSnapshot`, `DraftCaretaker` |
| **Behavioral** | State | `MembershipState`, `MembershipLifecycle` |
| **Behavioral** | Chain of Responsibility | `ValidationHandler` |
| **SOLID** | SRP, OCP, LSP, ISP, DIP | Split tab controllers, `ReportExporterRegistry`, `GymAccount` contracts, role interfaces (`Authenticatable`, `Notifiable`, `Payable`, `Exportable`), `ServiceFactory` & `ControllerFactory` |

---

## UML Diagrams

### Use Case Diagram

```mermaid
flowchart LR
    Admin["Gym Administrator"]
    ApiClient["External REST Client"]

    subgraph System["Gym Management System"]
        UC1(["Sign Up / Log In"])
        UC2(["Recover Password via OTP"])
        UC3(["Manage Profile & Password"])
        UC4(["View Dashboard Analytics"])
        UC5(["Manage Members & Add-ons"])
        UC6(["Manage Coaches"])
        UC7(["Undo Changes / Revert Edits"])
        UC8(["Process Payments & Discounts"])
        UC9(["Export Reports: PDF, CSV, XLSX, HTML"])
    end

    Admin --> UC1
    Admin --> UC2
    Admin --> UC3
    Admin --> UC4
    Admin --> UC5
    Admin --> UC6
    Admin --> UC7
    Admin --> UC8
    Admin --> UC9

    ApiClient --> UC1
    ApiClient --> UC2
    ApiClient --> UC4
    ApiClient --> UC5
    ApiClient --> UC6
    ApiClient --> UC8
    ApiClient --> UC9
```

### Class Diagram

```mermaid
classDiagram
    class GymAccount {
        <<abstract>>
        +getDisplayName() String
        +email() String
    }
    class Authenticatable {
        <<interface>>
    }
    class Notifiable {
        <<interface>>
    }
    class Payable {
        <<interface>>
    }
    class Exportable {
        <<interface>>
        +toExportRow() Map
    }

    class Admin
    class Coach
    class Member {
        +membershipStateOn(LocalDate) MembershipState
        +createSnapshot() MemberSnapshot
    }

    GymAccount <|-- Admin
    GymAccount <|-- Coach
    GymAccount <|-- Member
    Authenticatable <|.. Admin
    Notifiable <|.. Admin
    Notifiable <|.. Member
    Payable <|.. Member
    Exportable <|.. Coach
    Exportable <|.. Member

    class MembershipPlan {
        <<interface>>
        +getPrice() double
        +getDurationDays() int
        +copy() MembershipPlan
    }
    class MembershipPlanDecorator {
        <<abstract>>
    }
    class TrainerSessionDecorator
    class LockerDecorator
    class NutritionPlanDecorator
    class PlanBundle

    MembershipPlan <|.. MembershipPlanDecorator
    MembershipPlan <|.. PlanBundle
    MembershipPlanDecorator <|-- TrainerSessionDecorator
    MembershipPlanDecorator <|-- LockerDecorator
    MembershipPlanDecorator <|-- NutritionPlanDecorator

    class PaymentProcessor {
        <<interface>>
        +process(PaymentRequest) Receipt
    }
    class CashPaymentProcessor
    class CardPaymentProcessor
    class PaymentGatewayAdapter
    class ExternalPaymentGateway

    PaymentProcessor <|.. CashPaymentProcessor
    PaymentProcessor <|.. CardPaymentProcessor
    PaymentProcessor <|.. PaymentGatewayAdapter
    PaymentGatewayAdapter --> ExternalPaymentGateway

    class NotificationSender {
        <<interface>>
        +send(String, String, String) boolean
    }
    class JavaMailNotificationAdapter
    class EmailNotificationService

    NotificationSender <|.. JavaMailNotificationAdapter
    NotificationSender <|.. EmailNotificationService
    EmailNotificationService --> JavaMailNotificationAdapter

    class BillingService {
        +calculateTotal(double, DiscountType) double
        +processPayment(PaymentRequest, DiscountType) Receipt
    }
    class MemberService {
        +buildPlan(long, MembershipAddOns) MembershipPlan
        +calculateMembershipPrice(LocalDate, LocalDate, MembershipAddOns) double
    }
    class DAOFactory {
        <<interface>>
        +memberRepository() MemberRepository
        +coachRepository() CoachRepository
        +userRepository() UserRepository
    }

    BillingService --> PaymentProcessor
    BillingService --> NotificationSender
    MemberService --> MembershipPlan
    MemberService --> DAOFactory
```

### Sequence Diagram: Member Registration with Plan Add-ons

```mermaid
sequenceDiagram
    actor Admin
    participant UI as MembersController / MemberApiController
    participant Service as MemberService
    participant Validator as MemberValidator
    participant Registry as PlanRegistry & Decorators
    participant Repo as MemberRepository

    Admin->>UI: Submit member details and selected add-ons
    UI->>Service: addMember(..., MembershipAddOns)
    Service->>Validator: registrationPrice(form, emailCheck, priceSupplier)
    Validator->>Repo: existsByEmail(email)
    Repo-->>Validator: false
    Validator->>Service: calculateMembershipPrice(startDate, endDate, addOns)
    Service->>Registry: selectPlanForDuration(days) + wrap with PlanBundle / Decorators
    Registry-->>Service: MembershipPlan with final price
    Validator-->>Service: validated price
    Service->>Repo: save(Member)
    Repo-->>Service: true
    Service-->>UI: success
    UI-->>Admin: Confirm member added and refresh list
```

### Sequence Diagram: Payment Processing & Receipt Generation

```mermaid
sequenceDiagram
    actor Admin
    participant UI as PaymentController / PaymentApiController
    participant Billing as BillingService
    participant Discount as DiscountStrategy
    participant Processor as PaymentGatewayAdapter
    participant Gateway as ExternalPaymentGateway
    participant Repo as MemberRepository
    participant Mail as JavaMailNotificationAdapter
    participant Reports as ReportService

    Admin->>UI: Submit payment (method, discount, amount)
    UI->>Billing: processPayment(request, discountType)
    Billing->>Discount: apply(baseAmount)
    Discount-->>Billing: finalPrice
    Billing->>Processor: process(adjustedRequest)
    Processor->>Gateway: chargeInCents(memberId, amountCents)
    Gateway-->>Processor: ChargeResult(approved, refId)
    Processor-->>Billing: Receipt
    Billing->>Repo: updateStatus(memberId, "Paid")
    Billing->>Mail: sendPaymentConfirmation(email, name)
    Billing->>Reports: generatePaymentReceipt(memberId)
    Billing-->>UI: Receipt
    UI-->>Admin: Display confirmation and receipt
```

---

## REST API Reference

Base URL: `http://localhost:8080`

| Module | Method | Endpoint | Description |
| --- | --- | --- | --- |
| **Auth** | `POST` | `/api/auth/login` | Authenticate user and return profile |
| **Auth** | `POST` | `/api/auth/signup` | Register a new admin account |
| **Auth** | `PUT` | `/api/auth/change-password` | Update an account password |
| **Auth** | `POST` | `/api/auth/forgot-password` | Send OTP verification code |
| **Auth** | `POST` | `/api/auth/verify-otp` | Verify OTP code |
| **Auth** | `POST` | `/api/auth/reset-password` | Reset password after OTP verification |
| **Auth** | `GET` | `/api/auth/profile?email=...` | Retrieve admin profile |
| **Auth** | `DELETE` | `/api/auth/account?email=...` | Delete admin account |
| **Members** | `GET` | `/api/members?q=...` | List or search all members |
| **Members** | `GET` | `/api/members/{memberId}` | Get a single member by ID |
| **Members** | `GET` | `/api/members/price` | Calculate membership price (`startDate`, `endDate`, add-on flags) |
| **Members** | `POST` | `/api/members` | Create a member (supports add-ons and promo bundle) |
| **Members** | `PUT` | `/api/members/{memberId}` | Update an existing member |
| **Members** | `DELETE` | `/api/members/{memberId}` | Delete a member |
| **Coaches** | `GET` | `/api/coaches?q=...` | List or search all coaches |
| **Coaches** | `GET` | `/api/coaches/{coachId}` | Get a single coach by ID |
| **Coaches** | `POST` | `/api/coaches` | Create a coach |
| **Coaches** | `PUT` | `/api/coaches/{coachId}` | Update a coach |
| **Coaches** | `DELETE` | `/api/coaches/{coachId}` | Delete a coach |
| **Payments** | `GET` | `/api/payments/due` | List member IDs with unpaid balances |
| **Payments** | `GET` | `/api/payments/calculate` | Calculate discounted total (`baseAmount`, `discountType`) |
| **Payments** | `POST` | `/api/payments` | Process payment and return JSON receipt |
| **Dashboard** | `GET` | `/api/dashboard/summary?limit=10` | Get active coaches, paid members, revenue, and income history |
| **Reports** | `GET` | `/api/reports/{type}?format=pdf` | Export `COACH_LIST`, `MEMBER_LIST`, or `PAYMENT_RECEIPT` (`pdf`, `csv`, `xlsx`, `html`) |

---

## Project Structure

```text
Gym Management System/
├── .env.example                     # Sample environment variables for Docker Compose
├── .github/workflows/ci-cd.yml      # GitHub Actions CI/CD (Maven tests + Docker build)
├── Dockerfile                       # Multi-stage Java 17 Spring Boot container
├── docker-compose.yml               # Spring Boot API + MySQL 8 stack
├── pom.xml                          # Maven build (Java 17, JavaFX 17, Spring Boot 3.2.5)
├── run-desktop.ps1                  # Windows PowerShell launcher for the JavaFX desktop app
├── Docs/
│   ├── screenshots/                 # Application & report screenshots
│   └── Refactoring Docs/            # Design & refactoring documentation
└── src/
    ├── main/
    │   ├── java/gym3/
    │   │   ├── adapter/             # JavaMailNotificationAdapter, PaymentGatewayAdapter
    │   │   ├── api/                 # Spring Boot entry point, config, REST controllers, DTOs
    │   │   ├── config/              # DatabaseConnectionManager, ServiceFactory
    │   │   ├── controller/          # JavaFX controllers & ControllerFactory
    │   │   ├── exception/           # Custom domain exceptions
    │   │   ├── model/               # Domain models, plans, add-ons, payment models
    │   │   ├── repository/          # JDBC & in-memory repositories, DAOFactory
    │   │   ├── service/             # Business services, commands, discounts, reports, security
    │   │   ├── util/                # SceneNavigator, DialogHelper, ReportPreview, helpers
    │   │   ├── validator/           # Composite & Chain of Responsibility validators
    │   │   └── viewmodel/           # JavaFX row wrappers & DraftCaretaker
    │   └── resources/
    │       ├── application.properties
    │       ├── jasperreports.properties
    │       ├── db/                  # schema.sql and sample data.sql
    │       └── gym3/
    │           ├── reports/         # coachList.jrxml, memberList.jrxml, payment.jrxml
    │           └── view/            # FXML views and styles/app.css
    └── test/                        # JUnit 5, H2, and Spring MockMvc test suite
```

---

## Getting Started

### Prerequisites

- **JDK 17**
- **MySQL 8.0** (for local runs) or **Docker Desktop** (for containerized runs)

### 1. Database Setup (Local MySQL)

Create the database and load the schema:

```sql
CREATE DATABASE IF NOT EXISTS gym_management;
USE gym_management;
```

Run `src/main/resources/db/schema.sql` (and optionally `src/main/resources/db/data.sql`).

Configure credentials via environment variables (recommended) or `src/main/resources/application.properties`:

- `GYM_DB_URL` (default: `jdbc:mysql://localhost:3306/gym_management?useSSL=false&allowPublicKeyRetrieval=true`)
- `GYM_DB_USER` (default: `root`)
- `GYM_DB_PASSWORD` (default: empty)
- `GYM_SMTP_USER` / `GYM_SMTP_PASSWORD` (optional, for sending emails)

### 2. Run the JavaFX Desktop Application

With the PowerShell launcher (creates the database and any missing tables, then launches the app):

```powershell
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File .\run-desktop.ps1
```

Or directly via Maven:

```powershell
.\mvnw.cmd javafx:run
```

### 3. Run the Spring Boot REST API

```powershell
.\mvnw.cmd spring-boot:run
```

The API starts on `http://localhost:8080`.

### 4. Run with Docker Compose (API + MySQL)

First time, copy the sample environment file and set local values for `MYSQL_PASSWORD` and `MYSQL_ROOT_PASSWORD` in `.env` (keep `.env` private):

```powershell
Copy-Item .env.example .env
docker compose up --build --wait
```

This starts MySQL 8 (automatically initialized with `schema.sql`) and the Spring Boot API container on port `8080` (check `http://localhost:8080/api/dashboard/summary`). Run `docker compose down` to stop the stack while keeping its data.

### 5. Run the Test Suite

```powershell
.\mvnw.cmd clean test
```

All unit, repository (H2 in-memory), and Spring Boot MockMvc API tests run without requiring a local MySQL instance.
