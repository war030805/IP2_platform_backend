package be.kdg.platformbackend.chat.domain;

import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.lobby.domain.LobbyId;

import java.util.List;

public interface MessageRepository {
    void save(Message message);

    List<Message> findAllByFriendshipId(FriendshipId friendshipId);

    List<Message> findAllByLobbyId(LobbyId lobbyId);

    void deleteAllMessagesByLobbyId(LobbyId lobbyId);
}
