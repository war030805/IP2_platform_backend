package be.kdg.platformbackend.shop.api;

import be.kdg.platformbackend.TestHelper;
import be.kdg.platformbackend.shop.domain.game.GameGenre;
import be.kdg.platformbackend.shop.domain.game.GameStatus;
import be.kdg.platformbackend.shop.domain.game.Money;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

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
    void shouldGetAllAchievementsByGameId() throws Exception {
        // Arrange
        var game = testHelper.createGame();
        var otherGame = testHelper.createGame("testGame", "testing desc", "http://test.com", List.of(GameGenre.ADVENTURE), 5, GameStatus.AVAILABLE, new Money(BigDecimal.valueOf(10)), new Money(BigDecimal.valueOf(0)), "http://", "http://", 2, 2);

        testHelper.createAchievement(game, "Explorer", "Find 10 locations", 100, 10);
        testHelper.createAchievement(game, "Warrior", "Kill 50 enemies", 50, 20);
        testHelper.createAchievement(otherGame, "Should not appear", "Other game ach", 10, 5);

        // Act & Assert
        mockMvc.perform(
                        get("/api/games/{gameId}/achievements", game.getId().id())
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[?(@.name == 'Explorer')].description").value("Find 10 locations"))
                .andExpect(jsonPath("$[?(@.name == 'Warrior')].points").value(20))
                .andExpect(jsonPath("$[?(@.name == 'Should not appear')]").doesNotExist());
    }

    @Test
    void shouldReturnNotFoundWhenGettingAchievementsForNonExistentGame() throws Exception {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();

        // Act & Assert
        mockMvc.perform(
                        get("/api/games/{gameId}/achievements", nonExistentId)
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Nested
    class GetRecommendations{

        @Test
        void shouldGetRecommendations() throws Exception {
            // Arrange
            var games = testHelper.createRandomGamesWithGameGenres(500,GameGenre.values().length);

            var user= testHelper.createRandomUserWithOwnedGamesWithHoursPlayed(games.stream()
                    .limit(10).toList());


            // Act & Assert
            mockMvc.perform(
                            get("/api/games/reccomendations")
                                    .with(testHelper.getKeySecured(user.getId()))
                                    .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk());
        }
    }


}