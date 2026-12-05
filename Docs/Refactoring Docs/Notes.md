Done so far:
- Reorganized the src files
- Resolved import issues that occured after reorganization
- Ported the project from NetBeans to maven

- Added testing and security dependencies the project
- Installed maven wrapper
- Create database schema and mock data in SQL scripts

- Implemented DatabaseConnectionManager (singleton D.P)
- Added automated tests for DatabaseConnectionManager

 (29/11/2026)

- Connected signup, login, and the dashboard to the shared database configuration. MySQL credentials are supplied through environment variables.
- Made welcome email optional for signup and updated the dashboard icon dependency for JavaFX 17.
- Verified signup and login on local MySQL with Java 17. All three automated H2 database tests passed.



Decomposed AfterLoginController into repositories, services, and validators

- Moved database operations into CoachRepository, MemberRepository, and UserRepository (SRP)
- Movde email dispatch into EmailNotificationService (SRP)
- Moved JasperReports execution into JasperReportExporter and ReportService (SRP)
- Moved form validation into CoachValidator and MemberValidator (SRP)
- Removed all SQL statements, SMTP configuration, and Jasper imports from the very big class AfterLoginController (needs refactoring still)


- Made PaymentProcessor Interface alongside Cash, Card, and Online processor implementations (OCP and D.P Strategy)
- Created PaymentProcessorFactory to allow registering new payment methods  (D.P Factory)
- Made DiscountStrategy interface with NoDiscount, StudentDiscount, AnnualPrepayDiscount, and VIPDiscount (OCP and D.P Strategy)
- Integrated payment processing and discount calculations into Billing Service (SRP)
- Delegated payment settlement in AfterLoginController to Billing Service (SRP)




- Created EmailNotificationService with typed helper methods (DRY Principle)

- Removed all inline JavaMail session creation and Transport.send blocks from SignupController, ForgetPasswordController, and ChangePasswordController (DRY)
- Created DialogHelper utility with methods showError, showInfo ... (DRY Principle) and Replaced all inline repetitive old instantiation boilerplate across AfterLoginController, LoginController, SignupController, ForgetPasswordController, ChangePasswordController, and DeleteAccountController

- Cleaned the codebase from legacu NetBeans imports and comments and some old commented code

- Eliminated all repeated Navigation code in favor of using methods from the class SceneNavigator across all controllers (DRY)

- Wrapped all Connection, PreparedStatement, and ResultSet objects in try-with-resources via JdbcHelper
- Added exception classes (DatabaseException, ValidationException, AuthenticationException, EntityNotFoundException), fail-fast guard clauses across repositories, services, and controllers

Completed AfterLoginController decomposition and implemented Prototype, Factory Method, and Strategy patterns

- Extracted CoachService, MemberService, IncomeSummary, and TableSearchHelper to complete AfterLoginController decomposition (SRP)

- Implemented Prototype pattern for membership plans (MembershipPlan, StandardPlan, AnnualPlan, PlanRegistry)

- Added DiscountType, DiscountStrategyFactory, and payment method/discount selectors in AfterLogin.fxml
- Centralized regex and blank-field checks in ValidationUtils across all validators


- Implemented NotificationFactory and ReportFactory


- Added ReportExporter interface and ReportExporterRegistry supporting PDF, CSV, Excel, and HTML exports (OCP)
- Separated immutable domain models (Member, Coach, Admin, GymAccount) from JavaFX table rows (MemberRow, CoachRow) and added Builders for Member, Coach, and Receipt (Builder D.P)
- Added DAOFactory with MySQLDAOFactory, H2DAOFactory, and in-memory test repositories (Abstract Factory D.P)
- Extracted UserProfileService and PasswordResetService for profile management and OTP password reset
- Added CompositeValidator and ValidationHandler chain for validation rules (Composite and Chain of Responsibility D.P)
- Added membership add-ons (TrainerSessionDecorator, LockerDecorator, NutritionPlanDecorator) and PlanBundle (Decorator and Composite D.P)
- Added ScheduleFlyweight and ScheduleFlyweightFactory for shared schedule slots (Flyweight D.P)
- Added MembershipLifecycle and MembershipState and displayed membership status in the Members table (State D.P)
- Added MemberSnapshot and DraftCaretaker with Revert Edits in the Members form (Memento D.P)
- Added Command classes for member and coach changes with CommandHistory and an Undo Last Change button (Command D.P)


- Added separate role interfaces (Authenticatable, Notifiable, Payable, Exportable) for Admin, Coach, and Member (ISP)
- Created AbstractReport base class (Template Method D.P) and wrapped Jasper exceptions in ReportException with ReportLoader (DIP)
- Replaced direct BCrypt and email classes in services with PasswordEncoder and NotificationSender interfaces (DIP)
- Injected services into controllers through ServiceFactory and added ControllerFactory (DIP)
- Created app.css stylesheet, redesigned all JavaFX FXML views, and fixed window resizing on navigation in SceneNavigator
- Split AfterLoginController and AfterLogin.fxml into separate tab views and controllers (DashboardController, CoachesController, MembersController, PaymentController, SettingsController) with ControllerUiSupport (SRP)

- Wired membership add-ons (Personal Trainer, Locker, Nutrition Plan) and Promo Bundle into MemberService, the Members UI, and the Member REST API

- Added Spring Boot 3.2.5 to pom.xml with GymApiApplication, GymApiConfig, GlobalExceptionHandler, and request/response DTOs
- Implemented REST API controllers reusing the existing service layer: AuthApiController (/api/auth), MemberApiController (/api/members), CoachApiController (/api/coaches), PaymentApiController (/api/payments), and DashboardReportApiController (/api/dashboard, /api/reports)



- Implemented JavaMailNotificationAdapter and PaymentGatewayAdapter in gym3.adapter and wired them into EmailNotificationService and PaymentProcessorFactory (Adapter D.P)




