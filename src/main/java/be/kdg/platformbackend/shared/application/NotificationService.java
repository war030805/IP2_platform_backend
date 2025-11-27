package be.kdg.platformbackend.shared.application;

import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.game.GameGenre;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import static be.kdg.platformbackend.shop.domain.purchase.Purchase.calculateTotalPrice;

@Service
public class NotificationService {
    private final JavaMailSender mailSender;

    public NotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }


    public void sendPurchaseConfirmation(String toEmail, List<Game> games) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject("Confirmation of your order at Vapor Gaming!");

            var total =calculateTotalPrice(games);

            String htmlContent = "<!DOCTYPE html>" +
                    "<html>" +
                    "<body style=\"font-family: Arial, sans-serif; background-color: #0A1F44; color: #ffffff; margin:0; padding:0;\">" +
                    "<div style=\"max-width:600px; margin:auto; padding:20px; background-color:#0A1F44;\">" +
                    "<h1 style=\"text-align:center; color:#ffffff;\">Thank you for your purchase!</h1>" +
                    "<p style=\"color:#ffffff;\">This is a summary of your purchase:</p>" +
                    "<table style=\"width:100%; border-collapse:collapse;\">" +
                    games.stream().map(game -> {
                        String genres = game.getGenres().stream()
                                .map(GameGenre::toString)
                                .collect(Collectors.joining(", "));
                        String priceHtml;
                        if (game.getReducedPrice().amount() != null) {
                            priceHtml = "<span style=\"text-decoration:line-through; color:#aaaaaa; margin-right:10px;\">" +
                                    "€" + game.getPrice().amount() + "</span>" +
                                    "<span style=\"color:#00FF00; font-weight:bold;\">€" + game.getReducedPrice().amount() + "</span>";
                        } else {
                            priceHtml = "<span style=\"color:#00FF00; font-weight:bold;\">€" + game.getPrice().amount() + "</span>";
                        }
                        return "<tr style=\"background-color:#142B5D; margin-bottom:10px;\">" +
                                "<td style=\"padding:10px; width:100px;\"><img src='" + game.getImage() + "' alt='" + game.getName() + "' style='width:80px; height:80px; object-fit:cover; border-radius:8px;'/></td>" +
                                "<td style='padding:10px; vertical-align:top;'>" +
                                "<h3 style='margin:0; color:#ffffff;'>" + game.getName() + "</h3>" +
                                "<p style='margin:5px 0; color:#cccccc; font-size:0.9em;'>" + game.getDescription() + "</p>" +
                                "<p style='margin:0; font-size:0.8em; color:#ffffff;'>Genres: " + genres + " | Rating: " + game.getRating() + "/5</p>" +
                                "<p style='margin-top:5px;'>" + priceHtml + "</p>" +
                                "</td></tr>";
                    }).collect(Collectors.joining("")) +
                    "</table>" +
                    "<hr style='border-color:#ffffff;'/>" +
                    "<p style='text-align:right; font-size:1.1em; color:#00FF00;'>Total: €" + total.amount() + "</p>" +
                    "<p style='margin-top:30px; font-size:0.8em; color:#aaaaaa;'>Special thanks from <b>Vapor Gaming Platform</b><br/>" +
                    "If none of these information is correct, please contact vaporgamingplatform@gmail.com 🔒</p>" +
                    "</div>" +
                    "</body>" +
                    "</html>";

            helper.setText(htmlContent, true);

            mailSender.send(message);

        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
}
