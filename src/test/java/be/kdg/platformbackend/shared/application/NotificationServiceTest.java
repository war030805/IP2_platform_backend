package be.kdg.platformbackend.shared.application;

import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.game.GameStatus;
import be.kdg.platformbackend.shop.domain.game.Money;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class NotificationServiceTest {
    private JavaMailSender mailSender;
    private TemplateEngine templateEngine;
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        mailSender = mock(JavaMailSender.class);
        templateEngine = mock(TemplateEngine.class);
        notificationService = new NotificationService(mailSender, templateEngine);
    }

    @Test
    void sendPurchaseConfirmation_ShouldSendEmail() throws Exception {
        // Arrange
        String email = "test@example.com";
        Game game = new Game(new GameId(UUID.randomUUID()), "Test Game", "desc",
                "", List.of(), 5, GameStatus.AVAILABLE, new Money(BigDecimal.valueOf(50)),null,
                "", "",10, 5, List.of());
        MimeMessage message = mock(MimeMessage.class);

        when(mailSender.createMimeMessage()).thenReturn(message);
        when(templateEngine.process(anyString(), any(Context.class))).thenReturn("<html>test</html>");

        // Act
        notificationService.sendPurchaseConfirmation(email, List.of(game));

        // Assert
        verify(mailSender).createMimeMessage();
        verify(templateEngine).process(eq("purchase-confirmation"), any(Context.class));
        verify(mailSender).send(message);
    }
}