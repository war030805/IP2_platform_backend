package be.kdg.platformbackend.chat.application;

import be.kdg.platformbackend.UnitTestHelper;
import be.kdg.platformbackend.chat.domain.*;
import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.shared.application.FacadeFriendshipService;
import be.kdg.platformbackend.shared.application.FacadeLobbyService;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.user.domain.User;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@SpringBootTest
public class ChatServiceTest {

    @InjectMocks
    private ChatService sut;

    @Mock
    private FacadeFriendshipService friendshipService;

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private FacadeLobbyService lobbyService;



    @Test
    public void shouldMakeSystemLobbyMessage() {
        //Arrange
        User user= UnitTestHelper.createOnlineRandomUser();

        var game= UnitTestHelper.createRandomGame();

        var lobby=UnitTestHelper.createAwaitingPublicLobby(user, game);

        String messageText= String.format("%s left", user.getDisplayName());
        ChatType chatType= ChatType.LOBBY;


        given(lobbyService.findByIdOptional(lobby.getId())).willReturn(Optional.of(lobby));


        //Act
        var message= sut.createMessage(
                messageText,
                null,
                ChatId.createFromId(lobby.getId()),
                chatType,
                MessageType.SYSTEM
        );

        //Assert
        verify(messageRepository, times(1)).save(message);
    }

    @Test
    public void shouldNotMakeSystemLobbyMessageWhenLobbyNotFound() {
        //Arrange
        User user= UnitTestHelper.createOnlineRandomUser();


        String messageText= String.format("%s left", user.getDisplayName());

        ChatType chatType= ChatType.LOBBY;

        var lobbyId=LobbyId.random();

        given(lobbyService.findByIdOptional(lobbyId)).willReturn(Optional.empty());


        // Act & Assert
        assertThrows(NotFoundException.class, () -> sut.createMessage(
                messageText,
                null,
                ChatId.createFromId(lobbyId),
                chatType,
                MessageType.PERSON)
        );
    }


    @Test
    public void shouldNotMakeSystemLobbyMessageWhenNotSystemMessage() {
        //Arrange
        User user= UnitTestHelper.createOnlineRandomUser();

        var game= UnitTestHelper.createRandomGame();

        var lobby=UnitTestHelper.createAwaitingPublicLobby(user, game);

        String messageText= String.format("%s left", user.getDisplayName());
        ChatType chatType= ChatType.LOBBY;


        given(lobbyService.findByIdOptional(lobby.getId())).willReturn(Optional.of(lobby));

        // Act & Assert
        assertThrows(ChatException.class, () -> sut.createMessage(
                messageText,
                null,
                ChatId.createFromId(lobby.getId()),
                chatType,
                MessageType.PERSON)
        );
    }







    @Test
    public void shouldMakeSystemFriendMessage() {
        //Arrange
        User user1= UnitTestHelper.createOnlineRandomUser();
        User user2= UnitTestHelper.createOnlineRandomUser();

        var friendship=UnitTestHelper.createFriendship(user1, user2);

        String messageText= String.format("%s invited", user1.getDisplayName());
        ChatType chatType= ChatType.FRIENDS;


        given(friendshipService.findByIdOptional(friendship.getId())).willReturn(Optional.of(friendship));


        //Act
        var message= sut.createMessage(
                messageText,
                null,
                ChatId.createFromId(friendship.getId()),
                chatType,
                MessageType.SYSTEM
        );

        //Assert
        verify(messageRepository, times(1)).save(message);
    }


    @Test
    public void shouldNotMakeSystemFriendMessageWhenNotSystemMessage() {
        //Arrange
        //Arrange
        User user1= UnitTestHelper.createOnlineRandomUser();
        User user2= UnitTestHelper.createOnlineRandomUser();

        var friendship=UnitTestHelper.createFriendship(user1, user2);

        String messageText= String.format("%s invited", user1.getDisplayName());
        ChatType chatType= ChatType.FRIENDS;


        given(friendshipService.findByIdOptional(friendship.getId())).willReturn(Optional.of(friendship));



        // Act & Assert
        assertThrows(ChatException.class, () -> sut.createMessage(
                messageText,
                null,
                ChatId.createFromId(friendship.getId()),
                chatType,
                MessageType.PERSON)
        );
    }


    @Test
    public void shouldNotMakeSystemFriendMessageWhenFriendshipNotFound() {
        //Arrange
        User user= UnitTestHelper.createOnlineRandomUser();


        String messageText= String.format("%s left", user.getDisplayName());

        ChatType chatType= ChatType.FRIENDS;

        var friendshipId= FriendshipId.random();

        given(friendshipService.findByIdOptional(friendshipId)).willReturn(Optional.empty());


        // Act & Assert
        assertThrows(NotFoundException.class, () -> sut.createMessage(
                messageText,
                null,
                ChatId.createFromId(friendshipId),
                chatType,
                MessageType.PERSON)
        );
    }
}