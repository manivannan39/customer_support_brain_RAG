package com.supportbrain.service;

import com.supportbrain.entity.KnowledgeGap;
import com.supportbrain.entity.TicketDraft;
import com.supportbrain.enums.FeedbackType;
import com.supportbrain.repository.KnowledgeChunkRepository;
import com.supportbrain.repository.KnowledgeGapRepository;
import com.supportbrain.repository.TicketDraftRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class FeedbackService {
    private final TicketDraftRepository draftRepository;
    private final KnowledgeGapRepository gapRepository;
    private final KnowledgeChunkRepository chunkRepository;

    @Transactional
    public void recordFeedback(UUID draftId, FeedbackType feedbackType, String editedText) {
        log.info("Recording feedback for draft: {} type: {}", draftId, feedbackType);

        TicketDraft draft = draftRepository.findById(draftId)
            .orElseThrow(() -> new RuntimeException("Draft not found: " + draftId));

        // Update draft with feedback
        draft.setFeedback(feedbackType.name());
        if (editedText != null && !editedText.isEmpty()) {
            draft.setFinalText(editedText);
        }
        draftRepository.save(draft);

        // Handle different feedback types
        if (feedbackType == FeedbackType.REJECTED) {
            // Create knowledge gap for admin review
            KnowledgeGap gap = KnowledgeGap.builder()
                .accountId(draft.getAccountId())
                .ticketBody(draft.getTicketBody())
                .topScore(draft.getTopScore())
                .resolved(false)
                .build();
            gapRepository.save(gap);
            log.info("Knowledge gap created for rejected draft");

        } else if (feedbackType == FeedbackType.ACCEPTED) {
            // Increment usefulness on source chunks (in real implementation would need to track which chunks)
            log.info("Draft marked as accepted, could increment chunk usefulness here");
        }

        log.info("Feedback recorded successfully");
    }
}
