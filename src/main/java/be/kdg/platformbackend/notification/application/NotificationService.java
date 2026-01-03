package be.kdg.platformbackend.notification.application;

import be.kdg.platformbackend.lobby.domain.Lobby;
import be.kdg.platformbackend.notification.domain.Notification;
import be.kdg.platformbackend.notification.domain.NotificationId;
import be.kdg.platformbackend.notification.domain.NotificationType;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.user.domain.User;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.List;
import java.util.UUID;

import static be.kdg.platformbackend.shop.domain.purchase.Purchase.calculateTotalPrice;

@Slf4j
@Service
public class NotificationService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${frontend.port}")
    private String frontendUrl;

    public NotificationService(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    public void sendPurchaseConfirmation(User user, List<Game> games) {
        if (user.wantsToBeMailed()) {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

                helper.setTo(user.getEmail());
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

        if (user.wantsToBeNotifiedByPlatform()) {
            sendApplicationMessage(
                    user,
                    "You successfully purchased " + games.size() + " game(s).",
                    NotificationType.SYSTEM
            );
        }
    }

    public void sendFriendRequest(User friendRequestSender, User friendRequestReceiver) {
        if (friendRequestReceiver.wantsToBeMailed()) {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

                helper.setTo(friendRequestReceiver.getEmail());
                helper.setSubject(friendRequestSender.getDisplayName() + "sent you a friend request!");

                Context context = new Context();
                context.setVariable("friendName", friendRequestSender.getDisplayName());
                var friendPageUrl = frontendUrl + "/friends";
                context.setVariable("friendsPageUrl", friendPageUrl);

                String htmlContent = templateEngine.process("sent-friend-request", context);

                helper.setText(htmlContent, true);

                mailSender.send(message);

            } catch (MessagingException e) {
                e.printStackTrace();
            }
        }

        if (friendRequestReceiver.wantsToBeNotifiedByPlatform()) {
            sendApplicationMessage(
                    friendRequestReceiver,
                    friendRequestSender.getDisplayName() + " sent you a friend request.",
                    NotificationType.FRIEND
            );
        }
    }


    public void acceptedFriendship(User friendRequestSender, User friendRequestReceiver) {
        if (friendRequestSender.wantsToBeMailed()) {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

                helper.setTo(friendRequestSender.getEmail());
                helper.setSubject(friendRequestReceiver.getDisplayName() + "accepted your friend request!");

                Context context = new Context();
                context.setVariable("friendName", friendRequestReceiver.getDisplayName());
                var userPageUrl = frontendUrl;
                context.setVariable("userPageUrl", userPageUrl);

                String htmlContent = templateEngine.process("accepted-friend-request", context);

                helper.setText(htmlContent, true);

                mailSender.send(message);

            } catch (MessagingException e) {
                e.printStackTrace();
            }
        }

        if (friendRequestSender.wantsToBeNotifiedByPlatform()) {
            sendApplicationMessage(
                    friendRequestSender,
                    friendRequestReceiver.getDisplayName() + " accepted your friend request.",
                    NotificationType.FRIEND
            );
        }
    }

    public void sendLobbyInvite(User inviter, User invited, Lobby lobby, Game game) {
        if (invited.wantsToBeMailed()) {

            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

                helper.setTo(invited.getEmail());
                helper.setSubject(inviter.getDisplayName() + "invited you to a game");

                Context context = new Context();
                context.setVariable("inviterName", inviter.getDisplayName());
                context.setVariable("gameName", game.getName());

                context.setVariable("lobbyUrl", frontendUrl + "/lobby/invite/" + lobby.getId());

                String htmlContent = templateEngine.process("lobby-invite-request", context);

                helper.setText(htmlContent, true);

                mailSender.send(message);

            } catch (MessagingException e) {
                log.error(e.getMessage(), e);
            }
        }

        if (invited.wantsToBeNotifiedByPlatform()) {
            sendApplicationMessage(
                    invited,
                    inviter.getDisplayName() + " invited you to play " + game.getName() + ".",
                    NotificationType.GAME
            );
        }
    }

    private void sendApplicationMessage(User user, String message, NotificationType type){
        var notification = new Notification(new NotificationId(UUID.randomUUID()),message, type);
        user.addNotification(notification);
    }
}
