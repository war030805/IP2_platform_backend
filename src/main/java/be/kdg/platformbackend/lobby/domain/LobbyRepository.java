package be.kdg.platformbackend.lobby.domain;

import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LobbyRepository {
    void create (Lobby lobby);
    Optional<Lobby> findByGameIdPlayerOne(UUID gameId,UUID playerOne);
    void update(Lobby lobby);

    Optional<Lobby> findById(LobbyId lobbyId);

    void save(Lobby lobby);

    List<Lobby> findByGameId(GameId gameId);

    void delete(LobbyId id);

    List<Lobby> findAllLobbiesStillAwaitingPlayers();


    List<Lobby> findAllPublicLobbiesByGameId(GameId gameId);

    List<Lobby> findAllLobbiesWhereIsPartOf(UserId userId);
}
