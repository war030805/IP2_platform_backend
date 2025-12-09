package be.kdg.platformbackend.shared.api.dto;

import be.kdg.platformbackend.shop.domain.game.GameGenre;
import be.kdg.platformbackend.shop.domain.game.GameStatus;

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
        double price,
        double reducedPrice,
        String link,
        int maxPlayers,
        int minPlayers
) {}
