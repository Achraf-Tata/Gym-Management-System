package gym3.service;

import gym3.exception.ValidationException;
import gym3.model.domain.Coach;
import gym3.repository.CoachRepository;
import gym3.validator.CoachValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CoachServiceTest {

    @Mock
    private CoachRepository coachRepository;

    private CoachService coachService;

    @BeforeEach
    void setUp() {
        coachService = new CoachService(coachRepository, new CoachValidator());
    }

    @Test
    void validatesAndSavesOrUpdatesCoaches() {
        when(coachRepository.save(any(Coach.class))).thenReturn(true);
        when(coachRepository.update(any(Coach.class))).thenReturn(true);

        assertThat(coachService.addCoach("C-1", "Tariq", "Agdal", "Male", "0612345678", "Active", null))
                .isTrue();

        ArgumentCaptor<Coach> captor = ArgumentCaptor.forClass(Coach.class);
        verify(coachRepository).save(captor.capture());
        assertThat(captor.getValue().coachId()).isEqualTo("C-1");
        assertThat(captor.getValue().picture()).isEmpty();

        assertThat(coachService.updateCoach("C-1", "Tariq M", "Hay Riad", "Male", "0612345678", "Inactive", "img.png"))
                .isTrue();
        verify(coachRepository).update(any(Coach.class));
    }

    @Test
    void rejectsInvalidCoachFieldsWithoutCallingRepository() {
        assertThatThrownBy(() -> coachService.addCoach("", "Tariq", "Agdal", "Male", "0612345678", "Active", ""))
                .isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> coachService.updateCoach("C-1", "Tariq", "Agdal", "", "0612345678", "Active", ""))
                .isInstanceOf(ValidationException.class);

        verify(coachRepository, never()).save(any());
        verify(coachRepository, never()).update(any());
    }

    @Test
    void validatesCoachIdOnDeleteAndDelegatesQueries() {
        Coach coach = Coach.builder()
                .coachId("C-9")
                .name("Salma")
                .address("Maarif")
                .gender("Female")
                .phone("0600001122")
                .status("Active")
                .build();

        when(coachRepository.findAll()).thenReturn(List.of(coach));
        when(coachRepository.countActiveCoaches()).thenReturn(4);
        when(coachRepository.deleteById("C-9")).thenReturn(true);

        assertThat(coachService.findAll()).containsExactly(coach);
        assertThat(coachService.countActiveCoaches()).isEqualTo(4);
        assertThat(coachService.deleteCoach("C-9")).isTrue();
        assertThatThrownBy(() -> coachService.deleteCoach("  ")).isInstanceOf(ValidationException.class);

        assertThat(coachService.matchesSearch(coach, "maarif")).isTrue();
        assertThat(coachService.matchesSearch(coach, "SALMA")).isTrue();
        assertThat(coachService.matchesSearch(coach, " ")).isTrue();
        assertThat(coachService.matchesSearch(coach, "unknown")).isFalse();
    }
}
