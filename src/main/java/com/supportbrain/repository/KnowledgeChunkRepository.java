package com.supportbrain.repository;

import com.supportbrain.dto.ScoredChunk;
import com.supportbrain.entity.KnowledgeChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface KnowledgeChunkRepository extends JpaRepository<KnowledgeChunk, UUID> {

    @Query(value = """
        SELECT *,
        1 - (embedding <=> CAST(:vec AS vector)) AS score
        FROM knowledge_chunks
        WHERE account_id = :acctId
        ORDER BY embedding <=> CAST(:vec AS vector)
        LIMIT :k
        """, nativeQuery = true)
    List<KnowledgeChunk> findTopKByVectorSimilarity(
        @Param("vec") String vec,
        @Param("k") int k,
        @Param("acctId") UUID acctId);

    List<KnowledgeChunk> findByAccountId(UUID accountId);

    List<KnowledgeChunk> findByAccountIdAndSourceType(UUID accountId, String sourceType);

    @Modifying
    @Query("DELETE FROM KnowledgeChunk k WHERE k.accountId = :acctId AND k.sourceFile = :sourceFile")
    void deleteBySourceFile(@Param("acctId") UUID acctId, @Param("sourceFile") String sourceFile);

    @Modifying
    @Query("UPDATE KnowledgeChunk k SET k.usefulness = k.usefulness + 1 WHERE k.id = :chunkId")
    void incrementUsefulness(@Param("chunkId") UUID chunkId);
}
