package gym3.config;

import gym3.controller.ControllerFactory;
import gym3.exception.*;
import gym3.model.plan.PlanRegistry;
import gym3.repository.*;
import gym3.service.*;
import gym3.service.discount.DiscountStrategyFactory;
import gym3.service.notification.*;
import gym3.service.payment.PaymentProcessorFactory;
import gym3.service.report.*;
import gym3.service.security.*;
import gym3.util.SceneNavigator;
import gym3.validator.*;

import java.time.Clock;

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
    private final ControllerFactory controllerFactory;

    public ServiceFactory() {
        this(repositories(), new NotificationFactory().create(NotificationChannel.EMAIL), new BCryptPasswordEncoder());
    }

    public ServiceFactory(DAOFactory daoFactory, NotificationSender notificationSender,
            PasswordEncoder passwordEncoder) {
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
                reportService);
        this.sceneNavigator = new SceneNavigator(this::createController);
        this.controllerFactory = new ControllerFactory(this);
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

    public Object createController(Class<?> controllerClass) {
        return controllerFactory.call(controllerClass);
    }

    public DAOFactory daoFactory() {
        return daoFactory;
    }

    public AuthService authService() {
        return authService;
    }

    public PasswordResetService passwordResetService() {
        return new PasswordResetService(daoFactory.userRepository(), notificationSender, authService,
                Clock.systemUTC());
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

    public EmailValidator emailValidator() {
        return emailValidator;
    }

    public PaymentProcessorFactory paymentProcessorFactory() {
        return paymentProcessorFactory;
    }

    public DiscountStrategyFactory discountStrategyFactory() {
        return discountStrategyFactory;
    }

    public SceneNavigator sceneNavigator() {
        return sceneNavigator;
    }
}
