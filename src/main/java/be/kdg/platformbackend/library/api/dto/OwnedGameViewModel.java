package be.kdg.platformbackend.library.api.dto;

import be.kdg.platformbackend.shop.api.dto.GameDto;

public record OwnedGameViewModel(GameDto gameDto, String userId, int hoursPlayed) {

}