package be.kdg.platformbackend.shared.application;

import be.kdg.platformbackend.analytics.domain.socialAnalytics.FriendRequestStatus;
import be.kdg.platformbackend.analytics.domain.socialAnalytics.SocialAnalyticType;

import java.time.LocalDateTime;

public interface FacadeFriendRequestAnalyticsService {
    void sendFriendRequestStatsToAnalyticsPlatform(String friendRequestId, LocalDateTime timestamp, FriendRequestStatus status, SocialAnalyticType socialAnalyticType);
}
