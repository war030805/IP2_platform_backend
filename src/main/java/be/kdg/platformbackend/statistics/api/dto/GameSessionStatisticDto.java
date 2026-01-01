package be.kdg.platformbackend.statistics.api.dto;

import java.time.LocalDateTime;

public record GameSessionStatisticDto(
        int totalSessions,
        int wins,
        int losses,
        int draws,
        LocalDateTime lastPlayed,
        double totalHoursPlayed
)  {
}
