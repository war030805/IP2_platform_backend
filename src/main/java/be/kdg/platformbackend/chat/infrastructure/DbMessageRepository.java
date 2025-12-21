package be.kdg.platformbackend.chat.infrastructure;

import be.kdg.platformbackend.chat.domain.ChatType;
import be.kdg.platformbackend.chat.domain.Message;
import be.kdg.platformbackend.chat.domain.MessageRepository;
import be.kdg.platformbackend.chat.infrastructure.jpa.JpaMessageEntity;
import be.kdg.platformbackend.chat.infrastructure.jpa.JpaMessageRepository;
import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.lobby.domain.LobbyId;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

@Slf4j
@Repository
public class DbMessageRepository implements MessageRepository {
    private final JpaMessageRepository jpaMessageRepository;

    public DbMessageRepository(JpaMessageRepository jpaMessageRepository) {
        this.jpaMessageRepository = jpaMessageRepository;
    }


    @Override
    public void save(Message message) {
        jpaMessageRepository.save(JpaMessageEntity.fromDomain(message));
    }

    @Override
    public List<Message> findAllByFriendshipId(FriendshipId friendshipId) {
        return jpaMessageRepository.findAllByChatIdAndType(friendshipId.id(), ChatType.FRIENDS)
                .stream()
                .map(JpaMessageEntity::toDomain)
                .toList();
    }

    @Override
    public List<Message> findAllByLobbyId(LobbyId lobbyId) {
        return jpaMessageRepository.findAllByChatIdAndType(lobbyId.id(), ChatType.LOBBY)
                .stream()
                .map(JpaMessageEntity::toDomain)
                .toList();
    }

    @Override
    public void deleteAllMessagesByLobbyId(LobbyId lobbyId) {
        jpaMessageRepository.deleteByChatIdAndType(lobbyId.id(), ChatType.LOBBY);
    }
}
