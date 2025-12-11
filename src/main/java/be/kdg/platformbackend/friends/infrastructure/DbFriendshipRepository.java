package be.kdg.platformbackend.friends.infrastructure;

import be.kdg.platformbackend.friends.domain.Friendship;
import be.kdg.platformbackend.friends.domain.FriendshipRepository;
import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.friends.infrastructure.jpa.JpaFriendshipEntity;
import be.kdg.platformbackend.friends.infrastructure.jpa.JpaFriendshipRepository;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class DbFriendshipRepository implements FriendshipRepository {
    private final JpaFriendshipRepository jpaFriendshipRepository;

    public DbFriendshipRepository(JpaFriendshipRepository jpaFriendshipRepository) {
        this.jpaFriendshipRepository = jpaFriendshipRepository;
    }

    @Override
    public List<Friendship> getFriendshipByUserId(UUID userId) {
        return jpaFriendshipRepository.findByUserAIdOrUserBId(userId, userId)
                .stream()
                .map(JpaFriendshipEntity::toDomain)
                .toList();
    }

    @Override
    public void addFriendship(Friendship friendship) {
        var entity = JpaFriendshipEntity.fromDomain(friendship);

        jpaFriendshipRepository.save(entity);
    }

    @Override
    public Optional<Friendship> getFriendshipById(FriendshipId friendshipId) {
        return jpaFriendshipRepository.findById(friendshipId.id())
                .map(JpaFriendshipEntity::toDomain);
    }

    @Override
    public void deleteFriendship(Friendship friendship) {
        jpaFriendshipRepository.delete(JpaFriendshipEntity.fromDomain(friendship));
    }

    @Override
    public boolean existsByUsers(UserId userId, UserId otherUserId) {
        return jpaFriendshipRepository.existsByUserAIdAndUserBId(userId.id(), otherUserId.id()) ||
               jpaFriendshipRepository.existsByUserAIdAndUserBId(otherUserId.id(), userId.id());
    }
}
