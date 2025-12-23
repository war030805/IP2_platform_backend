package be.kdg.platformbackend.shop.application;

import be.kdg.platformbackend.analytics.application.AnalyticsService;
import be.kdg.platformbackend.lobby.application.LobbyService;
import be.kdg.platformbackend.shared.application.FacadeShopAnalyticsService;
import be.kdg.platformbackend.shared.application.NotificationService;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shop.domain.GamesRepository;
import be.kdg.platformbackend.shop.domain.PurchaseRepository;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.game.GameGenre;
import be.kdg.platformbackend.shop.domain.game.GameStatus;
import be.kdg.platformbackend.shop.domain.game.Money;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.application.UserService;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.UserRepository;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievementRepository;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.thymeleaf.TemplateEngine;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class GamesServiceTest {


    private GamesRepository gamesRepository;
    private UserRepository userRepository;
    private UserAchievementRepository userAchievementRepository;
    private PurchaseRepository purchaseRepository;

    private UserService userService;
    private PurchaseService purchaseService;
    private NotificationService notificationService;
    private LobbyService lobbyService;
    private FacadeShopAnalyticsService facadeShopAnalyticsService;



    private GamesService gamesService;

    private List<GameGenre> genres;

    @BeforeEach
    void setUp() {
        gamesRepository = mock(GamesRepository.class);
        userRepository = mock(UserRepository.class);
        userAchievementRepository = mock(UserAchievementRepository.class);
        purchaseRepository= mock(PurchaseRepository.class);

        facadeShopAnalyticsService= mock(AnalyticsService.class);

        userService= new UserService(
                userRepository,
                userAchievementRepository
        );

        purchaseService= new PurchaseService(
                purchaseRepository,
                facadeShopAnalyticsService
        );



        JavaMailSender mailSender = mock(JavaMailSender.class);
        TemplateEngine templateEngine = mock(TemplateEngine.class);



        MimeMessage mimeMessage = new JavaMailSenderImpl().createMimeMessage();
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        when(templateEngine.process(anyString(), any())).thenReturn("dummy-html");

        notificationService = new NotificationService(
                mailSender,
                templateEngine
        );


        gamesService = new GamesService(
                gamesRepository,
                userService,
                purchaseService,
                notificationService
        );
        genres = List.of(GameGenre.values());

    }

    // Get All Games
    @Test
    void getAllGames_ShouldReturnAllGames() {
        // Arrange
        Game game1 = new Game(new GameId(UUID.randomUUID()), "Game 1", "blablabla", "", genres,
                5, GameStatus.AVAILABLE, new Money(BigDecimal.valueOf(10)),null, "", "",10, 5, List.of());
        Game game2 = new Game(new GameId(UUID.randomUUID()), "Game 2", "blablabla", "", genres, 2,
                GameStatus.AVAILABLE, new Money(BigDecimal.valueOf(99.99)),new Money(BigDecimal.valueOf(69.99)),"", "",10, 2, List.of());
        when(gamesRepository.findAllGames()).thenReturn(List.of(game1, game2));

        // Act
        List<Game> result = gamesService.getAllGames();

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.contains(game1));
        assertTrue(result.contains(game2));
    }

    //Find game by id
    @Test
    void findGameById_ShouldReturnGame_WhenFound() {
        // Arrange
        UUID gameId = UUID.randomUUID();
        Game game = new Game(new GameId(UUID.randomUUID()), "Game 1",
                "blablabla", "", genres, 5, GameStatus.AVAILABLE,
                new Money(BigDecimal.valueOf(10)),null,"", "",10, 5, List.of());
        when(gamesRepository.findById(gameId)).thenReturn(Optional.of(game));

        // Act
        Game result = gamesService.findGameById(new GameId(gameId));

        // Assert
        assertEquals(game, result);
    }

    @Test
    void findGameById_ShouldThrowNotFound_WhenNotFound() {
        // Arrange
        UUID gameId = UUID.randomUUID();
        when(gamesRepository.findById(gameId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> gamesService.findGameById(new GameId(gameId)));
    }

    //complete a purchase
    @Test
    void completePurchase_ShouldCompletePurchaseSuccessfully() {
        // Arrange
        UUID purchaseId = UUID.randomUUID();
        String email = "test@example.com";
        UUID gameId = UUID.randomUUID();

        User user = new User(new UserId(UUID.randomUUID()), "testName","testName","test@example.com","hi, I'm your test person",1, 10, UserStatus.OFFLINE, LocalDateTime.MIN);

        Game game = new Game(new GameId(UUID.randomUUID()), "Game 1",
                "blablabla", "", genres, 5, GameStatus.AVAILABLE,
                new Money(BigDecimal.valueOf(10)),null,"", "",10, 5, List.of());

        when(userRepository.findByUserEmail(email)).thenReturn(Optional.of(user));
        when(userService.findByUserEmailOptional(email)).thenReturn(Optional.of(user));
        when(gamesRepository.findById(gameId)).thenReturn(Optional.of(game));
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        // Act
        var purchase=gamesService.completePurchase(purchaseId, email, List.of(gameId));

        // Assert
        verify(purchaseRepository).save(purchase);
    }

    @Test
    void completePurchase_ShouldThrowNotFound_WhenUserNotFound() {
        // Arrange
        UUID purchaseId = UUID.randomUUID();
        String email = "notfound@example.com";
        UUID gameId = UUID.randomUUID();

        when(userService.findByUserEmailOptional(email)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class,
                () -> gamesService.completePurchase(purchaseId, email, List.of(gameId)));
    }
}