package be.kdg.platformbackend.shared.application;

import be.kdg.platformbackend.UnitTestHelper;
import be.kdg.platformbackend.lobby.domain.Lobby;
import be.kdg.platformbackend.notification.application.NotificationService;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.game.GameStatus;
import be.kdg.platformbackend.shop.domain.game.Money;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.NotificationPreference;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class NotificationServiceTest {
    private JavaMailSender mailSender;
    private TemplateEngine templateEngine;
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        // Arrange common dependencies
        mailSender = mock(JavaMailSender.class);
        templateEngine = mock(TemplateEngine.class);
        notificationService = new NotificationService(mailSender, templateEngine);
    }

    @Test
    void sendPurchaseConfirmation_ShouldSendEmail() throws Exception {
        // Arrange
        User user = new User(new UserId(UUID.randomUUID()), "testuser", "test", "test@example.com", "bio", 1, 100,
                UserStatus.OFFLINE, null, NotificationPreference.EMAIL);
        Game game = new Game(new GameId(UUID.randomUUID()), "Test Game", "desc",
                "", List.of(), 5, GameStatus.AVAILABLE, new Money(BigDecimal.valueOf(50)), null,
                "", "", 10, 5, List.of());
        MimeMessage message = mock(MimeMessage.class);

        when(mailSender.createMimeMessage()).thenReturn(message);
        when(templateEngine.process(anyString(), any(Context.class))).thenReturn("<html>test</html>");

        // Act
        notificationService.sendPurchaseConfirmation(user, List.of(game));

        // Assert
        verify(mailSender).createMimeMessage();
        verify(templateEngine).process(eq("purchase-confirmation"), any(Context.class));
        verify(mailSender).send(message);
    }

    @Test
    void sendPurchaseConfirmation_ShouldCreatePlatformNotification_WhenPreferencePlatform() {
        // Arrange
        User user = new User(
                new UserId(UUID.randomUUID()),
                "testuser",
                "test",
                "test@example.com",
                "bio",
                1,
                100,
                UserStatus.OFFLINE,
                null,
                NotificationPreference.PLATFORM
        );

        Game game = new Game(
                new GameId(UUID.randomUUID()),
                "Test Game",
                "desc",
                "",
                List.of(),
                5,
                GameStatus.AVAILABLE,
                new Money(BigDecimal.valueOf(50)),
                null,
                "",
                "",
                10,
                5,
                List.of()
        );

        // Act
        notificationService.sendPurchaseConfirmation(user, List.of(game));

        // Assert
        assertEquals(1, user.getNotifications().size());
        assertTrue(
                user.getNotifications()
                        .get(0)
                        .getMessage()
                        .contains("You successfully purchased")
        );

        verify(mailSender, never()).send(any(MimeMessage.class));
    }

    @Test
    void sendPurchaseConfirmation_ShouldNotSend_WhenPreferenceNotEmail() {
        // Arrange
        User user = new User(new UserId(UUID.randomUUID()), "testuser", "test", "test@example.com", "bio", 1, 100,
                UserStatus.OFFLINE, null, NotificationPreference.PLATFORM);
        Game game = new Game(new GameId(UUID.randomUUID()), "Test Game", "desc",
                "", List.of(), 5, GameStatus.AVAILABLE, new Money(BigDecimal.valueOf(50)), null,
                "", "", 10, 5, List.of());

        // Act
        notificationService.sendPurchaseConfirmation(user, List.of(game));

        // Assert
        verify(mailSender, never()).send(any(MimeMessage.class));
        verify(templateEngine, never()).process(anyString(), any(Context.class));
    }

    @Test
    void sendFriendRequest_ShouldSendEmail() throws Exception {
        // Arrange
        User sender = new User(new UserId(UUID.randomUUID()), "sender", "Sender", "sender@example.com",
                "bio", 1, 100, UserStatus.OFFLINE, null, NotificationPreference.EMAIL);
        User receiver = new User(new UserId(UUID.randomUUID()), "receiver", "Receiver", "receiver@example.com",
                "bio", 1, 100, UserStatus.OFFLINE, null, NotificationPreference.EMAIL);
        MimeMessage message = mock(MimeMessage.class);

        when(mailSender.createMimeMessage()).thenReturn(message);
        when(templateEngine.process(anyString(), any(Context.class))).thenReturn("<html>friend request</html>");

        // Act
        notificationService.sendFriendRequest(sender, receiver);

        // Assert
        verify(mailSender).createMimeMessage();
        verify(templateEngine).process(eq("sent-friend-request"), any(Context.class));
        verify(mailSender).send(message);
    }

    @Test
    void sendFriendRequest_ShouldCreatePlatformNotification_WhenPreferencePlatform() {
        // Arrange
        User sender = new User(
                new UserId(UUID.randomUUID()),
                "sender",
                "Sender",
                "sender@example.com",
                "bio",
                1,
                100,
                UserStatus.OFFLINE,
                null,
                NotificationPreference.EMAIL
        );

        User receiver = new User(
                new UserId(UUID.randomUUID()),
                "receiver",
                "Receiver",
                "receiver@example.com",
                "bio",
                1,
                100,
                UserStatus.OFFLINE,
                null,
                NotificationPreference.PLATFORM
        );

        // Act
        notificationService.sendFriendRequest(sender, receiver);

        // Assert
        assertEquals(1, receiver.getNotifications().size());
        assertTrue(
                receiver.getNotifications()
                        .get(0)
                        .getMessage()
                        .contains("sent you a friend request")
        );

        verify(mailSender, never()).send(any(MimeMessage.class));
    }


    @Test
    void sendFriendRequest_ShouldNotSend_WhenPreferenceNotEmail() {
        // Arrange
        User sender = new User(new UserId(UUID.randomUUID()), "sender", "Sender", "sender@example.com",
                "bio", 1, 100, UserStatus.OFFLINE, null, NotificationPreference.EMAIL);
        User receiver = new User(new UserId(UUID.randomUUID()), "receiver", "Receiver", "receiver@example.com",
                "bio", 1, 100, UserStatus.OFFLINE, null, NotificationPreference.NONE);

        // Act
        notificationService.sendFriendRequest(sender, receiver);

        // Assert
        verify(mailSender, never()).send(any(MimeMessage.class));
        verify(templateEngine, never()).process(anyString(), any(Context.class));
    }

    @Test
    void acceptedFriendship_ShouldSendEmail() throws Exception {
        // Arrange
        User sender = new User(new UserId(UUID.randomUUID()), "sender", "Sender", "sender@example.com",
                "bio", 1, 100, UserStatus.OFFLINE, null, NotificationPreference.EMAIL);
        User receiver = new User(new UserId(UUID.randomUUID()), "receiver", "Receiver", "receiver@example.com",
                "bio", 1, 100, UserStatus.OFFLINE, null, NotificationPreference.EMAIL);
        MimeMessage message = mock(MimeMessage.class);

        when(mailSender.createMimeMessage()).thenReturn(message);
        when(templateEngine.process(anyString(), any(Context.class))).thenReturn("<html>accepted friend</html>");

        // Act
        notificationService.acceptedFriendship(sender, receiver);

        // Assert
        verify(mailSender).createMimeMessage();
        verify(templateEngine).process(eq("accepted-friend-request"), any(Context.class));
        verify(mailSender).send(message);
    }

    @Test
    void acceptedFriendship_ShouldCreatePlatformNotification_WhenPreferencePlatform() {
        // Arrange
        User sender = new User(
                new UserId(UUID.randomUUID()),
                "sender",
                "Sender",
                "sender@example.com",
                "bio",
                1,
                100,
                UserStatus.OFFLINE,
                null,
                NotificationPreference.PLATFORM
        );

        User receiver = new User(
                new UserId(UUID.randomUUID()),
                "receiver",
                "Receiver",
                "receiver@example.com",
                "bio",
                1,
                100,
                UserStatus.OFFLINE,
                null,
                NotificationPreference.EMAIL
        );

        // Act
        notificationService.acceptedFriendship(sender, receiver);

        // Assert
        assertEquals(1, sender.getNotifications().size());
        assertTrue(
                sender.getNotifications()
                        .get(0)
                        .getMessage()
                        .contains("accepted your friend request")
        );
    }


    @Test
    void acceptedFriendship_ShouldNotSend_WhenPreferenceNotEmail() {
        // Arrange
        User sender = new User(new UserId(UUID.randomUUID()), "sender", "Sender", "sender@example.com",
                "bio", 1, 100, UserStatus.OFFLINE, null, NotificationPreference.NONE);
        User receiver = new User(new UserId(UUID.randomUUID()), "receiver", "Receiver", "receiver@example.com",
                "bio", 1, 100, UserStatus.OFFLINE, null, NotificationPreference.EMAIL);

        // Act
        notificationService.acceptedFriendship(sender, receiver);

        // Assert
        verify(mailSender, never()).send(any(MimeMessage.class));
        verify(templateEngine, never()).process(anyString(), any(Context.class));
    }

    @Test
    void sendLobbyInvite_ShouldSendEmail() throws Exception {
        // Arrange
        User inviter = new User(new UserId(UUID.randomUUID()), "inviter", "Inviter", "inviter@example.com",
                "bio", 1, 100, UserStatus.OFFLINE, null, NotificationPreference.EMAIL);
        User invited = new User(new UserId(UUID.randomUUID()), "invited", "Invited", "invited@example.com",
                "bio", 1, 100, UserStatus.OFFLINE, null, NotificationPreference.EMAIL);
        Game game = new Game(new GameId(UUID.randomUUID()), "Game", "desc",
                "", List.of(), 5, GameStatus.AVAILABLE, new Money(BigDecimal.valueOf(50)), null,
                "", "", 10, 5, List.of());
        Lobby lobby = UnitTestHelper.createAwaitingPublicLobby(inviter, game);
        MimeMessage message = mock(MimeMessage.class);

        when(mailSender.createMimeMessage()).thenReturn(message);
        when(templateEngine.process(anyString(), any(Context.class))).thenReturn("<html>lobby invite</html>");

        // Act
        notificationService.sendLobbyInvite(inviter, invited, lobby, game);

        // Assert
        verify(mailSender).createMimeMessage();
        verify(templateEngine).process(eq("lobby-invite-request"), any(Context.class));
        verify(mailSender).send(message);
    }

    @Test
    void sendLobbyInvite_ShouldCreatePlatformNotification_WhenPreferencePlatform() {
        // Arrange
        User inviter = new User(
                new UserId(UUID.randomUUID()),
                "inviter",
                "Inviter",
                "inviter@example.com",
                "bio",
                1,
                100,
                UserStatus.OFFLINE,
                null,
                NotificationPreference.EMAIL
        );

        User invited = new User(
                new UserId(UUID.randomUUID()),
                "invited",
                "Invited",
                "invited@example.com",
                "bio",
                1,
                100,
                UserStatus.OFFLINE,
                null,
                NotificationPreference.PLATFORM
        );

        Game game = new Game(
                new GameId(UUID.randomUUID()),
                "Game",
                "desc",
                "",
                List.of(),
                5,
                GameStatus.AVAILABLE,
                new Money(BigDecimal.valueOf(50)),
                null,
                "",
                "",
                10,
                5,
                List.of()
        );

        Lobby lobby = UnitTestHelper.createAwaitingPublicLobby(inviter, game);

        // Act
        notificationService.sendLobbyInvite(inviter, invited, lobby, game);

        // Assert
        assertEquals(1, invited.getNotifications().size());
        assertTrue(
                invited.getNotifications()
                        .get(0)
                        .getMessage()
                        .contains("invited you to play")
        );
    }


    @Test
    void sendLobbyInvite_ShouldNotSend_WhenPreferenceNotEmail() {
        // Arrange
        User inviter = new User(new UserId(UUID.randomUUID()), "inviter", "Inviter", "inviter@example.com",
                "bio", 1, 100, UserStatus.OFFLINE, null, NotificationPreference.EMAIL);
        User invited = new User(new UserId(UUID.randomUUID()), "invited", "Invited", "invited@example.com",
                "bio", 1, 100, UserStatus.OFFLINE, null, NotificationPreference.NONE);
        Game game = new Game(new GameId(UUID.randomUUID()), "Game", "desc",
                "", List.of(), 5, GameStatus.AVAILABLE, new Money(BigDecimal.valueOf(50)), null,
                "", "", 10, 5, List.of());
        Lobby lobby = UnitTestHelper.createAwaitingPublicLobby(inviter, game);

        // Act
        notificationService.sendLobbyInvite(inviter, invited, lobby, game);

        // Assert
        verify(mailSender, never()).send(any(MimeMessage.class));
        verify(templateEngine, never()).process(anyString(), any(Context.class));
    }
}
