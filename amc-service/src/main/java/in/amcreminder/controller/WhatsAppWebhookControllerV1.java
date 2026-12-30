package in.amcreminder.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.amcreminder.enums.NotificationStatus;
import in.amcreminder.enums.ReminderJobStatus;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.NotificationLog;
import in.amcreminder.model.entity.ReminderJob;
import in.amcreminder.repository.NotificationLogDao;
import in.amcreminder.repository.ReminderJobDao;
import in.amcreminder.service.WhatsAppClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

@RestController
@RequestMapping("/v1/webhook/whatsapp")
@RequiredArgsConstructor
@Slf4j
public class WhatsAppWebhookControllerV1 {

    private final WhatsAppClientService whatsAppClientService;
    private final NotificationLogDao notificationLogDao;
    private final ReminderJobDao reminderJobDao;
    private final ObjectMapper objectMapper;

    @GetMapping
    public ResponseEntity<String> verifyWebhook(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.verify_token") String token,
            @RequestParam("hub.challenge") String challenge) {
        log.info("WhatsApp webhook challenge verification received: mode={}, token={}", mode, token);
        if (whatsAppClientService.verifyWebhookToken(mode, token)) {
            log.info("Webhook token verified successfully");
            return ResponseEntity.ok(challenge);
        } else {
            log.warn("Webhook token verification failed");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Verification failed");
        }
    }

    @PostMapping
    public ResponseEntity<Void> receiveWebhook(
            @RequestHeader(value = "X-Hub-Signature-256", required = false) String signature,
            @RequestBody String rawPayload) {
        log.info("Received WhatsApp webhook event");

        if (!whatsAppClientService.verifyWebhookSignature(rawPayload, signature)) {
            log.warn("WhatsApp webhook signature verification failed!");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            JsonNode root = objectMapper.readTree(rawPayload);
            JsonNode entryArray = root.get("entry");
            if (entryArray != null && entryArray.isArray()) {
                for (JsonNode entry : entryArray) {
                    JsonNode changesArray = entry.get("changes");
                    if (changesArray != null && changesArray.isArray()) {
                        for (JsonNode change : changesArray) {
                            JsonNode value = change.get("value");
                            if (value != null) {
                                processStatuses(value.get("statuses"));
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error parsing WhatsApp webhook payload: {}", e.getMessage(), e);
        }

        return ResponseEntity.ok().build();
    }

    private void processStatuses(JsonNode statuses) {
        if (statuses == null || !statuses.isArray()) return;

        UserInfo webhookUser = new UserInfo("webhook", "whatsapp", "WhatsApp Webhook");
        for (JsonNode statusNode : statuses) {
            String messageId = statusNode.has("id") ? statusNode.get("id").asText() : null;
            String status = statusNode.has("status") ? statusNode.get("status").asText() : null;

            if (messageId != null && status != null) {
                log.info("Processing WhatsApp status update: messageId={}, status={}", messageId, status);
                NotificationLog logEntry = notificationLogDao.findByProviderMessageId(messageId);
                if (logEntry != null) {
                    Date now = new Date();
                    switch (status.toLowerCase()) {
                        case "delivered" -> {
                            logEntry.setStatus(NotificationStatus.DELIVERED);
                            logEntry.setDeliveredAt(now);
                        }
                        case "read" -> {
                            logEntry.setStatus(NotificationStatus.READ);
                            if (logEntry.getDeliveredAt() == null) {
                                logEntry.setDeliveredAt(now);
                            }
                        }
                        case "failed" -> {
                            logEntry.setStatus(NotificationStatus.FAILED);
                            if (statusNode.has("errors")) {
                                logEntry.setFailureReason(statusNode.get("errors").toString());
                            }
                        }
                    }
                    notificationLogDao.update(logEntry, webhookUser);

                    // Update corresponding ReminderJob if present
                    if (logEntry.getReminderJobId() != null) {
                        ReminderJob job = reminderJobDao.findById(logEntry.getReminderJobId());
                        if (job != null) {
                            if ("delivered".equalsIgnoreCase(status) || "read".equalsIgnoreCase(status)) {
                                job.setStatus(ReminderJobStatus.DELIVERED);
                            } else if ("failed".equalsIgnoreCase(status)) {
                                job.setStatus(ReminderJobStatus.FAILED);
                                job.setLastError(logEntry.getFailureReason());
                            }
                            reminderJobDao.update(job, webhookUser);
                        }
                    }
                }
            }
        }
    }
}
