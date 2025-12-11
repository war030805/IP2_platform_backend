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

}