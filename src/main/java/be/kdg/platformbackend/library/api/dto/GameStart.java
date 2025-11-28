package be.kdg.platformbackend.library.api.dto;

import java.util.UUID;

public record GameStart(UUID gameId, UUID player1, UUID player2, String urlFrontEnd) {
}
