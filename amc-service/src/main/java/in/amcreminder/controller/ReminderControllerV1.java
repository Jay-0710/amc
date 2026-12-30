package in.amcreminder.controller;

import in.amcreminder.enums.ReminderJobStatus;
import in.amcreminder.model.request.ManualReminderRequest;
import in.amcreminder.model.request.PaginationQueryParams;
import in.amcreminder.model.request.UpdateReminderConfigRequest;
import in.amcreminder.model.response.NotificationLogDto;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.model.response.ReminderConfigDto;
import in.amcreminder.model.response.ReminderJobDto;
import in.amcreminder.service.ReminderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/v1/reminders", "/v1/reminder"})
@RequiredArgsConstructor
public class ReminderControllerV1 {

    private final ReminderService reminderService;

    @GetMapping("/config")
    public ReminderConfigDto getReminderConfig() {
        return reminderService.getReminderConfig();
    }

    @PutMapping("/config")
    public ReminderConfigDto updateReminderConfig(@Valid @RequestBody UpdateReminderConfigRequest request) {
        return reminderService.updateReminderConfig(request);
    }

    @GetMapping("/scheduled")
    public PaginatedResponse<ReminderJobDto> getScheduledReminders(
            @RequestParam(required = false) ReminderJobStatus status,
            PaginationQueryParams pagination) {
        return reminderService.getScheduledReminders(status, pagination);
    }

    @GetMapping("/history")
    public PaginatedResponse<NotificationLogDto> getNotificationHistory(PaginationQueryParams pagination) {
        return reminderService.getNotificationHistory(pagination);
    }

    @PostMapping("/{id}/retry")
    public ReminderJobDto retryFailedReminder(@PathVariable String id) {
        return reminderService.retryFailedReminder(id);
    }

    @PostMapping("/amc/{amcId}/manual")
    public ResponseEntity<NotificationLogDto> sendManualReminder(
            @PathVariable String amcId,
            @RequestBody(required = false) ManualReminderRequest request) {
        NotificationLogDto logDto = reminderService.sendManualReminder(amcId, request);
        return ResponseEntity.ok(logDto);
    }
}
