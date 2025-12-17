package com.bookstore.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {
    
    @Autowired(required = false)
    private JavaMailSender mailSender;
    
    public void sendPasswordResetEmail(String toEmail, String resetToken) {
        // For development: Log the reset token to console
        log.info("==============================================");
        log.info("PASSWORD RESET REQUEST");
        log.info("==============================================");
        log.info("Email: {}", toEmail);
        log.info("Reset Token: {}", resetToken);
        log.info("Reset URL: http://localhost:3000/reset-password?token={}", resetToken);
        log.info("Token expires in: 24 hours");
        log.info("==============================================");
        
        // Only try to send email if mailSender is configured
        if (mailSender != null) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(toEmail);
                message.setSubject("Password Reset Request");
                message.setText("To reset your password, please click the following link:\n\n" +
                        "http://localhost:3000/reset-password?token=" + resetToken + 
                        "\n\nOr use this token: " + resetToken +
                        "\n\nThis token will expire in 24 hours." +
                        "\n\nIf you did not request this, please ignore this email.");
                
                mailSender.send(message);
                log.info("✅ Password reset email successfully sent to: {}", toEmail);
            } catch (Exception e) {
                log.warn("⚠️ Failed to send email: {}", e.getMessage());
                log.warn("📝 Using console output instead. Check the logs above for the reset URL.");
            }
        } else {
            log.info("📧 Email service not configured - this is normal for development.");
            log.info("💡 Use the reset URL printed above to test password reset.");
        }
    }
}
