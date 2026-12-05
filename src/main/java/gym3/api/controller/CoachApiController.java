package gym3.api.controller;

import gym3.api.dto.*;
import gym3.exception.EntityNotFoundException;
import gym3.model.domain.Coach;
import gym3.service.CoachService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coaches")
public class CoachApiController {

    private final CoachService coachService;

    public CoachApiController(CoachService coachService) {
        this.coachService = coachService;
    }

    @GetMapping
    public List<CoachResponse> listCoaches(@RequestParam(name = "q", required = false) String q) {
        List<Coach> coaches = coachService.findAll();
        if (q != null && !q.isBlank()) {
            coaches = coaches.stream()
                    .filter(coach -> coachService.matchesSearch(coach, q))
                    .toList();
        }
        return coaches.stream().map(CoachResponse::from).toList();
    }

    @GetMapping("/{coachId}")
    public CoachResponse getCoach(@PathVariable("coachId") String coachId) {
        return coachService.findAll().stream()
                .filter(coach -> coach.coachId().equals(coachId))
                .findFirst()
                .map(CoachResponse::from)
                .orElseThrow(() -> new EntityNotFoundException("Coach not found: " + coachId));
    }

    @PostMapping
    public ResponseEntity<ApiMessage> createCoach(@RequestBody CoachRequest request) {
        coachService.addCoach(
                request.coachId(),
                request.name(),
                request.address(),
                request.gender(),
                request.phone(),
                request.status(),
                request.picture()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiMessage("Coach created successfully."));
    }

    @PutMapping("/{coachId}")
    public ResponseEntity<ApiMessage> updateCoach(@PathVariable("coachId") String coachId,
                                                  @RequestBody CoachRequest request) {
        boolean updated = coachService.updateCoach(
                coachId,
                request.name(),
                request.address(),
                request.gender(),
                request.phone(),
                request.status(),
                request.picture()
        );
        if (!updated) {
            throw new EntityNotFoundException("Coach not found: " + coachId);
        }
        return ResponseEntity.ok(new ApiMessage("Coach updated successfully."));
    }

    @DeleteMapping("/{coachId}")
    public ResponseEntity<Void> deleteCoach(@PathVariable("coachId") String coachId) {
        if (!coachService.deleteCoach(coachId)) {
            throw new EntityNotFoundException("Coach not found: " + coachId);
        }
        return ResponseEntity.noContent().build();
    }
}
