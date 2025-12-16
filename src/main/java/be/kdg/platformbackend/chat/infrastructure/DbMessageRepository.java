package be.kdg.platformbackend.chat.infrastructure;

import be.kdg.platformbackend.chat.domain.Message;
import be.kdg.platformbackend.chat.domain.MessageRepository;
import be.kdg.platformbackend.chat.infrastructure.jpa.JpaMessageEntity;
import be.kdg.platformbackend.chat.infrastructure.jpa.JpaMessageRepository;
import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import org.springframework.stereotype.Repository;

import java.util.List;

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
        return jpaMessageRepository.findAllByFriendshipId(friendshipId.id())
                .stream()
                .map(JpaMessageEntity::toDomain)
                .toList();
    }
}
