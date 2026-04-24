package com.supportbrain.repository;

import com.supportbrain.entity.TicketDraft;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface TicketDraftRepository extends JpaRepository<TicketDraft, UUID> {
    List<TicketDraft> findByAccountId(UUID accountId);

    List<TicketDraft> findByAccountIdAndCreatedAtBetween(UUID accountId, LocalDateTime start, LocalDateTime end);

    @Query("SELECT COUNT(td) FROM TicketDraft td WHERE td.accountId = :acctId AND td.feedback = :feedback")
    Long countByFeedback(@Param("acctId") UUID acctId, @Param("feedback") String feedback);

    @Query("SELECT AVG(td.topScore) FROM TicketDraft td WHERE td.accountId = :acctId AND td.topScore IS NOT NULL")
    Double getAverageTopScore(@Param("acctId") UUID acctId);

    @Query("SELECT COUNT(td) FROM TicketDraft td WHERE td.accountId = :acctId AND td.confidence = 'LOW'")
    Long countEscalated(@Param("acctId") UUID acctId);
}
