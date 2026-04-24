package com.supportbrain.controller;

import com.supportbrain.dto.AnalyticsResponse;
import com.supportbrain.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Slf4j
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    @GetMapping("/drafts")
    public ResponseEntity<AnalyticsResponse> getDraftAnalytics(
        @RequestHeader("X-Account-Id") UUID accountId,
        @RequestParam(required = false) LocalDateTime startDate,
        @RequestParam(required = false) LocalDateTime endDate) {

        log.info("Fetching analytics for account: {}", accountId);

        // Default to last 30 days if not specified
        if (endDate == null) {
            endDate = LocalDateTime.now();
        }
        if (startDate == null) {
            startDate = endDate.minusDays(30);
        }

        AnalyticsResponse response = analyticsService.getDashboard(accountId, startDate, endDate);

        return ResponseEntity.ok(response);
    }
}
