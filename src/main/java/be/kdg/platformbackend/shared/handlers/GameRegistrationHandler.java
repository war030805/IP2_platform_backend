package be.kdg.platformbackend.shared.handlers;

import be.kdg.platformbackend.shared.api.dto.GameRegistrationEventDto;
import be.kdg.platformbackend.shop.application.GamesService;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.game.Money;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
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

        Game game = new Game(
                new GameId(gameRegistrationEventDto.id()),
                gameRegistrationEventDto.name(),
                gameRegistrationEventDto.description(),
                gameRegistrationEventDto.image(),
                gameRegistrationEventDto.genre(),
                gameRegistrationEventDto.rating(),
                gameRegistrationEventDto.status(),
                new Money(BigDecimal.valueOf(gameRegistrationEventDto.price())),
                new Money(BigDecimal.valueOf(gameRegistrationEventDto.reducedPrice())),
                gameRegistrationEventDto.link(),
                gameRegistrationEventDto.maxPlayers(),
                gameRegistrationEventDto.minPlayers()
        );
        gamesService.create(game);
    }
}
