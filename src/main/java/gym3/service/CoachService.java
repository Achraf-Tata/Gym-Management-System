package gym3.service;

import gym3.config.ServiceFactory;
import gym3.exception.ValidationException;
import gym3.model.domain.Coach;
import gym3.repository.CoachRepository;
import gym3.service.command.Command;
import gym3.service.command.DeleteCoachCommand;
import gym3.validator.CoachValidator;
import gym3.validator.ValidationResult;

import java.util.List;

public class CoachService {

    private final CoachRepository coachRepository;
    private final CoachValidator coachValidator;

    public CoachService() {
        this(ServiceFactory.repositories().coachRepository(), new CoachValidator());
    }

    public CoachService(CoachRepository coachRepository, CoachValidator coachValidator) {
        if (coachRepository == null || coachValidator == null) {
            throw new ValidationException("CoachService dependencies cannot be null");
        }
        this.coachRepository = coachRepository;
        this.coachValidator = coachValidator;
    }

    public List<Coach> findAll() {
        return coachRepository.findAll();
    }

    public boolean matchesSearch(Coach coach, String query) {
        return SearchText.contains(query, coach.coachId(), coach.name(), coach.address(),
                coach.gender(), coach.phone(), coach.status());
    }

    public boolean addCoach(String coachId, String name, String address, String gender,
                            String phone, String status, String picture) {
        Coach coach = buildValidatedCoach(coachId, name, address, gender, phone, status, picture);
        return coachRepository.save(coach);
    }

    public boolean updateCoach(String coachId, String name, String address, String gender,
                               String phone, String status, String picture) {
        Coach coach = buildValidatedCoach(coachId, name, address, gender, phone, status, picture);
        return coachRepository.update(coach);
    }

    private Coach buildValidatedCoach(String coachId, String name, String address, String gender,
                                      String phone, String status, String picture) {
        ValidationResult validation = coachValidator.validate(coachId, name, address, gender, phone, status);
        if (!validation.isValid()) {
            throw new ValidationException(validation.getErrorMessage());
        }
        return Coach.builder()
                .coachId(coachId)
                .name(name)
                .address(address)
                .gender(gender)
                .phone(phone)
                .status(status)
                .picture(picture != null ? picture : "")
                .build();
    }

    public boolean deleteCoach(String coachId) {
        if (coachId == null || coachId.trim().isEmpty()) {
            throw new ValidationException("Please select a coach to delete.");
        }
        return coachRepository.deleteById(coachId);
    }

    public int countActiveCoaches() {
        return coachRepository.countActiveCoaches();
    }

    public Command deleteCoachCommand(String coachId) {
        return new DeleteCoachCommand(coachRepository, coachId);
    }
}
