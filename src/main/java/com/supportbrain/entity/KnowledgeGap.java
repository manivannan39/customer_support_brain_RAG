package com.supportbrain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "knowledge_gaps", indexes = {
    @Index(name = "idx_gaps_account_resolved", columnList = "account_id,resolved")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KnowledgeGap {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID accountId;

    @Column(columnDefinition = "TEXT")
    private String ticketBody;

    @Column
    private Double topScore;

    @Column(nullable = false, columnDefinition = "boolean DEFAULT false")
    private Boolean resolved;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.resolved == null) {
            this.resolved = false;
        }
    }
}
