package be.kdg.platformbackend.shared.application;

import be.kdg.platformbackend.statistics.domain.GameSessionStatus;

import java.time.LocalDateTime;

public interface FacadeGameStatsAnalyticsSercice {
    void sendGameStatsToAnalyticsPlatform(String userId , String gameId, String gameName, String sessionId, GameSessionStatus gameSessionStatus, LocalDateTime starttime, LocalDateTime endtime);
}
