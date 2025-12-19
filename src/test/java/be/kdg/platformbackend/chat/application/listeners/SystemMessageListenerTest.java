package be.kdg.platformbackend.chat.application.listeners;

import be.kdg.platformbackend.TestHelper;
import be.kdg.platformbackend.UnitTestHelper;
import be.kdg.platformbackend.chat.application.ChatService;
import be.kdg.platformbackend.chat.domain.ChatId;
import be.kdg.platformbackend.chat.domain.ChatType;
import be.kdg.platformbackend.chat.domain.MessageRepository;
import be.kdg.platformbackend.chat.domain.listener.SystemMessageMessage;
import be.kdg.platformbackend.friends.domain.FriendRequestRepository;
import be.kdg.platformbackend.friends.domain.FriendshipRepository;
import be.kdg.platformbackend.lobby.domain.LobbyRepository;
import be.kdg.platformbackend.shop.domain.GamesRepository;
import be.kdg.platformbackend.shop.domain.PurchaseRepository;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserRepository;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;

import static org.mockito.BDDMockito.given;

@SpringBootTest
public class SystemMessageListenerTest {
    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;

    @InjectMocks
    private ChatService chatService;


    @Mock
    private FriendshipRepository friendshipRepository;

    @Mock
    private FriendRequestRepository friendRequestRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private GamesRepository games;

    @Mock
    private PurchaseRepository purchases;

    @Mock
    private LobbyRepository lobbyRepository;



    @Test
    public void shouldMakeMessage() {
        //Arrange
        User user= UnitTestHelper.createRandomUser();

        var game= UnitTestHelper.createRandomGame();

        var lobby=UnitTestHelper.createLobby(user, game);

        String message= String.format("%s left", user.getDisplayName());
        ChatType chatType= ChatType.LOBBY;


        var event= new SystemMessageMessage(
                this,
                message,
                new ChatId(lobby.getId().id()),
                chatType
        );

        given(userRepository.findById(user.getId())).willReturn(Optional.of(user));
        given(games.findById(game.getId().id())).willReturn(Optional.of(game));
        given(lobbyRepository.findById(lobby.getId())).willReturn(Optional.of(lobby));


        //Act
        applicationEventPublisher.publishEvent(event);

        //Assert

    }
}