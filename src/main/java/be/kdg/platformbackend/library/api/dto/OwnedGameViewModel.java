package be.kdg.platformbackend.library.api.dto;

import be.kdg.platformbackend.shop.api.dto.GameDto;

import java.time.LocalDateTime;

public record OwnedGameViewModel(GameDto gameDto, String userId, int hoursPlayed, LocalDateTime lastPlayedTime) {

}