package be.kdg.platformbackend.shared.handlers;

import be.kdg.platformbackend.shared.api.dto.GameRegistrationEvent;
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
    void onNewGameRegistration(GameRegistrationEvent gameRegistrationEvent) {
        Optional<Game> existingGame = gamesService.findGameByNameExcludeGameId(gameRegistrationEvent.getName(), new GameId(gameRegistrationEvent.getId()));

        if (existingGame.isPresent()) {
            return;
        }

        Game game = new Game(
                new GameId(gameRegistrationEvent.getId()),
                gameRegistrationEvent.getName(),
                gameRegistrationEvent.getDescription(),
                gameRegistrationEvent.getImage(),
                gameRegistrationEvent.getGenre(),
                gameRegistrationEvent.getRating(),
                gameRegistrationEvent.getStatus(),
                new Money(BigDecimal.valueOf(gameRegistrationEvent.getPrice())),
                new Money(BigDecimal.valueOf(gameRegistrationEvent.getReducedPrice())),
                gameRegistrationEvent.getLink(),
                gameRegistrationEvent.getMaxPlayers(),
                gameRegistrationEvent.getMinPlayers()
        );
        gamesService.create(game);
    }
}
