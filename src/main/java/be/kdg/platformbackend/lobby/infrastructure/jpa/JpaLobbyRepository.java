package be.kdg.platformbackend.lobby.infrastructure.jpa;

import be.kdg.platformbackend.lobby.domain.LobbyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaLobbyRepository extends JpaRepository<JpaLobbyEntity, UUID> {
    Optional<JpaLobbyEntity> findByGameIdAndHost(UUID gameId, UUID host);

    List<JpaLobbyEntity> findByGameId(UUID gameId);

    @Query("""
                SELECT l
                FROM JpaLobbyEntity l
                WHERE l.status = :status
            """)
    List<JpaLobbyEntity> findAllByStatus(LobbyStatus status);


    List<JpaLobbyEntity> findAllLobbiesByGameIdAndPrivateLobby(UUID gameId, boolean privateLobby);

    @Query("""
                SELECT l
                FROM JpaLobbyEntity l
                LEFT JOIN l.members m
                WHERE m = :userId OR l.host = :userId
            """)
    List<JpaLobbyEntity> findAllLobbiesWhereIsPartOf(UUID userId);
}
