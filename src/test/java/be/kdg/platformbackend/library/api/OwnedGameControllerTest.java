package be.kdg.platformbackend.library.api;

import be.kdg.platformbackend.TestHelper;
import be.kdg.platformbackend.library.api.dto.OwnedGameViewModel;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OwnedGameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TestHelper testHelper;

    @AfterEach
    void tearDown() {
        testHelper.cleanUp();
    }

    @Nested
    class GetOwnedGameByUserIdAndGameId {
        @Test
        public void shouldGetOwnedGameWhenUserHasGame() throws Exception {
            // Arrange
            var game= testHelper.createRandomGame();
            User user= testHelper.createRandomUserWithOwnedGames(List.of(game));

            // Act & Assert
            var result=mockMvc.perform(get("/api/owned-games/{gameId}", game.getId().id().toString())
                            .with(testHelper.getKeySecured(user.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andReturn();

            String json = result.getResponse().getContentAsString();
            ObjectMapper mapper = new ObjectMapper();
            OwnedGameViewModel ownedGameViewModel = mapper.readValue(json, OwnedGameViewModel.class);

            assertEquals(game.getId().id(), ownedGameViewModel.gameDto().gameId());
            assertEquals(user.getId().id().toString(), ownedGameViewModel.userId());
        }

        @Test
        public void shouldGet404WhenUserDoesNotHaveGame() throws Exception {
            // Arrange
            User user= testHelper.createRandomUser();

            // Act & Assert
            mockMvc.perform(get("/api/owned-games/{gameId}", GameId.random().id().toString())
                            .with(testHelper.getKeySecured(user.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    class GetOwnedGameByUserId {
        @Test
        public void shouldGet4OwnedGamesWhenUserHas4Games() throws Exception {
            // Arrange
            List<Game> games= testHelper.createRandomGames(4);

            var user= testHelper.createRandomUserWithOwnedGames(games);

            // Act & Assert
            mockMvc.perform(get("/api/owned-games")
                            .with(testHelper.getKeySecured(user.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(4));
        }
    }
}