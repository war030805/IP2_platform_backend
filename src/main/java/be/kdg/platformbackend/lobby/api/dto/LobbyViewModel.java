package be.kdg.platformbackend.lobby.api.dto;

import java.util.List;
import java.util.UUID;

public record LobbyViewModel(String gameId, String host,
                             List<UUID> members, String status)
{

}
