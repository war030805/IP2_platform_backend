package be.kdg.platformbackend.chat.application;

import be.kdg.platformbackend.chat.domain.*;
import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.shared.application.FacadeFindByIdOptionalUserService;
import be.kdg.platformbackend.shared.application.FacadeFriendshipService;
import be.kdg.platformbackend.shared.application.FacadeLobbyService;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ChatService {
    private final MessageRepository messageRepository;
    private final FacadeFriendshipService friendshipService;
    private final FacadeFindByIdOptionalUserService findByIdOptionalUserService;
    private final FacadeLobbyService lobbyService;

    public ChatService(MessageRepository messageRepository, FacadeFriendshipService friendshipService, FacadeFindByIdOptionalUserService findByIdOptionalUserService, FacadeLobbyService lobbyService) {
        this.messageRepository = messageRepository;
        this.friendshipService = friendshipService;
        this.findByIdOptionalUserService = findByIdOptionalUserService;
        this.lobbyService = lobbyService;
    }

    public Message createMessage(String messageText, UserId sender, ChatId chatId, ChatType chatType, MessageType messageType) {
        switch (chatType) {
            case LOBBY -> checkPartOfLobbyAndExists(sender, new LobbyId(chatId.id()));
            case FRIENDS -> checkFriendshipIsRight(sender, new FriendshipId(chatId.id()));
        }


        Message message= Message.createMessage(
                messageText,
                sender,
                chatId,
                chatType,
                messageType
        );

        messageRepository.save(message);
        return message;
    }



    public List<Message> getAllOfFriendship(FriendshipId friendshipId, UserId userId) {
        checkFriendshipIsRight(userId, friendshipId);

        return messageRepository.findAllByFriendshipId(friendshipId);
    }


    private void checkFriendshipIsRight(UserId posMember, FriendshipId friendshipId) {
        if (posMember==null) {
            friendshipService.findByIdOptional(friendshipId)
                    .orElseThrow(friendshipId::notFound);

            return;
        }
        findByIdOptionalUserService.findByIdOptional(posMember)
                .orElseThrow(posMember::notFound);

        boolean friendShipIsRight=friendshipService.areFriendsOptional(friendshipId, posMember)
                .orElseThrow(friendshipId::notFound);

        if (!friendShipIsRight) {
            throw new IllegalArgumentException("sender is not a part of friendship");
        }
    }
    private void checkPartOfLobbyAndExists(UserId posMember, LobbyId lobbyId) {
        if (posMember==null) {
            lobbyService.findByIdOptional(lobbyId)
                    .orElseThrow(lobbyId::notFound);

            return;
        }

        findByIdOptionalUserService.findByIdOptional(posMember)
                .orElseThrow(posMember::notFound);

        boolean isPartOfLobby= lobbyService.isPartOfLobbyOptional(posMember, lobbyId)
                .orElseThrow(lobbyId::notFound);


        if (!isPartOfLobby) {
            throw new ChatException("send is not part of lobby");
        }
    }

    public List<Message> getAllOfLobby(LobbyId lobbyId, UserId userId) {
        checkPartOfLobbyAndExists(userId, lobbyId);

        return messageRepository.findAllByLobbyId(lobbyId);
    }

    public void removeMessages(LobbyId lobbyId) {
        messageRepository.deleteAllMessagesByLobbyId(lobbyId);
    }
}
