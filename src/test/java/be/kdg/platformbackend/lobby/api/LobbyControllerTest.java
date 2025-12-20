package be.kdg.platformbackend.lobby.api;

import be.kdg.platformbackend.TestHelper;
import be.kdg.platformbackend.lobby.api.dto.LobbyDto;
import be.kdg.platformbackend.shop.domain.game.GameStatus;
import be.kdg.platformbackend.shop.domain.game.Money;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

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

    @Nested
    class joinLobby {
        @Test
        void shouldJoinLobbyWhenLobbyIsPublic() throws Exception {
            // Arrange
            var game = testHelper.createGame();
            var host = testHelper.createUser();
            var user= testHelper.createUser("test12", "test", "email","bio",1, UserStatus.ONLINE, LocalDateTime.now());
            var lobby = testHelper.createPublicLobby(host, game);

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

            Assertions.assertTrue(returnLobby.members().stream()
                    .anyMatch(member -> member.equals(user.getId().id()))
            );
        }

        @Test
        void shouldJoinLobbyWhenLobbyIsPrivateAndHasInvite() throws Exception {
            // Arrange
            var game = testHelper.createGame();
            var host = testHelper.createRandomUser();
            var user= testHelper.createRandomUser();
            var lobby = testHelper.createPrivateLobby(host, game);

            testHelper.createLobbyInvite(host, user, lobby);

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

            Assertions.assertTrue(returnLobby.members().stream()
                    .anyMatch(member -> member.equals(user.getId().id()))
            );
        }

        @Test
        void shouldNotJoinLobbyWhenLobbyIsPrivateAndHasNoInvite() throws Exception {
            // Arrange
            var game = testHelper.createGame();
            var host = testHelper.createRandomUser();
            var user= testHelper.createRandomUser();
            var lobby = testHelper.createPrivateLobby(host, game);

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{lobbyId}/join", lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(user.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().is5xxServerError());
        }

        @Test
        void shouldNotJoinLobbyWhenLobbyNotExist() throws Exception {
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
            var lobby = testHelper.createPublicLobby(host, game, List.of(user));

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
            var lobby = testHelper.createPublicLobby(host, game, List.of(user));

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{lobbyId}/join",lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(user2.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isInternalServerError());
        }
    }

    @Nested
    class setPublic {
        @Test
        public void shouldSetPublic() throws Exception {
            // Arrange
            var game = testHelper.createGame();
            var host = testHelper.createRandomUser();
            var lobby = testHelper.createPrivateLobby(host, game);

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{lobbyId}/public", lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(host.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(lobby.getId().id().toString()))
                    .andExpect(jsonPath("$.privateLobby").value(false));
        }

        @Test
        public void shouldNotSetPublicWhenUserNotHost() throws Exception {
            // Arrange
            var game = testHelper.createGame();
            var host = testHelper.createRandomUser();
            var user= testHelper.createRandomUser();
            var lobby = testHelper.createPrivateLobby(host, game);

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{lobbyId}/public", lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(user.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().is5xxServerError());
        }

        @Test
        public void shouldNotSetPublicWhenLobbyNotExists() throws Exception {
            // Arrange
            var user= testHelper.createRandomUser();

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{lobbyId}/public", UUID.randomUUID().toString())
                            .with(testHelper.getKeySecured(user.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isNotFound());
        }

        @Test
        public void shouldNotSetPublicWhenUserNotExists() throws Exception {
            // Arrange
            var game = testHelper.createGame();
            var host = testHelper.createRandomUser();
            var lobby = testHelper.createPrivateLobby(host, game);

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{lobbyId}/public", lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(UserId.random()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    class setPrivate {
        @Test
        public void shouldSetPrivate() throws Exception {
            // Arrange
            var game = testHelper.createGame();
            var host = testHelper.createRandomUser();
            var lobby = testHelper.createPublicLobby(host, game);

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{lobbyId}/private", lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(host.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(lobby.getId().id().toString()))
                    .andExpect(jsonPath("$.privateLobby").value(true));
        }

        @Test
        public void shouldNotSetPrivateWhenUserNotHost() throws Exception {
            // Arrange
            var game = testHelper.createGame();
            var host = testHelper.createRandomUser();
            var user= testHelper.createRandomUser();
            var lobby = testHelper.createPublicLobby(host, game);

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{lobbyId}/private", lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(user.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().is5xxServerError());
        }

        @Test
        public void shouldNotSetPrivateWhenLobbyNotExists() throws Exception {
            // Arrange
            var user= testHelper.createRandomUser();

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{lobbyId}/private", UUID.randomUUID().toString())
                            .with(testHelper.getKeySecured(user.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isNotFound());
        }

        @Test
        public void shouldNotSetPrivateWhenUserNotExists() throws Exception {
            // Arrange
            var game = testHelper.createGame();
            var host = testHelper.createRandomUser();
            var lobby = testHelper.createPublicLobby(host, game);

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{lobbyId}/private", lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(UserId.random()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isNotFound());
        }
    }
}