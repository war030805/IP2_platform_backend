package be.kdg.platformbackend.shared.application;


import java.time.LocalDateTime;

public interface FacadeShopAnalyticsService {
    void sendPurchaseActivityToAnalyticsPlatform(String GameId, String GameName, LocalDateTime timestamp,  double price);
}
