package be.kdg.platformbackend.lobby.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaLobbyRepository extends JpaRepository<JpaLobbyEntity, UUID> {
    Optional<JpaLobbyEntity> findByGameIdAndHost(UUID gameId,UUID host);

    List<JpaLobbyEntity> findByGameId(UUID gameId);


    List<JpaLobbyEntity> findAllLobbiesByGameIdAndPrivateLobby(UUID gameId, boolean privateLobby);
}
