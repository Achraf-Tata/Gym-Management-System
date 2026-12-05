# Gym Management System

Manage gym members, coaches, memberships, and payments from a JavaFX desktop app. A Spring Boot REST API provides access to the same data and business rules.

## Features

- Create accounts, sign in, and manage passwords.
- Add, edit, and search member and coach records.
- Manage membership dates, plans, and add-ons.
- Record payments, apply discounts, and generate receipts.
- View dashboard totals and export reports as PDF, CSV, Excel, or HTML.


## Requirements

| To run | You need |
| --- | --- |
| Either setup | Git |
| Desktop app | JDK 17, MySQL 8, and the `mysql` command-line client |
| API with Docker | Docker Desktop with Docker Compose |

The repository includes the Maven Wrapper. The commands below use Windows PowerShell.

## How to run

### Clone the repository

```powershell
git clone https://github.com/Achraf-Tata/Gym-Management-System.git
cd Gym-Management-System
```

### Desktop app

Start MySQL on port `3306` and make sure `mysql` is on your PATH. Set `JAVA_HOME` to your JDK 17 folder, for example `$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'`. Run this command from the repository folder.

```powershell
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File .\run-desktop.ps1
```

Enter your MySQL `root` password when prompted. The script creates the database and any missing tables, then opens the app. Choose **Sign Up** to create a gym account, then sign in with that account.

### API with Docker

Open Docker Desktop. The first time, run `Copy-Item .env.example .env` and set different local passwords for `MYSQL_PASSWORD` and `MYSQL_ROOT_PASSWORD` in `.env`. Keep that file private.

```powershell
docker compose up --build --wait
```

The [dashboard API](http://localhost:8080/api/dashboard/summary) should return JSON. Compose initializes MySQL on the first start. Run `docker compose down` to stop the stack and keep its data.

### Tests

Run `.\mvnw.cmd clean test` with Java 17. Database tests use H2. [GitHub Actions](https://github.com/Achraf-Tata/Gym-Management-System/actions) runs the tests and builds the Docker image.
