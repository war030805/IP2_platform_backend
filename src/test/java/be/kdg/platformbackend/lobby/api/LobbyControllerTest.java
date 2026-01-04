package be.kdg.platformbackend.lobby.api;

import be.kdg.platformbackend.TestHelper;
import be.kdg.platformbackend.lobby.api.dto.LobbyDto;
import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.shop.domain.game.GameStatus;
import be.kdg.platformbackend.shop.domain.game.Money;
import be.kdg.platformbackend.user.domain.User;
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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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
            var host = testHelper.createRandomUserWithOwnedGames(game);
            var user= testHelper.createRandomUserWithOwnedGames(game);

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

            assertTrue(returnLobby.members().stream()
                    .anyMatch(member -> member.equals(user.getId().id()))
            );

        }

        @Test
        void shouldJoinLobbyWhenLobbyIsPrivateAndHasInvite() throws Exception {
            // Arrange
            var game = testHelper.createGame();
            var host = testHelper.createRandomUserWithOwnedGames(game);
            var user= testHelper.createRandomUserWithOwnedGames(game);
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
            var host = testHelper.createRandomUserWithOwnedGames(game);
            var user= testHelper.createRandomUserWithOwnedGames(game);
            var lobby = testHelper.createPrivateLobby(host, game);

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{lobbyId}/join", lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(user.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
        }

        @Test
        void shouldNotJoinLobbyWhenLobbyNotExist() throws Exception {
            // Arrange
            var user= testHelper.createUser("test12", "test", "email","bio",1, 10, UserStatus.ONLINE, LocalDateTime.now());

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
            var user= testHelper.createUser("test12", "test", "email","bio",1,10, UserStatus.ONLINE, LocalDateTime.now());
            var lobby = testHelper.createPublicLobby(host, game, List.of(user));

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{lobbyId}/join",lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(user.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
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
            var host = testHelper.createRandomUserWithOwnedGames(game);
            var user= testHelper.createRandomUserWithOwnedGames(game);
            var user2= testHelper.createRandomUserWithOwnedGames(game);
            var lobby = testHelper.createPublicLobby(host, game, List.of(user));

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{lobbyId}/join",lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(user2.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
        }

        @Test
        void shouldNotJoinLobbyWhenJoinerDoesNotHaveGame() throws Exception {
            // Arrange
            var game = testHelper.createRandomGame();
            var host = testHelper.createRandomUserWithOwnedGames(game);
            var joiner= testHelper.createRandomUserWithOwnedGames();
            var lobby = testHelper.createPublicLobby(host, game);

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{lobbyId}/join",lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(joiner.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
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
                    .andExpect(status().isBadRequest());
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
                    .andExpect(status().isBadRequest());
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

    @Nested
    class leaveLobby {

        @Test
        public void shouldLeaveLobbyWhenMemberLeaves() throws Exception {
            // Arrange
            var host= testHelper.createRandomUser();
            List<User> members=testHelper.createRandomUsers(4);

            var allMembers= new ArrayList<>(members);

            allMembers.add(host);


            var leaver= members.stream()
                    .findAny()
                    .get();

            var game= testHelper.createGame();

            var lobby= testHelper.createPublicLobby(host, game, members);

            testHelper.createRandomMessages(lobby,allMembers,30);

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
        }

        @Test
        public void shouldLeaveLobbyWhenHostLeaves() throws Exception {
            // Arrange
            var host= testHelper.createRandomUser();
            List<User> members=testHelper.createRandomUsers(4);

            var allMembers= new ArrayList<>(members);

            allMembers.add(host);


            var game= testHelper.createGame();

            var lobby= testHelper.createPublicLobby(host, game, members);

            testHelper.createRandomMessages(lobby,allMembers,30);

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
        }

        @Test
        public void shouldLeaveWhenHostLeavesAndThereAreNoMembers() throws Exception {
            // Arrange
            var host= testHelper.createRandomUser();

            var game= testHelper.createGame();

            var lobby= testHelper.createPublicLobby(host, game);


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
        }


        @Test
        public void shouldNotLeaveLobbyWhenUserNotExists() throws Exception {
            // Arrange
            var host= testHelper.createRandomUser();
            List<User> members=testHelper.createRandomUsers(4);

            var allMembers= new ArrayList<>(members);

            allMembers.add(host);

            var game= testHelper.createGame();

            var lobby= testHelper.createPublicLobby(host, game, members);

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

            var lobby= testHelper.createPublicLobby(host, game, members);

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

            var game= testHelper.createGame();

            var host= testHelper.createRandomUserWithOwnedGames(game);
            List<User> members=testHelper.createRandomUsers(4, game);

            var allMembers= new ArrayList<>(members);

            allMembers.add(host);


            var lobby= testHelper.createPublicLobby(host, game, members);

            testHelper.createRandomMessages(lobby,allMembers,30);


            var leaver= testHelper.createRandomUser();

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{lobbyId}/leave",lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(leaver.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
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

    @Nested
    class getAllPublicLobbiesFromGame {
        @Test
        public void shouldGetAllLobbiesWhenAllLobbiesArePublic() throws Exception {
            // Arrange
            var lobbies=10;
            var game= testHelper.createGame();
            var asker= testHelper.createRandomUserWithOwnedGames(game);
            testHelper.createRandomPublicLobbiesForGame(lobbies, game);

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{gameId}/game",game.getId().id().toString())
                            .with(testHelper.getKeySecured(asker.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(lobbies));
        }


        @Test
        public void shouldGet404WhenAskerNotExists() throws Exception {
            // Arrange
            var lobbies=10;
            var game= testHelper.createGame();
            testHelper.createRandomPublicLobbiesForGame(lobbies, game);

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{gameId}/game",game.getId().id().toString())
                            .with(testHelper.getKeySecured(UserId.random()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isNotFound());
        }

        @Test
        public void shouldGet10LobbiesWhen10LobbiesArePublic() throws Exception {
            // Arrange
            var publicLobbies=10;
            var game= testHelper.createGame();
            var asker= testHelper.createRandomUserWithOwnedGames(game);
            testHelper.createRandomPublicLobbiesForGame(publicLobbies, game);
            testHelper.createRandomPrivateLobbiesForGame(10, game);

            // Act & Assert
            mockMvc.perform(post("/api/lobby/{gameId}/game",game.getId().id().toString())
                            .with(testHelper.getKeySecured(asker.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(publicLobbies));
        }
    }

    @Nested
    class GetLobbiesPlayerIsPartOf {
        @Test
        public void shouldGetLobbyWhenUserIsHost() throws Exception {
            // Arrange
            var host= testHelper.createRandomUser();
            var game= testHelper.createRandomGame();
            var lobby= testHelper.createPublicLobby(host, game);

            // Act & Assert
            mockMvc.perform(get("/api/lobby/partOfLobby")
                            .with(testHelper.getKeySecured(host.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$.[0].id").value(lobby.getId().id().toString()));
        }



        @Test
        public void shouldGetLobbyWhenUserIsMember() throws Exception {
            // Arrange
            var host= testHelper.createRandomUser();
            var game= testHelper.createRandomGame();
            var member= testHelper.createRandomUser();
            var lobby= testHelper.createPublicLobby(host, game, List.of(member));


            // Act & Assert
            mockMvc.perform(get("/api/lobby/partOfLobby")
                            .with(testHelper.getKeySecured(host.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$.[0].id").value(lobby.getId().id().toString()));
        }

        @Test
        public void shouldGetNoLobbyWhenUserIsNotInALobby() throws Exception {
            // Arrange
            var user= testHelper.createRandomUser();

            // Act & Assert
            mockMvc.perform(get("/api/lobby/partOfLobby")
                            .with(testHelper.getKeySecured(user.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }
    }

    @Nested
    class IsPartOfLobby {
        @Test
        public void shouldReturnTrueWhenIsHost() throws Exception {
            // Arrange
            var host= testHelper.createRandomUser();
            var game= testHelper.createRandomGame();
            var lobby= testHelper.createPublicLobby(host, game);

            // Act & Assert
            mockMvc.perform(get("/api/lobby/{lobbyId}/isPartOfLobby", lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(host.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(content().string(Boolean.TRUE.toString()));
        }

        @Test
        public void shouldReturnTrueWhenIsMember() throws Exception {
            // Arrange
            var host= testHelper.createRandomUser();
            var game= testHelper.createRandomGame();
            var member= testHelper.createRandomUser();
            var lobby= testHelper.createPublicLobby(host, game, List.of(member));

            // Act & Assert
            mockMvc.perform(get("/api/lobby/{lobbyId}/isPartOfLobby", lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(member.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(content().string(Boolean.TRUE.toString()));
        }

        @Test
        public void shouldReturn404WhenUserNotExists() throws Exception {
            // Arrange
            var host= testHelper.createRandomUser();
            var game= testHelper.createRandomGame();
            var lobby= testHelper.createPublicLobby(host, game);

            // Act & Assert
            mockMvc.perform(get("/api/lobby/{lobbyId}/isPartOfLobby", lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(UserId.random()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isNotFound());
        }

        @Test
        public void shouldReturn404WhenLobbyNotExists() throws Exception {
            // Arrange
            var user= testHelper.createRandomUser();

            // Act & Assert
            mockMvc.perform(get("/api/lobby/{lobbyId}/isPartOfLobby", LobbyId.random().id().toString())
                            .with(testHelper.getKeySecured(user.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isNotFound());
        }
    }
}