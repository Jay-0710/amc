package in.amcreminder.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class WhatsAppClientService {

    private final ObjectMapper objectMapper;

    @Value("${whatsapp.api.phone-number-id:}")
    private String phoneNumberId;

    @Value("${whatsapp.api.access-token:}")
    private String accessToken;

    @Value("${whatsapp.api.verify-token:amc_reminder_verify_token}")
    private String webhookVerifyToken;

    @Value("${whatsapp.api.app-secret:}")
    private String appSecret;

    @Value("${whatsapp.api.version:v19.0}")
    private String apiVersion;

    public String sendTemplateReminder(String recipientPhone, String templateName, String customerName,
                                       String amcNumber, String expiryDate, String amount) {
        log.info("Sending WhatsApp template '{}' to {}: amcNumber={}, expiryDate={}",
                templateName, recipientPhone, amcNumber, expiryDate);

        if (accessToken == null || accessToken.isBlank() || phoneNumberId == null || phoneNumberId.isBlank()) {
            String mockMessageId = "wamid.mock." + UUID.randomUUID();
            log.info("WhatsApp Cloud API credentials not configured. Mocking send with messageId: {}", mockMessageId);
            return mockMessageId;
        }

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            String url = String.format("https://graph.facebook.com/%s/%s/messages", apiVersion, phoneNumberId);
            HttpPost post = new HttpPost(url);
            post.setHeader("Authorization", "Bearer " + accessToken);
            post.setHeader("Content-Type", "application/json");

            // Format phone number (ensure country code without leading plus)
            String cleanPhone = recipientPhone.replaceAll("[^0-9]", "");

            Map<String, Object> payload = new HashMap<>();
            payload.put("messaging_product", "whatsapp");
            payload.put("recipient_type", "individual");
            payload.put("to", cleanPhone);
            payload.put("type", "template");

            Map<String, Object> template = new HashMap<>();
            template.put("name", templateName);
            template.put("language", Map.of("code", "en"));

            List<Map<String, Object>> parameters = List.of(
                    Map.of("type", "text", "text", customerName),
                    Map.of("type", "text", "text", amcNumber),
                    Map.of("type", "text", "text", expiryDate),
                    Map.of("type", "text", "text", amount)
            );

            template.put("components", List.of(
                    Map.of("type", "body", "parameters", parameters)
            ));

            payload.put("template", template);

            String jsonPayload = objectMapper.writeValueAsString(payload);
            post.setEntity(new StringEntity(jsonPayload, ContentType.APPLICATION_JSON));

            return httpClient.execute(post, response -> {
                int status = response.getCode();
                String responseBody = new String(response.getEntity().getContent().readAllBytes(), StandardCharsets.UTF_8);

                if (status >= 200 && status < 300) {
                    JsonNode node = objectMapper.readTree(responseBody);
                    JsonNode messages = node.get("messages");
                    if (messages != null && messages.isArray() && !messages.isEmpty()) {
                        return messages.get(0).get("id").asText();
                    }
                    return "wamid.unknown";
                } else {
                    log.error("WhatsApp API error: status={}, body={}", status, responseBody);
                    throw new RuntimeException("WhatsApp API failed with status " + status + ": " + responseBody);
                }
            });
        } catch (Exception e) {
            log.error("Failed to send WhatsApp message to {}: {}", recipientPhone, e.getMessage(), e);
            throw new RuntimeException("WhatsApp dispatch failed: " + e.getMessage(), e);
        }
    }

    public boolean verifyWebhookToken(String mode, String token) {
        return "subscribe".equalsIgnoreCase(mode) && webhookVerifyToken.equals(token);
    }

    public boolean verifyWebhookSignature(String payload, String signatureHeader) {
        if (appSecret == null || appSecret.isBlank()) {
            return true; // Secret not set in local/dev
        }
        if (signatureHeader == null || !signatureHeader.startsWith("sha256=")) {
            return false;
        }

        try {
            String expectedHash = signatureHeader.substring("sha256=".length());
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(appSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKey);
            byte[] hmac = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder();
            for (byte b : hmac) {
                sb.append(String.format("%02x", b));
            }
            return MessageDigest.isEqual(sb.toString().getBytes(StandardCharsets.UTF_8), expectedHash.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            log.error("Signature verification failed: {}", e.getMessage());
            return false;
        }
    }
}
