package be.kdg.platformbackend.shared.application;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public interface FacadeUserAnalyticsService {
    void sendUserActivityToAnalyticsPlatform(String userId, LocalDateTime timestamp, String GameId, String GameName);
}
