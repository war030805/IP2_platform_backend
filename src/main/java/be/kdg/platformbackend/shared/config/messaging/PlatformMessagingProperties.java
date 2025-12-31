package be.kdg.platformbackend.shared.config.messaging;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Getter
@Setter
@ConfigurationProperties(prefix = "messaging.platform")
public class PlatformMessagingProperties {
    private String exchange;// platform-exchange
    private Achievements achievements; // achievement_key + achievement_queue
    private AchievementProgress achievementProgress;
    private UserAnalytics userAnalytics;
    private ShopAnalytics shopAnalytics;
    private GameRegistration gameRegistration;
    private GameSession gameSession;
    private GameStats gameStats;
    private SocialAnalytics socialAnalytics;


    @Getter
    @Setter
    public static class Achievements{
        private String key;
        private String queue;
    }

    @Getter
    @Setter
    public static class AchievementProgress{
        private String key;
        private String queue;
    }

    @Getter
    @Setter
    public static class UserAnalytics{
        private String exchange;
        private UserActivity userActivity;
    }

    @Getter
    @Setter
    public static class UserActivity{
        private String key;
        private String queue;
    }

    @Getter
    @Setter
    public static class ShopAnalytics{
        private String exchange;
        private GameRevenue gameRevenue;
    }

    @Getter
    @Setter
    public static class GameRevenue{
        private String key;
        private String queue;
    }

    @Getter
    @Setter
    public static class GameRegistration{
        private String key;
        private String queue;
    }

    @Getter
    @Setter
    public static class GameSession{
        private String key;
        private String queue;
    }

    @Getter
    @Setter
    public static class GameStats{
        private String exchange;
        private String key;
        private String queue;
    }

    @Getter
    @Setter
    public static class SocialAnalytics{
        private String exchange;
        private FriendRequest friendRequest;
        private LobbyInvite lobbyInvite;
    }

    @Getter
    @Setter
    public static class FriendRequest{
        private String key;
        private String queue;
    }

    @Getter
    @Setter
    public static class LobbyInvite{
        private String key;
        private String queue;
    }
}
