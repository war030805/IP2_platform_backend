package be.kdg.platformbackend.library.api.dto;

import be.kdg.platformbackend.lobby.api.dto.UserLobbyDto;

import java.util.List;
import java.util.UUID;

public record GameStart(UUID gameId, UserLobbyDto host, List<UserLobbyDto> members,  int botCount, String urlFrontEnd) {
}
