package com.supportbrain.service;

import com.supportbrain.dto.AnalyticsResponse;
import com.supportbrain.repository.TicketDraftRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class AnalyticsService {
    private final TicketDraftRepository draftRepository;

    public AnalyticsResponse getDashboard(UUID accountId, LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Getting analytics for account: {} from {} to {}", accountId, startDate, endDate);

        Long totalDrafts = (long) draftRepository.findByAccountIdAndCreatedAtBetween(accountId, startDate, endDate).size();
        Long acceptedCount = draftRepository.countByFeedback(accountId, "ACCEPTED");
        Long editedCount = draftRepository.countByFeedback(accountId, "EDITED");
        Long rejectedCount = draftRepository.countByFeedback(accountId, "REJECTED");
        Long escalatedCount = draftRepository.countEscalated(accountId);
        Double avgTopScore = draftRepository.getAverageTopScore(accountId);

        if (avgTopScore == null) {
            avgTopScore = 0.0;
        }

        long acceptedAndEdited = acceptedCount + editedCount;
        double acceptanceRate = totalDrafts > 0 ? (double) acceptedAndEdited / totalDrafts * 100 : 0.0;

        return AnalyticsResponse.builder()
            .totalDrafts(Math.toIntExact(totalDrafts))
            .acceptedCount(Math.toIntExact(acceptedCount))
            .editedCount(Math.toIntExact(editedCount))
            .rejectedCount(Math.toIntExact(rejectedCount))
            .escalatedCount(Math.toIntExact(escalatedCount))
            .acceptanceRate(acceptanceRate)
            .avgTopScore(avgTopScore)
            .build();
    }
}
