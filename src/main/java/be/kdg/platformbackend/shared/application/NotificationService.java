package be.kdg.platformbackend.shared.application;

import be.kdg.platformbackend.shop.domain.game.Game;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.List;

import static be.kdg.platformbackend.shop.domain.purchase.Purchase.calculateTotalPrice;

@Service
public class NotificationService {
    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    public NotificationService(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }


    public void sendPurchaseConfirmation(String toEmail, List<Game> games) {

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject("Confirmation of your order at Vapor Gaming!");

            var total = calculateTotalPrice(games);

            Context context = new Context();
            context.setVariable("games", games);
            context.setVariable("total", total.amount());

            String htmlContent = templateEngine.process("purchase-confirmation", context);

            helper.setText(htmlContent, true);

            mailSender.send(message);

        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
}
