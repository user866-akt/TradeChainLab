package com.tradechainlab.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendConfirmationEmail(String to, String username, String token) {
        String confirmationUrl = "http://localhost:8080/confirm?token=" + token;
        String htmlContent = String.format("""
            <!DOCTYPE html>
            <html>
            <head><style>
                body { font-family: Arial, sans-serif; }
                .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                .header { background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); 
                         color: white; padding: 20px; text-align: center; }
                .content { padding: 20px; background: #f9f9f9; }
                .button { display: inline-block; padding: 12px 24px; background: #4CAF50; 
                         color: white; text-decoration: none; border-radius: 5px; }
                .footer { text-align: center; padding: 20px; color: #666; font-size: 12px; }
            </style></head>
            <body>
                <div class="container">
                    <div class="header"><h2>Welcome to TradeChainLab!</h2></div>
                    <div class="content">
                        <p>Hello <strong>%s</strong>,</p>
                        <p>Please confirm your email by clicking the button below:</p>
                        <p style="text-align: center;">
                            <a href="%s" class="button">Confirm Email</a>
                        </p>
                        <p>Or copy this link: <br>%s</p>
                        <hr><p>If you didn't create an account, please ignore this email.</p>
                    </div>
                    <div class="footer"><p>© 2026 TradeChainLab. All rights reserved.</p></div>
                </div>
            </body>
            </html>
            """, username, confirmationUrl, confirmationUrl);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("Confirm your registration - TradeChainLab");
            helper.setText(htmlContent, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            log.error("Failed to send email to: {}", to, e);
            throw new RuntimeException("Failed to send confirmation email", e);
        }
    }
}