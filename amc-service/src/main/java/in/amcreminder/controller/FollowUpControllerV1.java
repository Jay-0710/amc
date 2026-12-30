package in.amcreminder.controller;

import in.amcreminder.enums.FollowUpStatus;
import in.amcreminder.model.request.CreateFollowUpRequest;
import in.amcreminder.model.request.PaginationQueryParams;
import in.amcreminder.model.request.UpdateFollowUpRequest;
import in.amcreminder.model.response.FollowUpDto;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.service.FollowUpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/v1/follow-ups", "/v1/follow-up"})
@RequiredArgsConstructor
public class FollowUpControllerV1 {

    private final FollowUpService followUpService;

    @PostMapping
    public ResponseEntity<FollowUpDto> createFollowUp(@Valid @RequestBody CreateFollowUpRequest request) {
        FollowUpDto dto = followUpService.createFollowUp(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @PutMapping("/{id}")
    public FollowUpDto updateFollowUp(@PathVariable String id, @Valid @RequestBody UpdateFollowUpRequest request) {
        return followUpService.updateFollowUp(id, request);
    }

    @GetMapping("/pending")
    public PaginatedResponse<FollowUpDto> getPendingFollowUps(PaginationQueryParams pagination) {
        return followUpService.getPendingFollowUps(pagination);
    }

    @GetMapping
    public PaginatedResponse<FollowUpDto> searchFollowUps(
            @RequestParam(required = false) FollowUpStatus status,
            PaginationQueryParams pagination) {
        return followUpService.searchFollowUps(status, pagination);
    }

    @PatchMapping("/{id}/complete")
    public FollowUpDto completeFollowUp(@PathVariable String id) {
        return followUpService.completeFollowUp(id);
    }
}
