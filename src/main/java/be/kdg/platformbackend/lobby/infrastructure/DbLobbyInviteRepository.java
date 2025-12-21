package be.kdg.platformbackend.lobby.infrastructure;

import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.lobby.domain.lobbyInvite.LobbyInvite;
import be.kdg.platformbackend.lobby.domain.lobbyInvite.LobbyInviteId;
import be.kdg.platformbackend.lobby.domain.lobbyInvite.LobbyInviteRepository;
import be.kdg.platformbackend.lobby.infrastructure.jpa.JpaLobbyEntity;
import be.kdg.platformbackend.lobby.infrastructure.jpa.JpaLobbyInviteEntity;
import be.kdg.platformbackend.lobby.infrastructure.jpa.JpaLobbyInviteRepository;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class DbLobbyInviteRepository implements LobbyInviteRepository {
    private final JpaLobbyInviteRepository jpaLobbyInviteRepository;

    public DbLobbyInviteRepository(JpaLobbyInviteRepository jpaLobbyInviteRepository) {
        this.jpaLobbyInviteRepository = jpaLobbyInviteRepository;
    }

    @Override
    public void save(LobbyInvite lobbyInvite) {
        jpaLobbyInviteRepository.save(
                JpaLobbyInviteEntity.fromDomain(lobbyInvite)
        );
    }

    @Override
    public List<LobbyInvite> findLobbyInvitesByUserIdSeenInlastTime(UserId userId, boolean seen, LocalDateTime localDateTime) {
        return jpaLobbyInviteRepository.findLobbyInvitesByUserIdSeenInlastTime(userId.id(), seen, localDateTime)
                .stream()
                .map(JpaLobbyInviteEntity::toDomain)
                .toList();
    }

    @Override
    public void saveAll(List<LobbyInvite> lobbyInvites) {
        jpaLobbyInviteRepository.saveAll(lobbyInvites.stream()
                .map(JpaLobbyInviteEntity::fromDomain)
                .toList()
        );
    }

    @Override
    public Optional<LobbyInvite> findById(LobbyInviteId lobbyInviteId) {
        return jpaLobbyInviteRepository.findById(lobbyInviteId.id())
                .map(JpaLobbyInviteEntity::toDomain);
    }

    @Override
    public List<LobbyInvite> findLobbyInvitesByUserIdAndLobbyId(UserId userId, LobbyId lobbyId) {
        return jpaLobbyInviteRepository.findLobbyInvitesByUserIdAndLobbyId(userId.id(), lobbyId.id())
                .stream()
                .map(JpaLobbyInviteEntity::toDomain)
                .toList();
    }
}
