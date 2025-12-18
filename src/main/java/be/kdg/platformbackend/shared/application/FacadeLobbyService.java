package be.kdg.platformbackend.shared.application;

import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.user.domain.UserId;

import java.util.Optional;

public interface FacadeLobbyService {
    Optional<Boolean> isPartOfLobbyOptional(UserId posMember, LobbyId lobbyId);
}
