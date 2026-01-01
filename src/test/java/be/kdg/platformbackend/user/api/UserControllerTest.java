package be.kdg.platformbackend.user.api;

import be.kdg.platformbackend.TestHelper;
import be.kdg.platformbackend.user.api.dto.UserDto;
import be.kdg.platformbackend.user.domain.ProfileVisibility;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.shaded.com.fasterxml.jackson.core.type.TypeReference;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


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
        User otherUser = testHelper.createUser("B", "OtherUser", "Other User", "bio",1,10,UserStatus.ONLINE, LocalDateTime.now());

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

        testHelper.createUserAchievement(user, achievement, 100);

        // Act & Assert
        mockMvc.perform(
                        get("/api/users/{gameId}/userAchievements", game.getId().id())
                                .with(testHelper.getKeySecured(user.getId()))
                                .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(achievement.getId().id().toString()))
                .andExpect(jsonPath("$[0].currentProgress").value(100))
                .andExpect(jsonPath("$[0].unlockedAt").exists());
    }

    @Test
    void shouldGetOnlyOwnAchievementWhenMultipleUsersExist() throws Exception {
        // Arrange
        var game = testHelper.createGame();
        var user1 = testHelper.createUser();
        var user2 = testHelper.createUser("user2", "name2", "mail2", "bio", 1, 10,UserStatus.ONLINE, LocalDateTime.now());
        var achievement = testHelper.createAchievement(game, "name1", "des1", 100, 10);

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
                .andExpect(jsonPath("$[0].id").value(achievement.getId().id().toString()));
    }

    @Nested
    class GetUserAchievements {
        @Test
        public void shouldGetAllAchievementsWhenOwnerIsAskerAndIsPrivate() throws Exception {
            // Arrange
            var game1= testHelper.createRandomGame();
            var game2= testHelper.createRandomGame();

            var achievement1game1= testHelper.createRandomAchievement(game1);
            var achievement2game1= testHelper.createRandomAchievement(game1);

            var achievement1game2= testHelper.createRandomAchievement(game2);


            //statistics, achievements, progression
            var visStatistics= ProfileVisibility.PUBLIC;
            var visAchievements= ProfileVisibility.PRIVATE;
            var visProgression= ProfileVisibility.PUBLIC;
            var user= testHelper.createRandomUser(visStatistics, visAchievements, visProgression);

            testHelper.createRandomUserAchievement(user, achievement1game1);
            testHelper.createRandomUserAchievement(user, achievement2game1);

            testHelper.createRandomUserAchievement(user, achievement1game2);

            // Act & Assert
            mockMvc.perform(
                            get("/api/users/{asked}/allUserAchievements", user.getId().id().toString())
                                    .with(testHelper.getKeySecured(user.getId()))
                                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(3));
        }

        @Test
        public void shouldGetAllAchievementsWhenAreFriendsAndFriendsOnly() throws Exception {
            // Arrange
            var game1= testHelper.createRandomGame();
            var game2= testHelper.createRandomGame();

            var achievement1game1= testHelper.createRandomAchievement(game1);
            var achievement2game1= testHelper.createRandomAchievement(game1);

            var achievement1game2= testHelper.createRandomAchievement(game2);

            var visStatistics= ProfileVisibility.PUBLIC;
            var visAchievements= ProfileVisibility.FRIENDS_ONLY;
            var visProgression= ProfileVisibility.PUBLIC;
            var asked= testHelper.createRandomUser(visStatistics, visAchievements, visProgression);

            var asker = testHelper.createRandomUser();

            testHelper.createFriendship(asked, asker);

            testHelper.createRandomUserAchievement(asked, achievement1game1);
            testHelper.createRandomUserAchievement(asked, achievement2game1);

            testHelper.createRandomUserAchievement(asked, achievement1game2);

            // Act & Assert
            mockMvc.perform(
                            get("/api/users/{asked}/allUserAchievements", asked.getId().id().toString())
                                    .with(testHelper.getKeySecured(asker.getId()))
                                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(3));
        }

        @Test
        public void shouldGetNoAchievementsWhenAreFriendsAndPrivate() throws Exception {
            // Arrange
            var game1= testHelper.createRandomGame();
            var game2= testHelper.createRandomGame();

            var achievement1game1= testHelper.createRandomAchievement(game1);
            var achievement2game1= testHelper.createRandomAchievement(game1);

            var achievement1game2= testHelper.createRandomAchievement(game2);

            var visStatistics= ProfileVisibility.PUBLIC;
            var visAchievements= ProfileVisibility.PRIVATE;
            var visProgression= ProfileVisibility.PUBLIC;
            var asked= testHelper.createRandomUser(visStatistics, visAchievements, visProgression);

            var asker = testHelper.createRandomUser();

            testHelper.createFriendship(asked, asker);

            testHelper.createRandomUserAchievement(asked, achievement1game1);
            testHelper.createRandomUserAchievement(asked, achievement2game1);

            testHelper.createRandomUserAchievement(asked, achievement1game2);

            // Act & Assert
            mockMvc.perform(
                            get("/api/users/{asked}/allUserAchievements", asked.getId().id().toString())
                                    .with(testHelper.getKeySecured(asker.getId()))
                                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        public void shouldGetNoAchievementsWhenAreNotFriendsAndFriendsOnly() throws Exception {
            // Arrange
            var game1= testHelper.createRandomGame();
            var game2= testHelper.createRandomGame();

            var achievement1game1= testHelper.createRandomAchievement(game1);
            var achievement2game1= testHelper.createRandomAchievement(game1);

            var achievement1game2= testHelper.createRandomAchievement(game2);

            var visStatistics= ProfileVisibility.PUBLIC;
            var visAchievements= ProfileVisibility.FRIENDS_ONLY;
            var visProgression= ProfileVisibility.PUBLIC;
            var asked= testHelper.createRandomUser(visStatistics, visAchievements, visProgression);

            var asker = testHelper.createRandomUser();

            testHelper.createRandomUserAchievement(asked, achievement1game1);
            testHelper.createRandomUserAchievement(asked, achievement2game1);

            testHelper.createRandomUserAchievement(asked, achievement1game2);

            // Act & Assert
            mockMvc.perform(
                            get("/api/users/{asked}/allUserAchievements", asked.getId().id().toString())
                                    .with(testHelper.getKeySecured(asker.getId()))
                                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        public void shouldGetAllAchievementsWhenAreNotFriendsAndPrivate() throws Exception {
            // Arrange
            var game1= testHelper.createRandomGame();
            var game2= testHelper.createRandomGame();

            var achievement1game1= testHelper.createRandomAchievement(game1);
            var achievement2game1= testHelper.createRandomAchievement(game1);

            var achievement1game2= testHelper.createRandomAchievement(game2);

            var visStatistics= ProfileVisibility.PUBLIC;
            var visAchievements= ProfileVisibility.PRIVATE;
            var visProgression= ProfileVisibility.PUBLIC;
            var asked= testHelper.createRandomUser(visStatistics, visAchievements, visProgression);

            var asker = testHelper.createRandomUser();

            testHelper.createRandomUserAchievement(asked, achievement1game1);
            testHelper.createRandomUserAchievement(asked, achievement2game1);

            testHelper.createRandomUserAchievement(asked, achievement1game2);

            // Act & Assert
            mockMvc.perform(
                            get("/api/users/{asked}/allUserAchievements", asked.getId().id().toString())
                                    .with(testHelper.getKeySecured(asker.getId()))
                                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        public void shouldGetAllAchievementsWhenAreNotFriendsAndPublic() throws Exception {
            // Arrange
            var game1= testHelper.createRandomGame();
            var game2= testHelper.createRandomGame();

            var achievement1game1= testHelper.createRandomAchievement(game1);
            var achievement2game1= testHelper.createRandomAchievement(game1);

            var achievement1game2= testHelper.createRandomAchievement(game2);

            var visStatistics= ProfileVisibility.PUBLIC;
            var visAchievements= ProfileVisibility.PUBLIC;
            var visProgression= ProfileVisibility.PUBLIC;
            var asked= testHelper.createRandomUser(visStatistics, visAchievements, visProgression);

            var asker = testHelper.createRandomUser();

            testHelper.createRandomUserAchievement(asked, achievement1game1);
            testHelper.createRandomUserAchievement(asked, achievement2game1);

            testHelper.createRandomUserAchievement(asked, achievement1game2);

            // Act & Assert
            mockMvc.perform(
                            get("/api/users/{asked}/allUserAchievements", asked.getId().id().toString())
                                    .with(testHelper.getKeySecured(asker.getId()))
                                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(3));
        }

        @Test
        public void should404WhenAskerNotExists() throws Exception {
            // Arrange
            var game1= testHelper.createRandomGame();
            var game2= testHelper.createRandomGame();

            var achievement1game1= testHelper.createRandomAchievement(game1);
            var achievement2game1= testHelper.createRandomAchievement(game1);

            var achievement1game2= testHelper.createRandomAchievement(game2);

            var visStatistics= ProfileVisibility.PUBLIC;
            var visAchievements= ProfileVisibility.PRIVATE;
            var visProgression= ProfileVisibility.PUBLIC;
            var asked= testHelper.createRandomUser(visStatistics, visAchievements, visProgression);

            testHelper.createRandomUserAchievement(asked, achievement1game1);
            testHelper.createRandomUserAchievement(asked, achievement2game1);

            testHelper.createRandomUserAchievement(asked, achievement1game2);

            // Act & Assert
            mockMvc.perform(
                            get("/api/users/{asked}/allUserAchievements", asked.getId().id().toString())
                                    .with(testHelper.getKeySecured(UserId.random()))
                                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound());
        }

        @Test
        public void should404WhenAskedNotExists() throws Exception {
            // Arrange
            var asker = testHelper.createRandomUser();

            // Act & Assert
            mockMvc.perform(
                            get("/api/users/{asked}/allUserAchievements", UUID.randomUUID().toString())
                                    .with(testHelper.getKeySecured(asker.getId()))
                                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    class GetUserByUserId {
        @Test
        public void shouldGetUserWithAllDataWhenAskerIsUser() throws Exception {
            var user= testHelper.createRandomUser();

            var resultActions=mockMvc.perform(
                            get("/api/users/{asked}",user.getId().id().toString())
                                    .with(testHelper.getKeySecured(user.getId()))
                                    .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(user.getStatus().toString()))
                    .andExpect(jsonPath("$.lastSeen").value(user.getLastSeen().toString()));

            doAlWaysSameChecks(resultActions, user);
        }

        @Test
        public void shouldGetUserWithAllDataWhenAskerIsFriends() throws Exception {
            var user= testHelper.createRandomUser();
            var asker= testHelper.createRandomUser();

            testHelper.createFriendship(user, asker);

            var resultActions=mockMvc.perform(
                            get("/api/users/{asked}",user.getId().id().toString())
                                    .with(testHelper.getKeySecured(asker.getId()))
                                    .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(user.getStatus().toString()))
                    .andExpect(jsonPath("$.lastSeen").value(user.getLastSeen().toString()));

            doAlWaysSameChecks(resultActions, user);
        }

        @Test
        public void shouldGetUserWithNotAllDataWhenAskerIsNotFriends() throws Exception {
            var user= testHelper.createRandomUser();
            var asker= testHelper.createRandomUser();


            var resultActions=mockMvc.perform(
                            get("/api/users/{asked}",user.getId().id().toString())
                                    .with(testHelper.getKeySecured(asker.getId()))
                                    .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").isEmpty())
                    .andExpect(jsonPath("$.lastSeen").isEmpty());

            doAlWaysSameChecks(resultActions, user);
        }


        @Test
        public void shouldNotGetUserWhenUserNotExists() throws Exception {
            var asker= testHelper.createRandomUser();


            mockMvc.perform(
                            get("/api/users/{asked}",UUID.randomUUID().toString())
                                    .with(testHelper.getKeySecured(asker.getId()))
                                    .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isNotFound());
        }

        private void doAlWaysSameChecks(ResultActions resultActions, User user) throws Exception {
            resultActions
                    .andExpect(jsonPath("$.username").value(user.getUsername()))
                    .andExpect(jsonPath("$.displayName").value(user.getDisplayName()))
                    .andExpect(jsonPath("$.email").value(user.getEmail()))
                    .andExpect(jsonPath("$.bio").value(user.getBio()))
                    .andExpect(jsonPath("$.level").value(user.getLevel()))
                    .andExpect(jsonPath("$.totalPoints").value(user.getTotalPoints()));
        }
    }

}