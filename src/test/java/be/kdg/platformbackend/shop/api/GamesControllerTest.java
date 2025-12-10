package be.kdg.platformbackend.shop.api;

import be.kdg.platformbackend.TestHelper;
import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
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
    void shouldGet1AchievementByGameAndUserWhen1GameHas1Achievement() throws Exception {
        // Arrange
        var game = testHelper.createGame();
        var user = testHelper.createUser();

        Achievement achievement = testHelper.createAchievement(game, "name1", "des1", 100,10);

        UserAchievement userAchievement= testHelper.createUserAchievement(user, achievement, 50);

        // Act & Assert
        mockMvc.perform(
                        get("/api/games/{gameId}/userAchievements",game.getId().id().toString())
                                .with(testHelper.getKeySecured(user.getId()))
                                .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].name").value(achievement.getName()))
                .andExpect(jsonPath("$.[0].description").value(achievement.getDescription()))
                .andExpect(jsonPath("$.[0].maxProgress").value(achievement.getMaxProgress()))
                .andExpect(jsonPath("$.[0].points").value(achievement.getPoints()))
                .andExpect(jsonPath("$.[0].currentProgress").value(userAchievement.getCurrentProgress()));
    }

    @Test
    void shouldGet1AchievementByGameAndUserWhen1GameHas1AchievementAndThereAre2Users() throws Exception {
        // Arrange
        var game = testHelper.createGame();
        var user = testHelper.createUser();
        var user2 = testHelper.createUser("user2", "user2 name", "mail2","bio",1,UserStatus.ONLINE, LocalDateTime.now());

        Achievement achievement = testHelper.createAchievement(game, "name1", "des1", 100,10);

        testHelper.createUserAchievement(user2, achievement, 5);

        UserAchievement userAchievement= testHelper.createUserAchievement(user, achievement, 50);

        // Act & Assert
        mockMvc.perform(
                        get("/api/games/{gameId}/userAchievements",game.getId().id().toString())
                                .with(testHelper.getKeySecured(user.getId()))
                                .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].name").value(achievement.getName()))
                .andExpect(jsonPath("$.[0].description").value(achievement.getDescription()))
                .andExpect(jsonPath("$.[0].maxProgress").value(achievement.getMaxProgress()))
                .andExpect(jsonPath("$.[0].points").value(achievement.getPoints()))
                .andExpect(jsonPath("$.[0].currentProgress").value(userAchievement.getCurrentProgress()));
    }

    @Test
    void shouldNotGet1AchievementByGameAndUserWhenGameNotExists() throws Exception {
        // Arrange
        var user = testHelper.createUser();

        // Act & Assert
        mockMvc.perform(
                        get("/api/games/{gameId}/userAchievements", UUID.randomUUID().toString())
                                .with(testHelper.getKeySecured(user.getId()))
                                .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound());
    }
}