package be.kdg.platformbackend.lobby.api;

import be.kdg.platformbackend.TestHelper;
import be.kdg.platformbackend.lobby.api.dto.LobbyInviteDto;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LobbyInviteControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TestHelper testHelper;

    @AfterEach
    void tearDown() {
        testHelper.cleanUp();
    }

    @Test
    void shouldCreateLobbyInvite() throws Exception {
        var inviter = testHelper.createUser();
        var invited = testHelper.createUser("invited", "name", "test@gmail.com",
                "bio", 1, 10,UserStatus.ONLINE, LocalDateTime.now());

        var game = testHelper.createGame();

        var lobby = testHelper.createPublicLobby(inviter, game);

        mockMvc.perform(post("/api/lobby-invite")
                        .with(testHelper.getKeySecured(inviter.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                     "lobbyId": "%s",
                                     "invitedId": "%s"
                                }
                                """.formatted(lobby.getId().id(), invited.getId().id())))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inviterName").value(inviter.getDisplayName()))
                .andExpect(jsonPath("$.lobbyId").value(lobby.getId().id().toString()))
                .andExpect(jsonPath("$.gameName").value(game.getName()));
    }

    @Test
    void shouldNotCreateLobbyInviteWhenInviterNotExists() throws Exception {
        var user = testHelper.createUser();
        var invited = testHelper.createUser("invited", "name", "test@gmail.com",
                "bio", 1, 10,UserStatus.ONLINE, LocalDateTime.now());

        var game = testHelper.createGame();

        var lobby = testHelper.createPublicLobby(user, game);

        testHelper.createLobbyInvite(user, invited, lobby);

        mockMvc.perform(post("/api/lobby-invite")
                        .with(testHelper.getKeySecured(UserId.random()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                     "lobbyId": "%s",
                                     "invitedId": "%s"
                                }
                                """.formatted(lobby.getId().id(), invited.getId().id())))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldNotCreateLobbyWhenInvitedNotExists() throws Exception {
        var inviter = testHelper.createUser();

        var game = testHelper.createGame();

        var lobby = testHelper.createPublicLobby(inviter, game);

        mockMvc.perform(post("/api/lobby-invite")
                        .with(testHelper.getKeySecured(inviter.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                     "lobbyId": "%s",
                                     "invitedId": "%s"
                                }
                                """.formatted(lobby.getId().id(), UUID.randomUUID().toString())))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldNotCreateLobbyInviteWhenLobbyNotExists() throws Exception {
        var inviter = testHelper.createUser();
        var invited = testHelper.createUser("invited", "name", "test@gmail.com",
                "bio", 1, 10,UserStatus.ONLINE, LocalDateTime.now());

        mockMvc.perform(post("/api/lobby-invite")
                        .with(testHelper.getKeySecured(inviter.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                     "lobbyId": "%s",
                                     "invitedId": "%s"
                                }
                                """.formatted(UUID.randomUUID().toString(), invited.getId().id())))
                .andDo(print())
                .andExpect(status().isNotFound());
    }


    @Test
    void shouldGet2InvitesWhenInvitesInLast10SecondsAndSeenToTrue() throws Exception {
        var inviter = testHelper.createUser();
        var invited = testHelper.createUser("invited", "name", "test@gmail.com",
                "bio", 1,10, UserStatus.ONLINE, LocalDateTime.now());

        var game = testHelper.createGame();

        var lobby = testHelper.createPublicLobby(inviter, game);

        testHelper.createLobbyInvite(inviter, invited, lobby);
        testHelper.createLobbyInvite(inviter, invited, lobby);


        var result=mockMvc.perform(get("/api/lobby-invite/last10")
                        .with(testHelper.getKeySecured(invited.getId()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andReturn();


        String json = result.getResponse().getContentAsString();
        ObjectMapper mapper = new ObjectMapper();

        List<LobbyInviteDto> invites = mapper.readValue(
                json,
                new TypeReference<>() {}
        );

        assertEquals(2, invites.size());

        assertTrue(
                invites.stream().allMatch(a ->
                        a.lobbyId().equals(lobby.getId().id()) &&
                                a.inviterName().equals(inviter.getDisplayName()) &&
                                a.gameName().equals(game.getName())
                )
        );



    }


    @Test
    void shouldGet1InvitesWhen1InviteInLast10MinutesAndSeenToTrue() throws Exception {
        var inviter = testHelper.createUser();
        var invited = testHelper.createUser("invited", "name", "test@gmail.com",
                "bio", 1, 10,UserStatus.ONLINE, LocalDateTime.now());

        var game = testHelper.createGame();

        var lobby = testHelper.createPublicLobby(inviter, game);

        testHelper.createLobbyInvite(inviter, invited, lobby);
        testHelper.createLobbyInvite(inviter, invited, lobby, LocalDateTime.now().minusMinutes(20));


        var result=mockMvc.perform(get("/api/lobby-invite/last10")
                        .with(testHelper.getKeySecured(invited.getId()))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andReturn();


        String json = result.getResponse().getContentAsString();
        ObjectMapper mapper = new ObjectMapper();

        List<LobbyInviteDto> invites = mapper.readValue(
                json,
                new TypeReference<>() {}
        );

        assertEquals(1, invites.size());
        assertTrue(
                invites.stream().allMatch(a ->
                        a.lobbyId().equals(lobby.getId().id()) &&
                                a.inviterName().equals(inviter.getDisplayName()) &&
                                a.gameName().equals(game.getName())
                )
        );
    }


    @Nested
    class GetLobbyInvitesOfLobby {
        @Test
        public void shouldReturnLobbyInvites() throws Exception {
            // Arrange
            var invitesCount=4;

            var inviter = testHelper.createRandomUser();
            var invited= testHelper.createRandomUser();
            var game= testHelper.createRandomGame();
            var lobby= testHelper.createPublicLobby(inviter, game);
            testHelper.createLobbyInvites(inviter, invited, lobby, invitesCount);

            testHelper.createRandomLobbyInvites(invited, invitesCount);

            mockMvc.perform(get("/api/lobby-invite/{lobbyId}/lobbyInvites",lobby.getId().id().toString())
                            .with(testHelper.getKeySecured(invited.getId()))
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(invitesCount));
        }
    }

}