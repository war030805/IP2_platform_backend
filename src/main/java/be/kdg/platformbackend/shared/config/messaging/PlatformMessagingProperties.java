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
    private String exchange; // platform-exchange
    private Achievements achievements; // achievement_key + achievement_queue
    private AchievementProgress achievementProgress;
    private Analytics analytics;
    private GameRegistration gameRegistration;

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
    public static class Analytics{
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
    public static class GameRegistration{
        private String key;
        private String queue;
    }
}
