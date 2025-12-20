package be.kdg.platformbackend.lobby.api;

import be.kdg.platformbackend.TestHelper;
import be.kdg.platformbackend.chat.domain.Message;
import be.kdg.platformbackend.chat.domain.MessageType;
import be.kdg.platformbackend.lobby.api.dto.LobbyDto;
import be.kdg.platformbackend.shop.domain.game.GameStatus;
import be.kdg.platformbackend.shop.domain.game.Money;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LobbyControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TestHelper testHelper;

    @AfterEach
    void tearDown() {
        testHelper.cleanUp();
    }

    @Test
    void shouldJoinLobby() throws Exception {
        // Arrange
        var game = testHelper.createGame();
        var host = testHelper.createUser();
        var user= testHelper.createUser("test12", "test", "email","bio",1, UserStatus.ONLINE, LocalDateTime.now());
        var lobby = testHelper.createLobby(host, game);

        // Act & Assert
        var result=mockMvc.perform(post("/api/lobby/{lobbyId}/join", lobby.getId().id().toString())
                        .with(testHelper.getKeySecured(user.getId()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(lobby.getId().id().toString()))
                .andExpect(jsonPath("$.gameId").value(game.getId().id().toString()))
                .andReturn();

        String json = result.getResponse().getContentAsString();
        ObjectMapper mapper = new ObjectMapper();
        LobbyDto returnLobby = mapper.readValue(json, LobbyDto.class);

        assertTrue(returnLobby.members().stream()
                .anyMatch(member -> member.equals(user.getId().id()))
        );
    }


    @Test
    void shouldNotJoinLobbyLobbyNotExist() throws Exception {
        // Arrange
        var user= testHelper.createUser("test12", "test", "email","bio",1, UserStatus.ONLINE, LocalDateTime.now());

        // Act & Assert
        mockMvc.perform(post("/api/lobby/{lobbyId}/join", UUID.randomUUID().toString())
                        .with(testHelper.getKeySecured(user.getId()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound());
    }


    @Test
    void shouldNotJoinLobbyWhenUserAlreadyIsAMember() throws Exception {
        // Arrange
        var game = testHelper.createGame();
        var host = testHelper.createUser();
        var user= testHelper.createUser("test12", "test", "email","bio",1,UserStatus.ONLINE, LocalDateTime.now());
        var lobby = testHelper.createLobby(host, game, List.of(user));

        // Act & Assert
        mockMvc.perform(post("/api/lobby/{lobbyId}/join",lobby.getId().id().toString())
                        .with(testHelper.getKeySecured(user.getId()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }


    @Test
    void shouldNotJoinLobbyIsFull() throws Exception {
        // Arrange
        var game = testHelper.createGame(
                "name",
                "des",
                "image",
                List.of(),
                1,
                GameStatus.AVAILABLE,
                Money.of(10),
                Money.ZERO,
                "url",
                "url",
                2,
                2
        );
        var host = testHelper.createUser();
        var user= testHelper.createUser("test12", "test", "email","bio",1,UserStatus.ONLINE, LocalDateTime.now());
        var user2= testHelper.createUser("test124", "test", "email","bio",1,UserStatus.ONLINE, LocalDateTime.now());
        var lobby = testHelper.createLobby(host, game, List.of(user));

        // Act & Assert
        mockMvc.perform(post("/api/lobby/{lobbyId}/join",lobby.getId().id().toString())
                        .with(testHelper.getKeySecured(user2.getId()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    @Nested
    class leaveLobby {

        @Test
        public void shouldLeaveLobbyWhenMemberLeavesAndSystemMessageSend() throws Exception {
            // Arrange
            var host= testHelper.createRandomUser();
            List<User> members=testHelper.createRandomUsers(4);

            var allMembers= new ArrayList<>(members);

            allMembers.add(host);


            var leaver= members.stream()
                    .findAny()
                    .get();

            var game= testHelper.createGame();

            var lobby= testHelper.createLobby(host, game, members);

            var messages=testHelper.createRandomMessages(lobby,allMembers,30);

            // Act & Assert
            var result=mockMvc.perform(post("/api/lobby/{lobbyId}/leave",lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(leaver.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(lobby.getId().id().toString()))
                    .andExpect(jsonPath("$.hostId").value(host.getId().id().toString()))
                    .andReturn();

            String json = result.getResponse().getContentAsString();
            ObjectMapper mapper = new ObjectMapper();
            LobbyDto returnLobby = mapper.readValue(json, LobbyDto.class);

            assertFalse(
                    returnLobby.members().stream().anyMatch(userId -> userId.equals(leaver.getId().id()))
            );

            assertEquals(leaver, getMissingMember(members, returnLobby.members()));


            await()
                    .atMost(Duration.ofSeconds(2))
                    .untilAsserted(() -> {
                        var dbMessages = testHelper.findAllMessagesByLobbyId(lobby.getId());

                        assertTrue(testHelper.findLobbyByLobbyId(lobby.getId()).isPresent());

                        assertTrue(dbMessages.containsAll(messages));
                        assertTrue(dbMessages.stream().anyMatch(m -> m.messageType() == MessageType.SYSTEM));
                    });
        }

        @Test
        public void shouldLeaveLobbyWhenHostLeavesAndSystemMessageSend() throws Exception {
            // Arrange
            var host= testHelper.createRandomUser();
            List<User> members=testHelper.createRandomUsers(4);

            var allMembers= new ArrayList<>(members);

            allMembers.add(host);


            var game= testHelper.createGame();

            var lobby= testHelper.createLobby(host, game, members);

            var messages=testHelper.createRandomMessages(lobby,allMembers,30);

            // Act & Assert
            var result=mockMvc.perform(post("/api/lobby/{lobbyId}/leave",lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(host.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(lobby.getId().id().toString()))
                    .andReturn();

            String json = result.getResponse().getContentAsString();
            ObjectMapper mapper = new ObjectMapper();
            LobbyDto returnLobby = mapper.readValue(json, LobbyDto.class);

            assertEquals(members.size()-1, returnLobby.members().size());

            assertEquals(returnLobby.hostId(), getMissingMember(members, returnLobby.members()).getId().id());


            await()
                    .atMost(Duration.ofSeconds(2))
                    .untilAsserted(() -> {
                        var dbMessages = testHelper.findAllMessagesByLobbyId(lobby.getId());

                        assertTrue(testHelper.findLobbyByLobbyId(lobby.getId()).isPresent());

                        assertTrue(dbMessages.containsAll(messages));

                        assertTrue(dbMessages.stream().anyMatch(m -> m.messageType() == MessageType.SYSTEM));
                    });

        }

        @Test
        public void shouldLeaveAndRemoveLobbyAndRemoveMessagesWhenHostLeavesAndThereAreNoMembers() throws Exception {
            // Arrange
            var host= testHelper.createRandomUser();

            var game= testHelper.createGame();

            var lobby= testHelper.createLobby(host, game);


            List<User> users=testHelper.createRandomUsers(4);
            testHelper.createRandomMessages(lobby,users,30);

            // Act & Assert
            var result=mockMvc.perform(post("/api/lobby/{lobbyId}/leave",lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(host.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(lobby.getId().id().toString()))
                    .andReturn();

            String json = result.getResponse().getContentAsString();
            ObjectMapper mapper = new ObjectMapper();
            LobbyDto returnLobby = mapper.readValue(json, LobbyDto.class);

            assertEquals(0, returnLobby.members().size());

            assertNull(returnLobby.hostId());



            await()
                    .atMost(Duration.ofSeconds(2))
                    .untilAsserted(() -> {
                        assertTrue(testHelper.findLobbyByLobbyId(lobby.getId()).isEmpty());

                        List<Message> dataBankMessages= testHelper.findAllMessagesByLobbyId(lobby.getId());

                        assertEquals(0, dataBankMessages.size());
                    });



        }


        @Test
        public void shouldNotLeaveLobbyWhenUserNotExists() throws Exception {
            // Arrange
            var host= testHelper.createRandomUser();
            List<User> members=testHelper.createRandomUsers(4);

            var allMembers= new ArrayList<>(members);

            allMembers.add(host);

            var game= testHelper.createGame();

            var lobby= testHelper.createLobby(host, game, members);

            testHelper.createRandomMessages(lobby,allMembers,30);

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{lobbyId}/leave",lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(UserId.random()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isNotFound());
        }

        @Test
        public void shouldNotLeaveLobbyWhenLobbyNotExists() throws Exception {
            // Arrange
            var host= testHelper.createRandomUser();
            List<User> members=testHelper.createRandomUsers(4);

            var allMembers= new ArrayList<>(members);

            allMembers.add(host);

            var game= testHelper.createGame();

            var lobby= testHelper.createLobby(host, game, members);

            testHelper.createRandomMessages(lobby,allMembers,30);

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{lobbyId}/leave",UUID.randomUUID().toString())
                            .with(testHelper.getKeySecured(host.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isNotFound());
        }

        @Test
        public void shouldNotLeaveLobbyWhenLeaverIsNotPartOfLobby() throws Exception {
            // Arrange
            var host= testHelper.createRandomUser();
            List<User> members=testHelper.createRandomUsers(4);

            var allMembers= new ArrayList<>(members);

            allMembers.add(host);

            var game= testHelper.createGame();

            var lobby= testHelper.createLobby(host, game, members);

            testHelper.createRandomMessages(lobby,allMembers,30);


            var leaver= testHelper.createRandomUser();

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{lobbyId}/leave",lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(leaver.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().is5xxServerError());
        }

        public User getMissingMember(List<User> originalMembers, List<UUID> returnMembers) {
            for (User originalMember : originalMembers) {
                if (!returnMembers.contains(originalMember.getId().id())) {
                    return originalMember;
                }
            }
            return null;
        }
    }
}