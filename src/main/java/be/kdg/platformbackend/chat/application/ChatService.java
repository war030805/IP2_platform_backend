package be.kdg.platformbackend.chat.application;

import be.kdg.platformbackend.chat.domain.Message;
import be.kdg.platformbackend.chat.domain.MessageRepository;
import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.shared.application.FacadeFriendshipService;
import be.kdg.platformbackend.shared.application.FacadeUserService;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ChatService {
    private final MessageRepository messageRepository;
    private final FacadeFriendshipService friendshipService;
    private final FacadeUserService userService;

    public ChatService(MessageRepository messageRepository, FacadeFriendshipService friendshipService, FacadeUserService userService) {
        this.messageRepository = messageRepository;
        this.friendshipService = friendshipService;
        this.userService = userService;
    }

    public Message createMessage(String messageText, UserId sender, FriendshipId friendshipId) {
        checkFriendChipIsRight(sender, friendshipId);

        Message message= Message.createMessage(
                messageText,
                sender,
                friendshipId
        );

        messageRepository.save(message);
        return message;
    }



    public List<Message> getAllOfFriendship(FriendshipId friendshipId, UserId userId) {
        checkFriendChipIsRight(userId, friendshipId);

        return messageRepository.findAllByFriendshipId(friendshipId);
    }


    private void checkFriendChipIsRight(UserId posMember, FriendshipId friendshipId) {
        userService.findByIdOptional(posMember)
                .orElseThrow(posMember::notFound);

        boolean friendShipIsRight=friendshipService.areFriendsOptional(friendshipId, posMember)
                .orElseThrow(friendshipId::notFound);

        if (!friendShipIsRight) {
            throw new IllegalArgumentException("sender is not a part of friendship");
        }
    }
}
