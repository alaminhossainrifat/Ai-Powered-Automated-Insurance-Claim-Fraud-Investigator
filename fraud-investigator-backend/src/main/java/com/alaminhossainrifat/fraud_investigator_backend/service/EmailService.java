package com.alaminhossainrifat.fraud_investigator_backend.service;

import com.alaminhossainrifat.fraud_investigator_backend.entity.Claim;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    // Send email when claim is submitted
    public void sendClaimSubmittedEmail(Claim claim) {
        String to = claim.getUser().getEmail();
        String subject = "Claim Submitted Successfully — #" + claim.getId();
        String body = "Dear " + claim.getUser().getName() + ",\n\n" +
                "Your insurance claim has been submitted successfully.\n\n" +
                "Claim Details:\n" +
                "Claim ID     : #" + claim.getId() + "\n" +
                "Vehicle No   : " + claim.getVehicleNumber() + "\n" +
                "Accident Date: " + claim.getAccidentDate() + "\n" +
                "Location     : " + claim.getAccidentLocation() + "\n" +
                "Status       : " + claim.getStatus() + "\n\n" +
                "Our team will review your claim shortly.\n\n" +
                "Regards,\n" +
                "Insurance Fraud Investigator Team";

        sendEmail(to, subject, body);
    }

    // Send email when claim status changes
    public void sendClaimStatusUpdateEmail(Claim claim) {
        String to = claim.getUser().getEmail();
        String subject = "Claim Status Updated — #" + claim.getId();

        String statusMessage = switch (claim.getStatus()) {
            case APPROVED -> "Congratulations! Your claim has been APPROVED.";
            case REJECTED -> "We regret to inform you that your claim has been REJECTED.";
            case REVIEW -> "Your claim requires MANUAL REVIEW by our investigators.";
            default -> "Your claim status has been updated to: " + claim.getStatus();
        };

        String body = "Dear " + claim.getUser().getName() + ",\n\n" +
                statusMessage + "\n\n" +
                "Claim ID : #" + claim.getId() + "\n" +
                "Status   : " + claim.getStatus() + "\n\n" +
                "For any queries, please contact our support team.\n\n" +
                "Regards,\n" +
                "Insurance Fraud Investigator Team";

        sendEmail(to, subject, body);
    }

    // Core send method
    private void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        sendEmail(message);
    }

    private void sendEmail(SimpleMailMessage message) {
        try {
            mailSender.send(message);
        } catch (Exception e) {
            // Log error but don't crash the main flow
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }
}