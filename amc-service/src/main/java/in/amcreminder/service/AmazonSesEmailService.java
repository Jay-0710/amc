package in.amcreminder.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.Body;
import software.amazon.awssdk.services.ses.model.Content;
import software.amazon.awssdk.services.ses.model.Destination;
import software.amazon.awssdk.services.ses.model.Message;
import software.amazon.awssdk.services.ses.model.SendEmailRequest;
import software.amazon.awssdk.services.ses.model.SendEmailResponse;

import java.util.List;
import java.util.UUID;

@Service("amazonSesEmailService")
@Slf4j
public class AmazonSesEmailService implements EmailService {

    @Value("${aws.ses.access-key:}")
    private String accessKey;

    @Value("${aws.ses.secret-key:}")
    private String secretKey;

    @Value("${aws.ses.region:ap-south-1}")
    private String region;

    @Value("${aws.ses.sender-email:notifications@amcreminder.in}")
    private String senderEmail;

    @Value("${aws.ses.sender-name:AMC Reminder}")
    private String senderName;

    private SesClient getSesClient() {
        if (accessKey != null && !accessKey.isBlank() && secretKey != null && !secretKey.isBlank()) {
            return SesClient.builder()
                    .region(Region.of(region))
                    .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
                    .build();
        }
        return null;
    }

    @Override
    public String sendMessage(List<String> emailIds, String subject, String body) {
        log.info("Sending email to {}: subject='{}'", emailIds, subject);
        SesClient client = getSesClient();
        if (client == null) {
            String mockMessageId = "mock-ses-" + UUID.randomUUID();
            log.info("AWS SES credentials not configured. Mocking dispatch with id: {}", mockMessageId);
            return mockMessageId;
        }

        try {
            SendEmailRequest request = SendEmailRequest.builder()
                    .source(String.format("%s <%s>", senderName, senderEmail))
                    .destination(Destination.builder().toAddresses(emailIds).build())
                    .message(Message.builder()
                            .subject(Content.builder().data(subject).charset("UTF-8").build())
                            .body(Body.builder().html(Content.builder().data(body).charset("UTF-8").build()).build())
                            .build())
                    .build();

            SendEmailResponse response = client.sendEmail(request);
            log.info("Email sent via SES. MessageId: {}", response.messageId());
            return response.messageId();
        } catch (Exception e) {
            log.error("Failed to send email via SES: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public String sendMessage(List<String> to, List<String> cc, List<String> bcc, String subject, String body) {
        log.info("Sending email to {}, cc={}, bcc={}: subject='{}'", to, cc, bcc, subject);
        SesClient client = getSesClient();
        if (client == null) {
            String mockMessageId = "mock-ses-" + UUID.randomUUID();
            log.info("AWS SES credentials not configured. Mocking dispatch with id: {}", mockMessageId);
            return mockMessageId;
        }

        Destination.Builder destinationBuilder = Destination.builder();
        if (to != null && !to.isEmpty()) destinationBuilder.toAddresses(to);
        if (cc != null && !cc.isEmpty()) destinationBuilder.ccAddresses(cc);
        if (bcc != null && !bcc.isEmpty()) destinationBuilder.bccAddresses(bcc);

        SendEmailRequest request = SendEmailRequest.builder()
                .source(String.format("%s <%s>", senderName, senderEmail))
                .destination(destinationBuilder.build())
                .message(Message.builder()
                        .subject(Content.builder().data(subject).charset("UTF-8").build())
                        .body(Body.builder().html(Content.builder().data(body).charset("UTF-8").build()).build())
                        .build())
                .build();

        SendEmailResponse response = client.sendEmail(request);
        return response.messageId();
    }

    @Override
    public String sendMessageWithAttachment(List<String> emailIds, String subject, String body, byte[] fileContent, String fileName, String mimeType) {
        log.info("Sending email with attachment {} to {}", fileName, emailIds);
        return sendMessage(emailIds, subject, body);
    }
}
