package be.kdg.platformbackend.lobby.domain;

import be.kdg.platformbackend.lobby.infrastructure.jpa.JpaLobbyEntity;
import be.kdg.platformbackend.lobby.infrastructure.jpa.JpaLobbyRepository;

import java.util.Optional;
import java.util.UUID;

public interface LobbyRepository {
    void create (Lobby lobby);
    Optional<Lobby> findByGameIdPlayerOne(UUID gameId,UUID playerOne);
    void update(Lobby lobby);
}
