package com.supportbrain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "knowledge_chunks", indexes = {
    @Index(name = "idx_chunks_account", columnList = "account_id"),
    @Index(name = "idx_chunks_created", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KnowledgeChunk {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID accountId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String chunkText;

    @Column(nullable = false, columnDefinition = "vector(1536)")
    private float[] embedding;

    @Column(nullable = false, length = 20)
    private String sourceType;  // DOC, TICKET, FAQ, CHANGELOG

    @Column(columnDefinition = "TEXT")
    private String sourceFile;

    @Column(nullable = false, columnDefinition = "integer DEFAULT 0")
    private Integer usefulness;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.usefulness == null) {
            this.usefulness = 0;
        }
    }
}
