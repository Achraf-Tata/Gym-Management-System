# Gym Management System setup


## Run and test signup and login

1. Open the repository root in IntelliJ. Select **Java 17** as the project SDK. In PowerShell, run `.\mvnw.cmd -v` to check that Maven also uses Java 17. If it reports a different version, set `$env:JAVA_HOME` to your JDK 17 folder in that terminal.

2. Start local MySQL. From the repo root, run `mysql -u root -p` or connect with your MySQL admin account. Run these commands in the MySQL prompt once per local database:

   ```sql
   CREATE DATABASE IF NOT EXISTS gym_management;
   USE gym_management;
   SOURCE src/main/resources/db/schema.sql;
   SHOW TABLES;
   ```

   Check that `user`, `coach`, and `member` are listed, then run `exit` to return to PowerShell.

3. Launch the app from the repo root. Set `GYM_DB_USER` to your own MySQL username.

   ```powershell
   $env:GYM_DB_USER = "root"
   $dbPassword = Read-Host "Enter your MySQL password" -AsSecureString
   $env:GYM_DB_PASSWORD = [System.Net.NetworkCredential]::new("", $dbPassword).Password
   try {
       .\mvnw.cmd javafx:run
   } finally {
       Remove-Item Env:\GYM_DB_PASSWORD -ErrorAction SilentlyContinue
   }
   ```

4. Open **Sign Up** and create a demo account with an address such as `signup-demo@example.com` and a disposable password. Then sign in with the **demo account password** and check that the dashboard opens. The terminal prompt is for your **MySQL password**. Signup works without configuring welcome email.

Run `.\mvnw.cmd clean test` for the automated database setup tests. They use in-memory H2 and can run with MySQL stopped.
