package be.kdg.platformbackend.analytics.api.dto;

import be.kdg.platformbackend.analytics.domain.socialAnalytics.FriendRequestStatus;
import be.kdg.platformbackend.analytics.domain.socialAnalytics.SocialAnalyticType;

import java.time.LocalDateTime;

public record FriendRequestActivityDto(String friendRequestId, LocalDateTime timestamp, FriendRequestStatus friendRequestStatus, SocialAnalyticType socialAnalyticType) {
}
