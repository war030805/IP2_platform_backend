package be.kdg.platformbackend.statistics.api.dto;

public record GameTimePlayedDto(
    String gameId,
    String gameName,
    double hoursPlayed
    )
{}
