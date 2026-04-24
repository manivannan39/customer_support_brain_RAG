package com.supportbrain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsResponse {
    private Integer totalDrafts;
    private Integer acceptedCount;
    private Integer editedCount;
    private Integer rejectedCount;
    private Double acceptanceRate;
    private Double avgTopScore;
    private Integer escalatedCount;
}
