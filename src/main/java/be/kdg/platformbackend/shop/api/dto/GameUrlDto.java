package be.kdg.platformbackend.shop.api.dto;

import be.kdg.platformbackend.shop.domain.game.Game;

import java.util.UUID;

public record GameUrlDto(UUID id, String gameUrl) {
    public static GameUrlDto fromDomain(Game game) {
        return new GameUrlDto(
                game.getId().id(),
                game.getBackendStartUrl()
        );
    }
}
