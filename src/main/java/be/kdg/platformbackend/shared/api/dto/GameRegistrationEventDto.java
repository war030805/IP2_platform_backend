package be.kdg.platformbackend.shared.api.dto;

import be.kdg.platformbackend.shop.domain.game.GameGenre;
import be.kdg.platformbackend.shop.domain.game.GameStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record GameRegistrationEventDto(
        UUID id,
        String name,
        String description,
        String image,
        List<GameGenre> genre,
        int rating,
        GameStatus status,
        BigDecimal price,
        BigDecimal reducedPrice,
        String backendUrl,
        String frontendUrl,
        int maxPlayers,
        int minPlayers,
        List<AchievementRegistrationEventDto> achievements
) {}
