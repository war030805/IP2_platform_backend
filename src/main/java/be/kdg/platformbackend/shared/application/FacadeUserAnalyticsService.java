package be.kdg.platformbackend.shared.application;

import java.time.LocalDateTime;

public interface FacadeUserAnalyticsService {
    void sendUserActivityToAnalyticsPlatform(String userId, LocalDateTime timestamp, String GameId, String GameName);
}
