package be.kdg.platformbackend.shared.handlers;

import be.kdg.platformbackend.shared.api.dto.GameSessionRegisterDto;
import be.kdg.platformbackend.statistics.application.GameSessionService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class GameSessionHandler {
    private final GameSessionService gameSessionService;

    public GameSessionHandler(GameSessionService gameSessionService) {
        this.gameSessionService = gameSessionService;
    }

    @RabbitListener(queues = "#{@platformMessagingProperties.gameSession.queue}")
    public void handleGameSession(GameSessionRegisterDto gameSession) {
        gameSessionService.createGameSession(gameSession);
    }
}
