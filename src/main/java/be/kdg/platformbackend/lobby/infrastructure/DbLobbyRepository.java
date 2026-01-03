package be.kdg.platformbackend.lobby.infrastructure;

import be.kdg.platformbackend.lobby.domain.Lobby;
import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.lobby.domain.LobbyRepository;
import be.kdg.platformbackend.lobby.domain.LobbyStatus;
import be.kdg.platformbackend.lobby.infrastructure.jpa.JpaLobbyEntity;
import be.kdg.platformbackend.lobby.infrastructure.jpa.JpaLobbyRepository;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class DbLobbyRepository implements LobbyRepository {

    private final JpaLobbyRepository jpaLobbyRepository;

    public DbLobbyRepository(JpaLobbyRepository jpaLobbyRepository) {
        this.jpaLobbyRepository = jpaLobbyRepository;
    }

    @Override
    public void create(Lobby lobby) {
        JpaLobbyEntity jpaLobbyEntity = JpaLobbyEntity.fromDomain(lobby);
        this.jpaLobbyRepository.save(jpaLobbyEntity);
    }

    @Override
    public Optional<Lobby> findByGameIdPlayerOne(UUID gameId, UUID host) {
        return this.jpaLobbyRepository.findByGameIdAndHost(gameId, host).map(JpaLobbyEntity::toDomain);
    }

    @Override
    public void update(Lobby lobby) {
        JpaLobbyEntity lobbyEntity = jpaLobbyRepository.findById(lobby.getId().id()).orElseThrow(() -> new NotFoundException("Could not find lobby"));
        lobbyEntity.update(lobby);

        this.jpaLobbyRepository.save(lobbyEntity);
    }

    @Override
    public Optional<Lobby> findById(LobbyId lobbyId) {
        return jpaLobbyRepository.findById(lobbyId.id())
                .map(JpaLobbyEntity::toDomain);
    }

    @Override
    public void save(Lobby lobby) {
        jpaLobbyRepository.save(JpaLobbyEntity.fromDomain(lobby));
    }

    @Override
    public List<Lobby> findByGameId(GameId gameId) {
        return jpaLobbyRepository.findByGameId(gameId.id()).stream()
                .map(JpaLobbyEntity::toDomain)
                .toList();
    }

    @Override
    public void delete(LobbyId id) {
        jpaLobbyRepository.deleteById(id.id());
    }

    @Override
    public List<Lobby> findAllPublicLobbiesByGameId(GameId gameId) {
        return jpaLobbyRepository.findAllLobbiesByGameIdAndPrivateLobby(gameId.id(), false).stream()
                .map(JpaLobbyEntity::toDomain)
                .toList();
    }

    @Override
    public List<Lobby> findAllLobbiesWhereIsPartOf(UserId userId) {
        return jpaLobbyRepository.findAllLobbiesWhereIsPartOf(userId.id())
                .stream()
                .map(JpaLobbyEntity::toDomain)
                .toList();
    }

    @Override
    public List<Lobby> findAllLobbiesStillAwaitingPlayers() {
        return jpaLobbyRepository.findAllByStatus(LobbyStatus.AWAITING_PLAYERS)
                .stream()
                .map(JpaLobbyEntity::toDomain)
                .toList();
    }

}
