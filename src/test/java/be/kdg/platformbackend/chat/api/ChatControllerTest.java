package be.kdg.platformbackend.chat.api;

import be.kdg.platformbackend.TestHelper;
import be.kdg.platformbackend.chat.domain.Message;
import be.kdg.platformbackend.friends.domain.Friendship;
import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
class ChatControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TestHelper testHelper;


    @AfterEach
    void tearDown() {
        testHelper.cleanUp();
    }

    @Test
    public void shouldCreateMessage() throws Exception {
        // Arrange
        User user1 = testHelper.createRandomUser();
        var user2 = testHelper.createRandomUser();

        Friendship friendship = testHelper.createFriendship(user1, user2);

        var messageText = "hallo";

        // Act & Assert
        mockMvc.perform(post("/api/chat")
                        .with(testHelper.getKeySecured(user1.getId()))
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                     "friendshipId": "%s",
                                     "messageText": "%s"
                                }
                                """.formatted(friendship.getId().id().toString(), messageText)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.friendshipId").value(friendship.getId().id().toString()))
                .andExpect(jsonPath("$.messageText").value(messageText))
                .andExpect(jsonPath("$.sender").value(user1.getId().id().toString()));
    }

    @Test
    public void shouldNotCreateMessageWhenUserNotExists() throws Exception {
        // Arrange
        User user1 = testHelper.createRandomUser();
        var user2 = testHelper.createRandomUser();

        Friendship friendship = testHelper.createFriendship(user1, user2);

        var messageText = "hallo";

        // Act & Assert
        mockMvc.perform(post("/api/chat")
                        .with(testHelper.getKeySecured(UserId.random()))
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                     "friendshipId": "%s",
                                     "messageText": "%s"
                                }
                                """.formatted(friendship.getId().id().toString(), messageText)))
                .andDo(print())
                .andExpect(status().isNotFound());
    }


    @Test
    public void shouldNotCreateMessageWhenFriendshipNotExists() throws Exception {
        // Arrange
        User user1 = testHelper.createRandomUser();

        var messageText = "hallo";

        // Act & Assert
        mockMvc.perform(post("/api/chat")
                        .with(testHelper.getKeySecured(user1.getId()))
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                     "friendshipId": "%s",
                                     "messageText": "%s"
                                }
                                """.formatted(FriendshipId.random().id().toString(), messageText)))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldNotCreateMessageWhenSenderIsNotPartOfFriendship() throws Exception {
        // Arrange
        User user1 = testHelper.createRandomUser();
        var user2 = testHelper.createRandomUser();

        var sender = testHelper.createRandomUser();

        Friendship friendship = testHelper.createFriendship(user1, user2);

        var messageText = "hallo";

        // Act & Assert
        mockMvc.perform(post("/api/chat")
                        .with(testHelper.getKeySecured(sender.getId()))
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                     "friendshipId": "%s",
                                     "messageText": "%s"
                                }
                                """.formatted(friendship.getId().id().toString(), messageText)))
                .andDo(print())
                .andExpect(status().is5xxServerError());
    }

    @Test
    public void shouldGetAllMessages() throws Exception {
        // Arrange
        var user1 = testHelper.createRandomUser();
        var user2 = testHelper.createRandomUser();

        var friendship = testHelper.createFriendship(user1, user2);

        Message message1 = testHelper.createRandomMessage(user1, friendship, LocalDateTime.now().minusSeconds(10));
        Message message2 = testHelper.createRandomMessage(user2, friendship, LocalDateTime.now());

        // Act & Assert
        mockMvc.perform(get("/api/chat/{friendshipId}/friendship", friendship.getId().id().toString())
                        .with(testHelper.getKeySecured(user1.getId()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].messageId").value(message1.messageId().id().toString()))
                .andExpect(jsonPath("$.[0].messageText").value(message1.messageText()))
                .andExpect(jsonPath("$.[1].messageId").value(message2.messageId().id().toString()))
                .andExpect(jsonPath("$.[1].messageText").value(message2.messageText()));
    }

    @Test
    public void shouldNotGetAllMessagesWhenUserNotExists() throws Exception {
        // Arrange
        var user1 = testHelper.createRandomUser();
        var user2 = testHelper.createRandomUser();

        var friendship = testHelper.createFriendship(user1, user2);

        // Act & Assert
        mockMvc.perform(get("/api/chat/{friendshipId}/friendship", friendship.getId().id().toString())
                        .with(testHelper.getKeySecured(UserId.random()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldNotGetAllMessagesWhenFriendshipNotExists() throws Exception {
        // Arrange
        var user = testHelper.createRandomUser();

        // Act & Assert
        mockMvc.perform(get("/api/chat/{friendshipId}/friendship", UUID.randomUUID().toString())
                        .with(testHelper.getKeySecured(user.getId()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound());
    }


    @Test
    public void shouldNotGetAllMessagesWhenSenderIsNotPartOfFriendship() throws Exception {
        // Arrange
        var user1 = testHelper.createRandomUser();
        var user2 = testHelper.createRandomUser();

        var friendship = testHelper.createFriendship(user1, user2);

        var asker= testHelper.createRandomUser();

        // Act & Assert
        mockMvc.perform(get("/api/chat/{friendshipId}/friendship", friendship.getId().id().toString())
                        .with(testHelper.getKeySecured(asker.getId()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().is5xxServerError());
    }
}