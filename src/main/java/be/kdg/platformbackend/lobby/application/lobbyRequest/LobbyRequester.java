package be.kdg.platformbackend.lobby.application.lobbyRequest;

import be.kdg.platformbackend.library.api.dto.GameStart;
import be.kdg.platformbackend.lobby.api.dto.UserLobbyDto;
import be.kdg.platformbackend.lobby.domain.LobbyException;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.user.domain.User;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.UUID;

@Component
public class LobbyRequester {

    private final RestClient restClient;

    public LobbyRequester(RestClient.Builder builder) {
        this.restClient = builder.build();
    }


    public GameStart requestToMakeGame(Game game, User host, List<User> members, int botCount, Jwt token) {
        GameStart gameStart;

        if (game.getBackendStartUrl() != null) {
            gameStart = restClient.post()
                    .uri(game.getBackendStartUrl())
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .headers(headers -> headers.setBearerAuth(token.getTokenValue()))
                    .body(new GameStart(
                            game.getId().id(),
                            UserLobbyDto.fromUser(host),
                            members.stream()
                                    .map(UserLobbyDto::fromUser)
                                    .toList(),
                            botCount,
                            null))
                    .retrieve()
                    .body(GameStart.class);
        } else {
            String randomId = UUID.randomUUID().toString();

            gameStart = new GameStart(
                    game.getId().id(),
                    UserLobbyDto.fromUser(host),
                    members.stream()
                            .map(UserLobbyDto::fromUser)
                            .toList(),
                    botCount,
                    randomId
            );
        }

        if (gameStart==null) {
            throw new LobbyException("could not start game");
        }
        String gameUrl = game.getFrontendStartUrl() + "/" + gameStart.urlFrontEnd();

        return new GameStart(
                gameStart.gameId(),
                gameStart.host(),
                gameStart.members(),
                botCount,
                gameUrl
        );
    }

}
