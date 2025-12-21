package be.kdg.platformbackend.chat.api;

import be.kdg.platformbackend.TestHelper;
import be.kdg.platformbackend.chat.domain.ChatType;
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
    public void shouldFCreateFriendMessage() throws Exception {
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
                                     "chatId": "%s",
                                     "messageText": "%s",
                                     "chatType": "%s"
                                }
                                """.formatted(friendship.getId().id().toString(), messageText, ChatType.FRIENDS.toString())))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.chatId").value(friendship.getId().id().toString()))
                .andExpect(jsonPath("$.messageText").value(messageText))
                .andExpect(jsonPath("$.sender").value(user1.getId().id().toString()))
                .andExpect(jsonPath("$.chatType").value(ChatType.FRIENDS.toString()));
    }

    @Test
    public void shouldNotCreateFriendMessageWhenUserNotExists() throws Exception {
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
                                     "chatId": "%s",
                                     "messageText": "%s",
                                     "chatType": "%s"
                                }
                                """.formatted(
                                        friendship.getId().id().toString(), messageText, ChatType.FRIENDS.toString())))
                .andDo(print())
                .andExpect(status().isNotFound());
    }


    @Test
    public void shouldNotCreateFriendMessageWhenFriendshipNotExists() throws Exception {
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
                                     "chatId": "%s",
                                     "messageText": "%s",
                                     "chatType": "%s"
                                }
                                """.formatted(FriendshipId.random().id().toString(), messageText, ChatType.FRIENDS.toString())))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldNotCreateFriendMessageWhenSenderIsNotPartOfFriendship() throws Exception {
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
                                     "chatId": "%s",
                                     "messageText": "%s",
                                     "chatType": "%s"
                                }
                                """.formatted(friendship.getId().id().toString(), messageText, ChatType.FRIENDS.toString())))
                .andDo(print())
                .andExpect(status().is5xxServerError());
    }

    @Test
    public void shouldGetAllFriendMessagesOfFriendship() throws Exception {
        // Arrange
        var user1 = testHelper.createRandomUser();
        var user2 = testHelper.createRandomUser();

        var friendship = testHelper.createFriendship(user1, user2);

        Message message1 = testHelper.createRandomMessage(user1, friendship, LocalDateTime.now().minusSeconds(10));
        Message message2 = testHelper.createRandomMessage(user2, friendship, LocalDateTime.now());

        // Act & Assert
        mockMvc.perform(get("/api/chat/{chatId}/friendship", friendship.getId().id().toString())
                        .with(testHelper.getKeySecured(user1.getId()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].messageId").value(message1.messageId().id().toString()))
                .andExpect(jsonPath("$.[0].messageText").value(message1.messageText()))
                .andExpect(jsonPath("$.[0].chatType").value(ChatType.FRIENDS.toString()))
                .andExpect(jsonPath("$.[1].messageId").value(message2.messageId().id().toString()))
                .andExpect(jsonPath("$.[1].messageText").value(message2.messageText()))
                .andExpect(jsonPath("$.[1].chatType").value(ChatType.FRIENDS.toString()));
    }

    @Test
    public void shouldNotGetAllFriendMessagesOfFriendshipWhenUserNotExists() throws Exception {
        // Arrange
        var user1 = testHelper.createRandomUser();
        var user2 = testHelper.createRandomUser();

        var friendship = testHelper.createFriendship(user1, user2);

        // Act & Assert
        mockMvc.perform(get("/api/chat/{chatId}/friendship", friendship.getId().id().toString())
                        .with(testHelper.getKeySecured(UserId.random()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldNotGetAllFriendshipMessagesOfFriendshipWhenFriendshipNotExists() throws Exception {
        // Arrange
        var user = testHelper.createRandomUser();

        // Act & Assert
        mockMvc.perform(get("/api/chat/{chatId}/friendship", UUID.randomUUID().toString())
                        .with(testHelper.getKeySecured(user.getId()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound());
    }


    @Test
    public void shouldNotGetAllFriendshipMessagesOfFriendshipWhenAskerIsNotPartOfFriendship() throws Exception {
        // Arrange
        var user1 = testHelper.createRandomUser();
        var user2 = testHelper.createRandomUser();

        var friendship = testHelper.createFriendship(user1, user2);

        var asker= testHelper.createRandomUser();

        // Act & Assert
        mockMvc.perform(get("/api/chat/{chatId}/friendship", friendship.getId().id().toString())
                        .with(testHelper.getKeySecured(asker.getId()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().is5xxServerError());
    }






    //lobby


    @Test
    public void shouldCreateLobbyMessage() throws Exception {
        // Arrange
        User user1 = testHelper.createRandomUser();

        var game= testHelper.createGame();

        var lobby = testHelper.createPublicLobby(user1, game);

        var messageText = "hallo";

        // Act & Assert
        mockMvc.perform(post("/api/chat")
                        .with(testHelper.getKeySecured(user1.getId()))
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                     "chatId": "%s",
                                     "messageText": "%s",
                                     "chatType": "%s"
                                }
                                """.formatted(lobby.getId().id().toString(), messageText, ChatType.LOBBY.toString())))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.chatId").value(lobby.getId().id().toString()))
                .andExpect(jsonPath("$.messageText").value(messageText))
                .andExpect(jsonPath("$.sender").value(user1.getId().id().toString()))
                .andExpect(jsonPath("$.chatType").value(ChatType.LOBBY.toString()));
    }

    @Test
    public void shouldNotCreateLobbyMessageWhenUserNotExists() throws Exception {
        // Arrange
        User user1 = testHelper.createRandomUser();

        var game= testHelper.createGame();

        var lobby = testHelper.createPublicLobby(user1, game);

        var messageText = "hallo";

        // Act & Assert
        mockMvc.perform(post("/api/chat")
                        .with(testHelper.getKeySecured(UserId.random()))
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                     "chatId": "%s",
                                     "messageText": "%s",
                                     "chatType": "%s"
                                }
                                """.formatted(lobby.getId().id().toString(), messageText, ChatType.LOBBY.toString())))
                .andDo(print())
                .andExpect(status().isNotFound());
    }


    @Test
    public void shouldNotCreateLobbyMessageWhenLobbyNotExists() throws Exception {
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
                                     "chatId": "%s",
                                     "messageText": "%s",
                                     "chatType": "%s"
                                }
                                """.formatted(UUID.randomUUID().toString(), messageText, ChatType.FRIENDS.toString())))
                .andDo(print())
                .andExpect(status().isNotFound());
    }


    @Test
    public void shouldNotCreateFriendMessageWhenSenderIsNotPartOfLobby() throws Exception {
        // Arrange
        var sender = testHelper.createRandomUser();

        User user1 = testHelper.createRandomUser();

        var game= testHelper.createGame();

        var lobby = testHelper.createPublicLobby(user1, game);

        var messageText = "hallo";

        // Act & Assert
        mockMvc.perform(post("/api/chat")
                        .with(testHelper.getKeySecured(sender.getId()))
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                     "chatId": "%s",
                                     "messageText": "%s",
                                     "chatType": "%s"
                                }
                                """.formatted(lobby.getId().id().toString(), messageText, ChatType.LOBBY.toString())))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }


    @Test
    public void shouldGetAllLobbyMessagesOfLobby() throws Exception {
        // Arrange
        var user1 = testHelper.createRandomUser();
        var user2 = testHelper.createRandomUser();

        var game= testHelper.createGame();

        var lobby = testHelper.createPublicLobby(user1, game);

        Message message1 = testHelper.createRandomMessage(user1, lobby, LocalDateTime.now().minusSeconds(10));
        Message message2 = testHelper.createRandomMessage(user2, lobby, LocalDateTime.now());

        // Act & Assert
        mockMvc.perform(get("/api/chat/{chatId}/lobby", lobby.getId().id().toString())
                        .with(testHelper.getKeySecured(user1.getId()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].messageId").value(message1.messageId().id().toString()))
                .andExpect(jsonPath("$.[0].messageText").value(message1.messageText()))
                .andExpect(jsonPath("$.[0].chatType").value(ChatType.LOBBY.toString()))
                .andExpect(jsonPath("$.[1].messageId").value(message2.messageId().id().toString()))
                .andExpect(jsonPath("$.[1].messageText").value(message2.messageText()))
                .andExpect(jsonPath("$.[1].chatType").value(ChatType.LOBBY.toString()));
    }

    @Test
    public void shouldNotGetAllLobbyMessagesOfLobbyWhenUserNotExists() throws Exception {
        // Arrange
        var user1 = testHelper.createRandomUser();

        var game= testHelper.createGame();

        var lobby = testHelper.createPublicLobby(user1, game);

        // Act & Assert
        mockMvc.perform(get("/api/chat/{chatId}/lobby", lobby.getId().id().toString())
                        .with(testHelper.getKeySecured(UserId.random()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound());
    }


    @Test
    public void shouldNotGetAllLobbyMessagesOfLobbyWhenLobbyNotExists() throws Exception {
        // Arrange
        var user = testHelper.createRandomUser();

        // Act & Assert
        mockMvc.perform(get("/api/chat/{chatId}/lobby", UUID.randomUUID().toString())
                        .with(testHelper.getKeySecured(user.getId()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound());
    }


    @Test
    public void shouldNotGetAllLobbyMessagesOfLobbyWhenAskerIsNotPartOfLobby() throws Exception {
        // Arrange
        var user1 = testHelper.createRandomUser();

        var game= testHelper.createGame();

        var lobby = testHelper.createPublicLobby(user1, game);

        var asker= testHelper.createRandomUser();

        // Act & Assert
        mockMvc.perform(get("/api/chat/{chatId}/lobby", lobby.getId().id().toString())
                        .with(testHelper.getKeySecured(asker.getId()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }


    @Test
    public void shouldOnlyGetFriendMessagesWhenUserIsPartOfLobbyAndFriendship() throws Exception {
        // Arrange
        var user1 = testHelper.createRandomUser();
        var user2= testHelper.createRandomUser();

        var game= testHelper.createGame();

        var lobby = testHelper.createPublicLobby(user1, game);

        var friendship= testHelper.createFriendship(user1, user2);


        Message friendMessage1 = testHelper.createRandomMessage(user1, friendship, LocalDateTime.now().minusSeconds(10));
        Message friendMessage2 = testHelper.createRandomMessage(user2, friendship, LocalDateTime.now());

        testHelper.createRandomMessage(user1, lobby, LocalDateTime.now().minusSeconds(10));
        testHelper.createRandomMessage(user2, lobby, LocalDateTime.now());

        // Act & Assert
        mockMvc.perform(get("/api/chat/{chatId}/friendship", friendship.getId().id().toString())
                        .with(testHelper.getKeySecured(user1.getId()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$.[0].messageId").value(friendMessage1.messageId().id().toString()))
                .andExpect(jsonPath("$.[0].messageText").value(friendMessage1.messageText()))
                .andExpect(jsonPath("$.[0].chatType").value(ChatType.FRIENDS.toString()))
                .andExpect(jsonPath("$.[1].messageId").value(friendMessage2.messageId().id().toString()))
                .andExpect(jsonPath("$.[1].messageText").value(friendMessage2.messageText()))
                .andExpect(jsonPath("$.[1].chatType").value(ChatType.FRIENDS.toString()));

    }



    @Test
    public void shouldOnlyGetLobbyMessagesWhenUserIsPartOfLobbyAndFriendship() throws Exception {
        // Arrange
        var user1 = testHelper.createRandomUser();
        var user2= testHelper.createRandomUser();

        var game= testHelper.createGame();

        var lobby = testHelper.createPublicLobby(user1, game);

        var friendship= testHelper.createFriendship(user1, user2);


        testHelper.createRandomMessage(user1, friendship, LocalDateTime.now().minusSeconds(10));
        testHelper.createRandomMessage(user2, friendship, LocalDateTime.now());

        var lobbyMessage1 = testHelper.createRandomMessage(user1, lobby, LocalDateTime.now().minusSeconds(10));
        var lobbyMessage2 = testHelper.createRandomMessage(user2, lobby, LocalDateTime.now());

        // Act & Assert
        mockMvc.perform(get("/api/chat/{chatId}/lobby", lobby.getId().id().toString())
                        .with(testHelper.getKeySecured(user1.getId()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$.[0].messageId").value(lobbyMessage1.messageId().id().toString()))
                .andExpect(jsonPath("$.[0].messageText").value(lobbyMessage1.messageText()))
                .andExpect(jsonPath("$.[0].chatType").value(ChatType.LOBBY.toString()))
                .andExpect(jsonPath("$.[1].messageId").value(lobbyMessage2.messageId().id().toString()))
                .andExpect(jsonPath("$.[1].messageText").value(lobbyMessage2.messageText()))
                .andExpect(jsonPath("$.[1].chatType").value(ChatType.LOBBY.toString()));

    }
}