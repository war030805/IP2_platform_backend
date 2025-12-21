package be.kdg.platformbackend.lobby.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface JpaLobbyInviteRepository extends JpaRepository<JpaLobbyInviteEntity, UUID> {

    @Query("""
            SELECT li
            FROM JpaLobbyInviteEntity li
            WHERE li.seen= :seen AND li.invitedId= :invitedId AND li.inviteDateTime > :localDateTime
            """)
    List<JpaLobbyInviteEntity> findLobbyInvitesByUserIdSeenInlastTime(UUID invitedId, boolean seen, LocalDateTime localDateTime);

    @Query("""
            SELECT li
            FROM JpaLobbyInviteEntity li
            WHERE li.invitedId= :userId AND li.lobbyId= :lobbyId
            """)
    List<JpaLobbyInviteEntity> findLobbyInvitesByUserIdAndLobbyId(UUID userId, UUID lobbyId);
}
