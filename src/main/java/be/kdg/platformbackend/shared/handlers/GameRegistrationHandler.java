package be.kdg.platformbackend.shared.handlers;

import be.kdg.platformbackend.shared.api.dto.GameRegistrationEventDto;
import be.kdg.platformbackend.shop.application.GamesService;
import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.game.Money;
import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class GameRegistrationHandler {
    private final GamesService gamesService;

    public GameRegistrationHandler(GamesService gamesService) {
        this.gamesService = gamesService;
    }

    @RabbitListener(queues = "#{@platformMessagingProperties.gameRegistration.queue}")
    void onNewGameRegistration(GameRegistrationEventDto gameRegistrationEventDto) {
        Optional<Game> existingGame = gamesService.findGameByNameExcludeGameId(gameRegistrationEventDto.name(), new GameId(gameRegistrationEventDto.id()));

        if (existingGame.isPresent()) {
            return;
        }

        List<Achievement> achievements =
                gameRegistrationEventDto.achievements() == null
                        ? List.of()
                        : gameRegistrationEventDto.achievements().stream()
                        .map(a -> new Achievement(
                                new AchievementId(a.id()),
                                new GameId(gameRegistrationEventDto.id()),
                                a.name(),
                                a.description(),
                                a.maxProgress(),
                                a.points(),
                                a.type()
                        ))
                        .toList();

        Game game = new Game(
                new GameId(gameRegistrationEventDto.id()),
                gameRegistrationEventDto.name(),
                gameRegistrationEventDto.description(),
                gameRegistrationEventDto.image(),
                gameRegistrationEventDto.genre(),
                gameRegistrationEventDto.rating(),
                gameRegistrationEventDto.status(),
                new Money(gameRegistrationEventDto.price()),
                new Money(gameRegistrationEventDto.reducedPrice()),
                gameRegistrationEventDto.backendUrl(),
                gameRegistrationEventDto.frontendUrl(),
                gameRegistrationEventDto.maxPlayers(),
                gameRegistrationEventDto.minPlayers(),
                achievements
        );
        gamesService.create(game);
    }
}
