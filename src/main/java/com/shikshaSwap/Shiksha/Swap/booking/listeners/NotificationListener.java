package com.shikshaSwap.Shiksha.Swap.booking.listeners;

import com.shikshaSwap.Shiksha.Swap.booking.events.InquiryEvent;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class NotificationListener {
    @Autowired
    private JavaMailSender mailSender;

    @Async
    @EventListener
    public void handleBidAccepted(InquiryEvent event) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "utf-8");
            helper.setFrom(new InternetAddress("no-reply@shikshaswap.com", "Shiksha Swap Support"));
            helper.setTo(event.recipientEmail());
            String subject = event.isInstant()
                    ? "🚨 URGENT: Instant Session Request - Action Required!"
                    : "Action Required: You've been selected on ShikshaSwap!";
            helper.setSubject(subject);
            String timeLimit = event.isInstant() ? "5 MINUTES" : "2 HOURS";
            String htmlContent = String.format(
                    "<div style='font-family: Arial, sans-serif; color: #333;'>" +
                            "<h2 style='color: %s;'>%s %s!</h2>" +
                            "<p>A student has selected your bid for an <b>%s</b> session:</p>" +
                            "<div style='background: #f4f4f4; padding: 15px; border-radius: 5px;'>" +
                            "<strong>Topic:</strong> %s<br>" +
                            "<strong>Your Agreed Price:</strong> ₹%.2f" +
                            "</div>" +
                            "<p style='color: #d9534f;'><strong>⚠️ DEADLINE:</strong> You must pay the platform fee within <b>%s</b>.</p>" +
                            "<p>If not paid, this request will immediately go back to other tutors.</p>" +
                            "<br>" +
                            "<a href='https://shikshaswap.com/login' style='background: #2e6da4; color: white; padding: 10px 20px; text-decoration: none; border-radius: 5px;'>Login to Pay Now</a>" +
                            "</div>",
                    event.isInstant() ? "#d9534f" : "#2e6da4",
                    event.isInstant() ? "URGENT:" : "Congratulations",
                    event.tutorName(),
                    event.isInstant() ? "INSTANT" : "Standard",
                    event.topic(),
                    event.price(),
                    timeLimit
            );

            helper.setText(htmlContent, true);
            mailSender.send(mimeMessage);

        } catch (Exception e) {
            System.err.println("Email failed: " + e.getMessage());
        }
    }
}