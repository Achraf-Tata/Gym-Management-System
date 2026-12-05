package gym3.api.config;

import gym3.config.ServiceFactory;
import gym3.service.*;
import gym3.validator.EmailValidator;
import org.springframework.context.annotation.*;

@Configuration
public class GymApiConfig {

    @Bean
    public ServiceFactory serviceFactory() {
        return new ServiceFactory();
    }

    @Bean
    public AuthService authService(ServiceFactory serviceFactory) {
        return serviceFactory.authService();
    }

    @Bean
    public UserProfileService userProfileService(ServiceFactory serviceFactory) {
        return serviceFactory.userProfileService();
    }

    @Bean
    public CoachService coachService(ServiceFactory serviceFactory) {
        return serviceFactory.coachService();
    }

    @Bean
    public MemberService memberService(ServiceFactory serviceFactory) {
        return serviceFactory.memberService();
    }

    @Bean
    public BillingService billingService(ServiceFactory serviceFactory) {
        return serviceFactory.billingService();
    }

    @Bean
    public ReportService reportService(ServiceFactory serviceFactory) {
        return serviceFactory.reportService();
    }

    @Bean
    public EmailValidator emailValidator(ServiceFactory serviceFactory) {
        return serviceFactory.emailValidator();
    }
}
