package com.supportbrain.repository;

import com.supportbrain.entity.KnowledgeGap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface KnowledgeGapRepository extends JpaRepository<KnowledgeGap, UUID> {
    List<KnowledgeGap> findByAccountId(UUID accountId);

    List<KnowledgeGap> findByAccountIdAndResolved(UUID accountId, Boolean resolved);

    @Query("SELECT kg FROM KnowledgeGap kg WHERE kg.accountId = :acctId AND kg.resolved = false ORDER BY kg.topScore ASC")
    List<KnowledgeGap> findUnresolvedGaps(@Param("acctId") UUID acctId);
}
