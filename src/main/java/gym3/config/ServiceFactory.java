package gym3.config;

import gym3.controller.AfterLoginController;
import gym3.controller.ChangePasswordController;
import gym3.controller.DeleteAccountController;
import gym3.controller.ForgetPasswordController;
import gym3.controller.LoginController;
import gym3.controller.MyProfController;
import gym3.controller.RecoveryAccountController;
import gym3.controller.SignupController;
import gym3.exception.DatabaseException;
import gym3.exception.ValidationException;
import gym3.model.plan.PlanRegistry;
import gym3.repository.DAOFactory;
import gym3.repository.H2DAOFactory;
import gym3.repository.MySQLDAOFactory;
import gym3.service.AuthService;
import gym3.service.BillingService;
import gym3.service.CoachService;
import gym3.service.MemberService;
import gym3.service.PasswordResetService;
import gym3.service.ReportService;
import gym3.service.UserProfileService;
import gym3.service.discount.DiscountStrategyFactory;
import gym3.service.notification.NotificationChannel;
import gym3.service.notification.NotificationFactory;
import gym3.service.notification.NotificationSender;
import gym3.service.payment.PaymentProcessorFactory;
import gym3.service.report.JasperReportLoader;
import gym3.service.report.ReportExporterRegistry;
import gym3.service.report.ReportFactory;
import gym3.service.security.BCryptPasswordEncoder;
import gym3.service.security.PasswordEncoder;
import gym3.util.SceneNavigator;
import gym3.validator.CoachValidator;
import gym3.validator.EmailValidator;
import gym3.validator.MemberValidator;

import java.time.Clock;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class ServiceFactory {

    private final DAOFactory daoFactory;
    private final NotificationSender notificationSender;
    private final PasswordEncoder passwordEncoder;
    private final EmailValidator emailValidator;
    private final CoachValidator coachValidator;
    private final MemberValidator memberValidator;
    private final PlanRegistry planRegistry;
    private final PaymentProcessorFactory paymentProcessorFactory;
    private final DiscountStrategyFactory discountStrategyFactory;
    private final ReportFactory reportFactory;
    private final ReportExporterRegistry reportExporterRegistry;
    private final ReportService reportService;
    private final AuthService authService;
    private final UserProfileService userProfileService;
    private final CoachService coachService;
    private final MemberService memberService;
    private final BillingService billingService;
    private final SceneNavigator sceneNavigator;
    private final Map<Class<?>, Supplier<Object>> controllerCreators = new HashMap<>();

    public ServiceFactory() {
        this(repositories(), new NotificationFactory().create(NotificationChannel.EMAIL), new BCryptPasswordEncoder());
    }

    public ServiceFactory(DAOFactory daoFactory, NotificationSender notificationSender, PasswordEncoder passwordEncoder) {
        if (daoFactory == null || notificationSender == null || passwordEncoder == null) {
            throw new ValidationException("ServiceFactory dependencies cannot be null");
        }
        this.daoFactory = daoFactory;
        this.notificationSender = notificationSender;
        this.passwordEncoder = passwordEncoder;
        this.emailValidator = new EmailValidator();
        this.coachValidator = new CoachValidator();
        this.memberValidator = new MemberValidator();
        this.planRegistry = new PlanRegistry();
        this.paymentProcessorFactory = new PaymentProcessorFactory();
        this.discountStrategyFactory = new DiscountStrategyFactory();
        this.reportFactory = new ReportFactory(new JasperReportLoader());
        this.reportExporterRegistry = new ReportExporterRegistry();
        this.reportService = new ReportService(reportFactory, reportExporterRegistry);
        this.authService = new AuthService(daoFactory.userRepository(), notificationSender, passwordEncoder);
        this.userProfileService = new UserProfileService(daoFactory.userRepository());
        this.coachService = new CoachService(daoFactory.coachRepository(), coachValidator);
        this.memberService = new MemberService(daoFactory.memberRepository(), memberValidator, planRegistry);
        this.billingService = new BillingService(
                paymentProcessorFactory,
                discountStrategyFactory,
                daoFactory.memberRepository(),
                notificationSender,
                reportService
        );
        this.sceneNavigator = new SceneNavigator(this::createController);
        registerControllers();
    }

    public static DAOFactory repositories() {
        DatabaseConnectionManager database = DatabaseConnectionManager.getInstance();
        String url = database.getUrl();
        if (url.startsWith(MySQLDAOFactory.URL_PREFIX)) {
            return new MySQLDAOFactory(database);
        }
        if (url.startsWith(H2DAOFactory.URL_PREFIX)) {
            return new H2DAOFactory(database);
        }
        throw new DatabaseException("The configured database must use a MySQL or H2 JDBC URL.");
    }

    private void registerControllers() {
        controllerCreators.put(LoginController.class,
                () -> new LoginController(authService, emailValidator, sceneNavigator));
        controllerCreators.put(SignupController.class,
                () -> new SignupController(authService, emailValidator, sceneNavigator));
        controllerCreators.put(ForgetPasswordController.class,
                () -> new ForgetPasswordController(passwordResetService(), emailValidator, sceneNavigator));
        controllerCreators.put(ChangePasswordController.class,
                () -> new ChangePasswordController(authService, sceneNavigator));
        controllerCreators.put(DeleteAccountController.class,
                () -> new DeleteAccountController(userProfileService, sceneNavigator));
        controllerCreators.put(MyProfController.class,
                () -> new MyProfController(userProfileService, sceneNavigator));
        controllerCreators.put(RecoveryAccountController.class,
                () -> new RecoveryAccountController(sceneNavigator));
        controllerCreators.put(AfterLoginController.class,
                () -> new AfterLoginController(
                        coachService,
                        memberService,
                        userProfileService,
                        sceneNavigator,
                        reportService,
                        paymentProcessorFactory,
                        discountStrategyFactory,
                        billingService
                ));
    }

    public Object createController(Class<?> controllerClass) {
        if (controllerClass == null) {
            throw new ValidationException("Controller class cannot be null");
        }
        Supplier<Object> creator = controllerCreators.get(controllerClass);
        if (creator == null) {
            throw new ValidationException("Unsupported controller class: " + controllerClass.getName());
        }
        return creator.get();
    }

    public DAOFactory daoFactory() {
        return daoFactory;
    }

    public AuthService authService() {
        return authService;
    }

    public PasswordResetService passwordResetService() {
        return new PasswordResetService(daoFactory.userRepository(), notificationSender, authService, Clock.systemUTC());
    }

    public UserProfileService userProfileService() {
        return userProfileService;
    }

    public CoachService coachService() {
        return coachService;
    }

    public MemberService memberService() {
        return memberService;
    }

    public BillingService billingService() {
        return billingService;
    }

    public ReportService reportService() {
        return reportService;
    }

    public SceneNavigator sceneNavigator() {
        return sceneNavigator;
    }
}
