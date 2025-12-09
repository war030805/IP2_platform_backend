package be.kdg.platformbackend.shared.api.dto;

import be.kdg.platformbackend.shop.domain.game.GameGenre;
import be.kdg.platformbackend.shop.domain.game.GameStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class GameRegistrationEvent {
    private UUID id;
    private String name;
    private String description;
    private String image;
    private List<GameGenre> genre;
    private int rating;
    private GameStatus status;
    private double price;
    private double reducedPrice;
    private String link;
    private int maxPlayers;
    private int minPlayers;
}
