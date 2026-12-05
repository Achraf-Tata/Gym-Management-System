package gym3.controller;

import gym3.config.ServiceFactory;
import gym3.exception.ValidationException;
import javafx.util.Callback;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class ControllerFactory implements Callback<Class<?>, Object> {

    private final Map<Class<?>, Supplier<Object>> creators = new HashMap<>();

    public ControllerFactory(ServiceFactory services) {
        if (services == null) {
            throw new ValidationException("ServiceFactory cannot be null");
        }
        creators.put(LoginController.class,
                () -> new LoginController(services.authService(), services.emailValidator(), services.sceneNavigator()));
        creators.put(SignupController.class,
                () -> new SignupController(services.authService(), services.emailValidator(), services.sceneNavigator()));
        creators.put(ForgetPasswordController.class,
                () -> new ForgetPasswordController(services.passwordResetService(), services.emailValidator(), services.sceneNavigator()));
        creators.put(ChangePasswordController.class,
                () -> new ChangePasswordController(services.authService(), services.sceneNavigator()));
        creators.put(DeleteAccountController.class,
                () -> new DeleteAccountController(services.userProfileService(), services.sceneNavigator()));
        creators.put(MyProfController.class,
                () -> new MyProfController(services.userProfileService(), services.sceneNavigator()));
        creators.put(RecoveryAccountController.class,
                () -> new RecoveryAccountController(services.sceneNavigator()));
        creators.put(AfterLoginController.class,
                () -> new AfterLoginController(services.userProfileService(), services.sceneNavigator()));
        creators.put(DashboardController.class,
                () -> new DashboardController(services.coachService(), services.memberService()));
        creators.put(CoachesController.class,
                () -> new CoachesController(services.coachService(), services.reportService()));
        creators.put(MembersController.class,
                () -> new MembersController(services.memberService(), services.reportService()));
        creators.put(PaymentController.class,
                () -> new PaymentController(
                        services.memberService(),
                        services.billingService(),
                        services.paymentProcessorFactory(),
                        services.discountStrategyFactory()
                ));
        creators.put(SettingsController.class,
                () -> new SettingsController(services.userProfileService(), services.sceneNavigator()));
    }

    @Override
    public Object call(Class<?> controllerClass) {
        if (controllerClass == null) {
            throw new ValidationException("Controller class cannot be null");
        }
        Supplier<Object> creator = creators.get(controllerClass);
        if (creator == null) {
            throw new ValidationException("Unsupported controller class: " + controllerClass.getName());
        }
        return creator.get();
    }
}
