package be.kdg.platformbackend.lobby.application;

import be.kdg.platformbackend.UnitTestHelper;
import be.kdg.platformbackend.lobby.application.lobbyEventPublisher.LobbyEventPublisher;
import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.lobby.domain.LobbyRepository;
import be.kdg.platformbackend.shared.application.FacadeUserService;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LobbyServiceTest {
    @InjectMocks
    private LobbyService sut;

    @Mock
    private FacadeUserService userService;

    @Mock
    private LobbyRepository lobbyRepository;

    @Mock
    private LobbyEventPublisher lobbyEventPublisher;

    @Mock
    private RestClient.Builder builder;

    @Nested
    class leaveLobby {
        @Test
        public void shouldLeaveLobbyAndPlayerLeftEventWhenMemberLeaves() {
            // Arrange
            var host = UnitTestHelper.createRandomUser();

            List<User> members = UnitTestHelper.createRandomUsers(4);

            var leaver = members.getFirst();

            var game = UnitTestHelper.createRandomGame();

            var lobby = UnitTestHelper.createPublicLobby(host, game, members);

            when(userService.findByIdOptional(leaver.getId())).thenReturn(Optional.of(leaver));
            when(lobbyRepository.findById(lobby.getId())).thenReturn(Optional.of(lobby));
            when(userService.findByIdOptional(host.getId())).thenReturn(Optional.of(host));

            // Act
            var returnLobby = sut.leaveLobby(leaver.getId(), lobby.getId());

            // Assert
            verify(lobbyEventPublisher).playerLeftLobbyEventPublisher(returnLobby, leaver, host, host.getId());

            verify(lobbyRepository).save(returnLobby);
        }


        @Test
        public void shouldLeaveLobbyAndNewHostAndPlayerLeftEventWhenHostLeavesWithMembersInLobby() {
            // Arrange
            var host = UnitTestHelper.createRandomUser();

            List<User> members = UnitTestHelper.createRandomUsers(1);

            var newHost=members.getFirst();

            var game = UnitTestHelper.createRandomGame();

            var lobby = UnitTestHelper.createPublicLobby(host, game, members);


            when(userService.findByIdOptional(newHost.getId())).thenReturn(Optional.of(newHost));
            when(lobbyRepository.findById(lobby.getId())).thenReturn(Optional.of(lobby));
            when(userService.findByIdOptional(host.getId())).thenReturn(Optional.of(host));

            // Act
            var returnLobby = sut.leaveLobby(host.getId(), lobby.getId());

            // Assert
            verify(lobbyEventPublisher).playerLeftLobbyEventPublisher(returnLobby, host, newHost, host.getId());

            verify(lobbyRepository).save(returnLobby);
        }

        @Test
        public void shouldLeaveLobbyAndLobbyRemovedAndLobbyRemovedEventWhenHostLeavesWithNoMembersInLobby() {
            // Arrange
            var host = UnitTestHelper.createRandomUser();

            var game = UnitTestHelper.createRandomGame();

            var lobby = UnitTestHelper.createPublicLobby(host, game);


            when(lobbyRepository.findById(lobby.getId())).thenReturn(Optional.of(lobby));
            when(userService.findByIdOptional(host.getId())).thenReturn(Optional.of(host));

            // Act
            sut.leaveLobby(host.getId(), lobby.getId());

            // Assert
            verify(lobbyEventPublisher).lobbyRemovedEventPublisher(lobby.getId());

            verify(lobbyRepository).delete(lobby.getId());
        }


        @Test
        public void shouldNotLeaveLobbyWhenLobbyNotExists() {
            // Arrange
            var host = UnitTestHelper.createRandomUser();

            var lobbyId=LobbyId.random();

            when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.empty());
            when(userService.findByIdOptional(host.getId())).thenReturn(Optional.of(host));

            // Act & Assert
            Assertions.assertThrows(NotFoundException.class, () -> sut.leaveLobby(host.getId(), lobbyId));
        }

        @Test
        public void shouldNotLeaveLobbyWhenUserNotExists() {
            // Arrange
            var host = UnitTestHelper.createRandomUser();

            var game = UnitTestHelper.createRandomGame();

            var lobby = UnitTestHelper.createPublicLobby(host, game);

            var leaverId= UserId.random();


            when(userService.findByIdOptional(leaverId)).thenReturn(Optional.empty());

            // Act & Assert
            Assertions.assertThrows(NotFoundException.class, () -> sut.leaveLobby(leaverId, lobby.getId()));
        }
    }
}