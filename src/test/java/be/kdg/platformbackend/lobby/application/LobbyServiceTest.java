package be.kdg.platformbackend.lobby.application;

import be.kdg.platformbackend.UnitTestHelper;
import be.kdg.platformbackend.lobby.application.lobbyEventPublisher.LobbyEventPublisher;
import be.kdg.platformbackend.lobby.domain.Lobby;
import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.lobby.domain.LobbyRepository;
import be.kdg.platformbackend.lobby.domain.LobbyStatus;
import be.kdg.platformbackend.shared.application.FacadeFindByIdOptionalUserService;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LobbyServiceTest {
    @InjectMocks
    private LobbyService sut;

    @Mock
    private FacadeFindByIdOptionalUserService findByIdOptionalUserService;

    @Mock
    private LobbyRepository lobbyRepository;

    @Mock
    private LobbyEventPublisher lobbyEventPublisher;

    @Mock
    private RestClient.Builder builder;

    private LobbyId lobbyId;
    private UserId userId;
    private Lobby lobby;

    @BeforeEach
    void setUp() {
        lobbyId = new LobbyId(UUID.randomUUID());
        userId = new UserId(UUID.randomUUID());
        lobby = mock(Lobby.class);
    }

    @Nested
    class leaveLobby {
        @Test
        public void shouldLeaveLobbyAndPlayerLeftEventWhenMemberLeaves() {
            // Arrange
            var host = UnitTestHelper.createOnlineRandomUser();

            List<User> members = UnitTestHelper.createRandomOnlineUsers(4);

            var leaver = members.getFirst();

            var game = UnitTestHelper.createRandomGame();

            var lobby = UnitTestHelper.createAwaitingPublicLobby(host, game, members);

            when(findByIdOptionalUserService.findByIdOptional(leaver.getId())).thenReturn(Optional.of(leaver));
            when(lobbyRepository.findById(lobby.getId())).thenReturn(Optional.of(lobby));
            when(findByIdOptionalUserService.findByIdOptional(host.getId())).thenReturn(Optional.of(host));

            // Act
            var returnLobby = sut.leaveLobby(leaver.getId(), lobby.getId());

            // Assert
            verify(lobbyEventPublisher).playerLeftLobbyEventPublisher(returnLobby, leaver, host, host.getId());

            verify(lobbyRepository).save(returnLobby);
        }


        @Test
        public void shouldLeaveLobbyAndNewHostAndPlayerLeftEventWhenHostLeavesWithMembersInLobby() {
            // Arrange
            var host = UnitTestHelper.createOnlineRandomUser();

            List<User> members = UnitTestHelper.createRandomOnlineUsers(1);

            var newHost = members.getFirst();

            var game = UnitTestHelper.createRandomGame();

            var lobby = UnitTestHelper.createAwaitingPublicLobby(host, game, members);


            when(findByIdOptionalUserService.findByIdOptional(newHost.getId())).thenReturn(Optional.of(newHost));
            when(lobbyRepository.findById(lobby.getId())).thenReturn(Optional.of(lobby));
            when(findByIdOptionalUserService.findByIdOptional(host.getId())).thenReturn(Optional.of(host));

            // Act
            var returnLobby = sut.leaveLobby(host.getId(), lobby.getId());

            // Assert
            verify(lobbyEventPublisher).playerLeftLobbyEventPublisher(returnLobby, host, newHost, host.getId());

            verify(lobbyRepository).save(returnLobby);
        }

        @Test
        public void shouldLeaveLobbyAndLobbyRemovedAndLobbyRemovedEventWhenHostLeavesWithNoMembersInLobby() {
            // Arrange
            var host = UnitTestHelper.createOnlineRandomUser();

            var game = UnitTestHelper.createRandomGame();

            var lobby = UnitTestHelper.createAwaitingPublicLobby(host, game);


            when(lobbyRepository.findById(lobby.getId())).thenReturn(Optional.of(lobby));
            when(findByIdOptionalUserService.findByIdOptional(host.getId())).thenReturn(Optional.of(host));

            // Act
            sut.leaveLobby(host.getId(), lobby.getId());

            // Assert
            verify(lobbyEventPublisher).lobbyRemovedEventPublisher(lobby.getId());

            verify(lobbyRepository).delete(lobby.getId());
        }


        @Test
        public void shouldNotLeaveLobbyWhenLobbyNotExists() {
            // Arrange
            var host = UnitTestHelper.createOnlineRandomUser();

            var lobbyId = LobbyId.random();

            when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.empty());
            when(findByIdOptionalUserService.findByIdOptional(host.getId())).thenReturn(Optional.of(host));

            // Act & Assert
            Assertions.assertThrows(NotFoundException.class, () -> sut.leaveLobby(host.getId(), lobbyId));
        }

        @Test
        public void shouldNotLeaveLobbyWhenUserNotExists() {
            // Arrange
            var host = UnitTestHelper.createOnlineRandomUser();

            var game = UnitTestHelper.createRandomGame();

            var lobby = UnitTestHelper.createAwaitingPublicLobby(host, game);

            var leaverId = UserId.random();


            when(findByIdOptionalUserService.findByIdOptional(leaverId)).thenReturn(Optional.empty());

            // Act & Assert
            Assertions.assertThrows(NotFoundException.class, () -> sut.leaveLobby(leaverId, lobby.getId()));
        }
    }

    @Nested
    class checkMembersStillInLobby {
        @Test
        public void shouldGetAllLobbiesAndRemoveNoneWhenAllUsersStillOnline() {
            // Arrange
            List<Lobby> lobbyList = createRandomAwaitingPublicLobbiesWithGiven(1, 10,
                    UserStatus.ONLINE, LocalDateTime.now());

            when(lobbyRepository.findAllLobbiesStillAwaitingPlayers()).thenReturn(lobbyList);
            // Act
            sut.checkMembersStillInLobbies();

            // Assert
            lobbyList.forEach(lobby -> verify(lobbyRepository).save(lobby));
        }

        @Test
        public void shouldGet1LobbyAndRemoveNoneWhenAllUsersStillOnline() {
            // Arrange
            createRandomPlayingPublicLobbiesWithGiven(1, 10,
                    UserStatus.ONLINE, LocalDateTime.now());

            List<Lobby> awaitingPlayersLobbyList = createRandomAwaitingPublicLobbiesWithGiven(1, 10,
                    UserStatus.ONLINE, LocalDateTime.now());

            when(lobbyRepository.findAllLobbiesStillAwaitingPlayers()).thenReturn(awaitingPlayersLobbyList);

            // Act
            sut.checkMembersStillInLobbies();

            // Assert
            awaitingPlayersLobbyList.forEach(lobby -> verify(lobbyRepository).save(lobby));
        }

        @Test
        public void shouldGet1LobbyAndRemove1MemberWhen1UserIsNotOnline() {
            // Arrange

            var host = UnitTestHelper.createOnlineRandomUser();

            var game = UnitTestHelper.createRandomGame();

            var members = UnitTestHelper.createRandomUsers(10, UserStatus.ONLINE, LocalDateTime.now());
            var offlineUser= UnitTestHelper.createRandomUser(UserStatus.OFFLINE, LocalDateTime.now().minusDays(1));

            var allMembers= new ArrayList<>(members);

            allMembers.add(offlineUser);
            var lobby = UnitTestHelper.createAwaitingPublicLobby(host, game, allMembers);

            allMembers.forEach(m ->
                    given(findByIdOptionalUserService.findByIdOptional(argThat(userId -> userId != null && userId.equals(m.getId()))))
                            .willReturn(Optional.of(m))
            );

            given(findByIdOptionalUserService.findByIdOptional(argThat(userId -> userId != null && userId.equals(host.getId()))))
                    .willReturn(Optional.of(host));


            when(lobbyRepository.findAllLobbiesStillAwaitingPlayers()).thenReturn(List.of(lobby));

            // Act
            sut.checkMembersStillInLobbies();

            // Assert

            ArgumentCaptor<Lobby> captor = ArgumentCaptor.forClass(Lobby.class);
            verify(lobbyRepository).save(captor.capture());

            Lobby saved = captor.getValue();
            assertEquals(lobby.getId(), saved.getId());
            assertEquals(lobby.getGameId(), saved.getGameId());
            assertEquals(lobby.getHost(), saved.getHost());
            assertEquals(lobby.getStatus(), saved.getStatus());

            assertFalse(saved.getMembers().contains(offlineUser.getId()));

            members.forEach(m -> assertTrue(saved.getMembers().contains(m.getId())));
        }

        @Test
        public void shouldRemoveLobbyWhenHostOfflineAndNoMembers() {
            // Arrange

            var host = UnitTestHelper.createRandomUser(UserStatus.OFFLINE, LocalDateTime.now().minusDays(1));

            var game = UnitTestHelper.createRandomGame();

            var lobby = UnitTestHelper.createAwaitingPublicLobby(host, game);

            given(findByIdOptionalUserService.findByIdOptional(argThat(userId -> userId != null && userId.equals(host.getId()))))
                    .willReturn(Optional.of(host));


            when(lobbyRepository.findAllLobbiesStillAwaitingPlayers()).thenReturn(List.of(lobby));

            // Act
            sut.checkMembersStillInLobbies();

            // Assert
            verify(lobbyRepository).delete(lobby.getId());
        }

        private List<Lobby> createRandomAwaitingPublicLobbiesWithGiven(int lobbiesCount, int membersCount, UserStatus userStatus, LocalDateTime lastSeenTime) {
            List<Lobby> lobbyList = new ArrayList<>();
            for (int i = 0; i < lobbiesCount; i++) {
                var host = UnitTestHelper.createOnlineRandomUser();

                var game = UnitTestHelper.createRandomGame();

                var members = UnitTestHelper.createRandomUsers(membersCount, userStatus, lastSeenTime);

                var lobby = UnitTestHelper.createAwaitingPublicLobby(host, game, members);

                members.forEach(m ->
                        given(findByIdOptionalUserService.findByIdOptional(argThat(userId -> userId != null && userId.equals(m.getId()))))
                                .willReturn(Optional.of(m))
                );

                given(findByIdOptionalUserService.findByIdOptional(argThat(userId -> userId != null && userId.equals(host.getId()))))
                        .willReturn(Optional.of(host));


                lobbyList.add(lobby);
            }

            return lobbyList;
        }

        private List<Lobby> createRandomPlayingPublicLobbiesWithGiven(int lobbiesCount, int membersCount, UserStatus userStatus, LocalDateTime lastSeenTime) {
            List<Lobby> lobbyList = new ArrayList<>();
            for (int i = 0; i < lobbiesCount; i++) {
                var host = UnitTestHelper.createOnlineRandomUser();

                var game = UnitTestHelper.createRandomGame();

                var members = UnitTestHelper.createRandomUsers(membersCount, userStatus, lastSeenTime);

                var lobby = UnitTestHelper.createPublicLobby(host, game, members, LobbyStatus.PLAYING);

                lobbyList.add(lobby);
            }

            return lobbyList;
        }
    }

    @Nested
    class AddBotTests {

        @Test
        void shouldAddBotSuccessfully() {
            // Arrange
            when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));
            when(findByIdOptionalUserService.findByIdOptional(userId)).thenReturn(Optional.of(mock(User.class)));
            // Act
            sut.addBotToLobby(lobbyId, userId);

            // Assert
            verify(lobby).addBot();
            verify(lobbyRepository).save(lobby);
        }

        @Test
        void shouldRemoveBotSuccessfully() {
            // Arrange
            when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));
            when(findByIdOptionalUserService.findByIdOptional(userId)).thenReturn(Optional.of(mock(User.class)));
            // Act
            sut.removeBotFromLobby(lobbyId, userId);

            // Assert
            verify(lobby).removeBot();
            verify(lobbyRepository).save(lobby);
        }

        @Test
        void addBotShouldThrowExceptionWhenLobbyNotFound() {
            // Arrange
            when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(NotFoundException.class, () ->
                    sut.addBotToLobby(lobbyId, userId));
            verify(lobbyRepository, never()).save(any());
        }

        @Test
        void addBotShouldThrowExceptionWhenUserNotFound() {
            // Arrange
            when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));
            when(findByIdOptionalUserService.findByIdOptional(userId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(NotFoundException.class, () ->
                    sut.addBotToLobby(lobbyId, userId));
            verify(lobby, never()).addBot();
        }
    }
}