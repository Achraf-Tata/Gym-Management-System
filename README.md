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

JavaFX and Spring Boot controllers share the same business services. The services use the Repository pattern to access member, coach, and user records, with SQL handled in `gym3.repository`.

| Category | Pattern | How it is used |
| --- | --- | --- |
| Creational | Singleton | `DatabaseConnectionManager.getInstance()` provides one shared manager per application process. |
| Creational | Factory Method | Each `MembershipPlanDecorator` subclass overrides `copyWith()` to create a copy of its own decorator type. |
| Creational | Abstract Factory | `DAOFactory` provides a set of user, member, and coach repositories. `MySQLDAOFactory` and `H2DAOFactory` configure the same JDBC implementations for their databases. |
| Creational | Builder | `Member.Builder`, `Coach.Builder`, and `Receipt.Builder` assemble domain objects field by field. |
| Creational | Prototype | `PlanRegistry` creates membership plans by copying stored prototypes. |
| Structural | Adapter | `JavaMailNotificationAdapter` connects JavaMail to the notification interface. `PaymentGatewayAdapter` connects the simulated gateway to `PaymentProcessor`. |
| Structural | Bridge | `AbstractReport` delegates template loading to `ReportLoader`. `ReportService` can export each report type as PDF, CSV, Excel, or HTML through `ReportExporter`. |
| Structural | Decorator | Trainer sessions, lockers, and nutrition plans wrap a membership plan and add to its price and description. |
| Structural | Composite | `PlanBundle` groups membership plans. `CompositeValidator` groups validation rules and can contain other composites. |
| Structural | Flyweight | Members assigned to the same schedule share an immutable `ScheduleFlyweight` instance. |
| Behavioral | Strategy | Billing selects a `PaymentProcessor` and `DiscountStrategy`. Reports use a `ReportExporter` selected by file format. |
| Behavioral | Template Method | `AbstractReport.load()` fixes the preparation steps. The coach list, member list, and receipt supply their own templates and parameters. |
| Behavioral | Command | `CommandHistory` powers **Undo Last Change** for member additions, updates, and deletions, and for coach deletions. |
| Behavioral | Memento | `MemberSnapshot` and `DraftCaretaker` restore the member form when the user selects **Revert Edits**. |
| Behavioral | State | `Member` delegates lifecycle behavior to `MembershipState`. The desktop and API display the status for the current date. |
| Behavioral | Chain of Responsibility | `ValidationHandler` runs the new-member checks in order and stops at the first error. |

### SOLID principles

- **Single Responsibility** keeps each dashboard tab's controller focused on its view, with business logic in services.
- **Open/Closed** allows new formats to be registered through `ReportExporterRegistry`.
- **Liskov Substitution** is reflected in the shared `GymAccount` contract for members, coaches, and admins.
- **Interface Segregation** lets account types implement the roles they need, such as `Authenticatable`, `Payable`, or `Exportable`.
- **Dependency Inversion** lets services depend on interfaces such as `UserRepository`, `NotificationSender`, and `PasswordEncoder`.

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
├── run-api.ps1                      # Windows PowerShell launcher for the Spring Boot API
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

## How to Run

Clone the repository with Git and open it in PowerShell.

```powershell
git clone https://github.com/Achraf-Tata/Gym-Management-System.git
cd Gym-Management-System
```

### Method 1. Run locally

Install JDK 17 and set `JAVA_HOME` to its folder. Start MySQL 8 on port `3306` and make sure the `mysql` command is on your PATH.

Both launchers ask for your local MySQL `root` password and create the database and tables if needed. Enter the password at the prompt so it stays out of project files.

**Desktop app.** Open the JavaFX window and use **Sign Up** to create a gym account.

```powershell
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File .\run-desktop.ps1
```

**Spring Boot API.** Start the API on port `8080`, then try the [example request](#example-on-rest-api).

```powershell
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File .\run-api.ps1
```

**Run both.** Start either launcher and wait for it to finish starting. Open a second PowerShell window in the repository folder and run the other launcher. Both use the same `gym_management` database.

### Method 2. Run with Docker

Open Docker Desktop. The first time, copy `.env.example` to `.env`.

```powershell
Copy-Item .env.example .env
```

Open `.env` and fill in `MYSQL_PASSWORD` and `MYSQL_ROOT_PASSWORD` with two different passwords. Keep that file private. From the repository folder, start the API and MySQL.

```powershell
docker compose up --build --wait
```

Compose loads the schema and sample data on the first start with a fresh volume. Run `docker compose down` to stop the containers and keep their data.

### Example on REST API

With Spring Boot running locally or in Docker, open the [membership price example](http://localhost:8080/api/members/price?startDate=2026-12-01&endDate=2027-01-01) in your browser. The response includes both dates and the calculated price. Both dates are required in `YYYY-MM-DD` format.

### Run the test suite

```powershell
.\mvnw.cmd clean test
```

All unit, repository (H2 in-memory), and Spring Boot MockMvc API tests run without requiring a local MySQL instance.

## Original Project

This semester project refactors the original Gym Management System. [Original repository by sadmanulhoque](https://github.com/sadmanulhoque/Gym-Management-System)
