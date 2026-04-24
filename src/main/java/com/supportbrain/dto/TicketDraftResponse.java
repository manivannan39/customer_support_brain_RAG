package com.supportbrain.dto;

import com.supportbrain.enums.Confidence;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketDraftResponse {
    private UUID ticketId;
    private String draftText;
    private Confidence confidence;
    private Double topScore;
    private Integer tokensUsed;
    private List<SourceChunkResponse> sources;
    private Boolean escalated;
}
