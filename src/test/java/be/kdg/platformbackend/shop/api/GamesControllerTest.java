package be.kdg.platformbackend.shop.api;

import be.kdg.platformbackend.TestHelper;
import be.kdg.platformbackend.lobby.domain.Lobby;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GamesControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TestHelper testHelper;

    @AfterEach
    void tearDown() {
        testHelper.cleanUp();
    }

    @Test
    void shouldStartGameWhenPlayerAndGameExist() throws Exception {
        Game game= testHelper.createGame();
        User user= testHelper.createUser();

        var userId= user.getId();

        mockMvc.perform(
                get("/api/games/{gameId}/startGame", game.getId().id().toString())
                        .with(testHelper.getKeySecured(userId))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", matchesPattern(game.getId().id().toString())))
                .andExpect(jsonPath("$.gameUrl", matchesPattern(game.getUrlToGame())));
    }

    @Test
    void shouldNotStartGameWhenNotPlayerNotExists() throws Exception {
        var gameId= GameId.random();
        var userId= UserId.random();

        mockMvc.perform(
                        get("/api/games/{gameId}/startGame", gameId.id().toString())
                                .with(testHelper.getKeySecured(userId))
                                .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldNotStartGameWhenNotPlayerExistsAndGameNotExists() throws Exception {
        var gameId= GameId.random();
        var user= testHelper.createUser();

        mockMvc.perform(
                        get("/api/games/{gameId}/startGame", gameId.id().toString())
                                .with(testHelper.getKeySecured(user.getId()))
                                .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldNotStartGameWhenPlayerAlreadyHasLobby() throws Exception {
        var game= testHelper.createGame();
        var user= testHelper.createUser();
        testHelper.createLobby(user, game);

        mockMvc.perform(
                        get("/api/games/{gameId}/startGame", game.getId().id().toString())
                                .with(testHelper.getKeySecured(user.getId()))
                                .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }
}