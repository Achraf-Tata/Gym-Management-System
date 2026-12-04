# Controller Boundary Audit

The Separation of Concerns check covered all eight JavaFX controllers and the table row adapters. The search checked for SQL statements, JDBC imports and execution calls, JavaMail imports and SMTP sends, and JasperReports imports and execution calls.

```text
Controller files scanned: 8
Direct infrastructure matches: 0
```

The dashboard delegates member and coach operations to services, and repositories execute their SQL through `JdbcHelper`. Account and payment services call the notification service for email. Report loading and export run through the reporting code, with `ReportPreview` acting as the Jasper viewer adapter.
