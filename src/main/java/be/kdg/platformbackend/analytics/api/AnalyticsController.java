package be.kdg.platformbackend.analytics.api;

import be.kdg.platformbackend.analytics.api.dto.UserActivityDto;
import be.kdg.platformbackend.analytics.application.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @PostMapping("/platform-analytics")
    public ResponseEntity<Void> sendUserActivityToAnalyticsPlatform(@RequestBody UserActivityDto dto) {
        analyticsService.sendUserActivityToAnalyticsPlatform(dto);
        return ResponseEntity.ok().build();
    }


}
