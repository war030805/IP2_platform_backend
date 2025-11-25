package be.kdg.platformbackend.library.api.dto;

public record OwnedGameDto (String userId, String gameId, int hoursPlayed) {

}
