package in.amcreminder.service;

import java.util.List;

public interface EmailService {
    String sendMessage(List<String> emailIds, String subject, String body);

    String sendMessage(List<String> to, List<String> cc, List<String> bcc, String subject, String body);

    String sendMessageWithAttachment(List<String> emailIds, String subject, String body, byte[] fileContent, String fileName, String mimeType);
}
