package be.kdg.platformbackend.user.api;

import be.kdg.platformbackend.TestHelper;
import be.kdg.platformbackend.user.domain.ProfileVisibility;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TestHelper testHelper;

    @AfterEach
    void tearDown() {
        testHelper.cleanUp();
    }

    @Test
    void shouldUpdateProfileVisibilitySettingsToPrivate() throws Exception {
        //Arrange
        User user = testHelper.createUser();
        var userId = user.getId();

        //Act & Assert
        mockMvc.perform(
                        patch("/api/users/{userId}/visibility", userId.id())
                                .with(testHelper.getKeySecured(userId))
                                .accept(MediaType.APPLICATION_JSON)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "statistics": "PRIVATE",
                                            "achievements": "PRIVATE",
                                            "progress": "PRIVATE"
                                        }
                                        """))
                .andDo(print())
                .andExpect(status().isOk());

        User updatedUser = testHelper.getUser(userId);
        assertEquals(ProfileVisibility.PRIVATE, updatedUser.getProfileVisibilitySettings().getStatistics());
        assertEquals(ProfileVisibility.PRIVATE, updatedUser.getProfileVisibilitySettings().getAchievements());
        assertEquals(ProfileVisibility.PRIVATE, updatedUser.getProfileVisibilitySettings().getProgress());
    }

    @Test
    void shouldNotUpdateProfileVisibilitySettingsWhenUserNotFound() throws Exception {
        //Arrange
        var userId = new UserId(UUID.randomUUID());

        //Act & Assert
        mockMvc.perform(
                        patch("/api/users/{userId}/visibility", userId.id())
                                .with(testHelper.getKeySecured(userId))
                                .accept(MediaType.APPLICATION_JSON)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "statistics": "PRIVATE",
                                            "achievements": "PRIVATE",
                                            "progress": "PRIVATE"
                                        }
                                        """))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldNotUpdateProfileVisibilitySettingsWhenUserIdIsNotSame() throws Exception {
        // Arrange
        User user = testHelper.createUser();
        var userId = user.getId();
        User otherUser = testHelper.createUser("B", "OtherUser", "Other User", "bio",1,UserStatus.ONLINE, LocalDateTime.now());

        // Act & Assert
        mockMvc.perform(
                        patch("/api/users/{userId}/visibility", userId.id())
                                .with(testHelper.getKeySecured(otherUser.getId()))
                                .accept(MediaType.APPLICATION_JSON)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                    {
                                        "statistics": "PRIVATE",
                                        "achievements": "PRIVATE",
                                        "progress": "PRIVATE"
                                    }
                                    """))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    @Test
    void shouldUpdateProfileVisibilitySettingsToFriendsOnly() throws Exception {
        //Arrange
        User user = testHelper.createUser();
        var userId = user.getId();

        //Act & Assert
        mockMvc.perform(
                        patch("/api/users/{userId}/visibility", userId.id())
                                .with(testHelper.getKeySecured(userId))
                                .accept(MediaType.APPLICATION_JSON)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "statistics": "FRIENDS_ONLY",
                                            "achievements": "FRIENDS_ONLY",
                                            "progress": "FRIENDS_ONLY"
                                        }
                                        """))
                .andDo(print())
                .andExpect(status().isOk());

        User updatedUser = testHelper.getUser(userId);
        assertEquals(ProfileVisibility.FRIENDS_ONLY, updatedUser.getProfileVisibilitySettings().getStatistics());
        assertEquals(ProfileVisibility.FRIENDS_ONLY, updatedUser.getProfileVisibilitySettings().getAchievements());
        assertEquals(ProfileVisibility.FRIENDS_ONLY, updatedUser.getProfileVisibilitySettings().getProgress());
    }

    @Test
    void shouldGet1AchievementByGameAndUserWhen1GameHas1Achievement() throws Exception {
        // Arrange
        var game = testHelper.createGame();
        var user = testHelper.createUser();
        var achievement = testHelper.createAchievement(game, "name1", "des1", 100, 10);

        // This creates the link directly in the DB to avoid Session conflicts
        testHelper.createUserAchievement(user, achievement, 100);

        // Act & Assert
        mockMvc.perform(
                        get("/api/users/{gameId}/userAchievements", game.getId().id())
                                .with(testHelper.getKeySecured(user.getId()))
                                .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                // Corrected: id matches the achievement ID in UserAchievementDto
                .andExpect(jsonPath("$[0].id").value(achievement.getId().id().toString()))
                .andExpect(jsonPath("$[0].currentProgress").value(100))
                .andExpect(jsonPath("$[0].unlockedAt").exists());
    }

    @Test
    void shouldGetOnlyOwnAchievementWhenMultipleUsersExist() throws Exception {
        // Arrange
        var game = testHelper.createGame();
        var user1 = testHelper.createUser();
        var user2 = testHelper.createUser("user2", "name2", "mail2", "bio", 1, UserStatus.ONLINE, LocalDateTime.now());
        var achievement = testHelper.createAchievement(game, "name1", "des1", 100, 10);

        // Setup progress for both - direct link creation
        testHelper.createUserAchievement(user1, achievement, 50);
        testHelper.createUserAchievement(user2, achievement, 5);

        // Act & Assert (authenticated as user1)
        mockMvc.perform(
                        get("/api/users/{gameId}/userAchievements", game.getId().id())
                                .with(testHelper.getKeySecured(user1.getId()))
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].currentProgress").value(50))
                // Ensure we got the right achievement ID
                .andExpect(jsonPath("$[0].id").value(achievement.getId().id().toString()));
    }

}